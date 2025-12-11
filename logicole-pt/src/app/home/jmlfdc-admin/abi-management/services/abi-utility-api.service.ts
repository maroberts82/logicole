import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {AbiStagingManagementApiService} from './abi-staging-management-api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {Injectable} from '@angular/core';
import {DropDownListsApiService} from '../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Injectable()
export class AbiUtilityApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              private abiDropDownListsService: DropDownListsApiService) {
    super(ApiConstants.ABI_STAGING_LOOKUP_API, logger, http, authenticationService, loaderService);
  }

  public leftPad(n: number, width: number, padChar: string) {
    padChar = padChar || '0';
    const nStr = n + '';
    return nStr.length >= width ? n : new Array(width - nStr.length + 1).join(padChar) + n;
  }

  public sortPackagingModel(listObject: Array<any>) {
    if (listObject) {
      listObject.sort((left, right) => {
        if (left.packageQuantity === null) {
          return 1;
        } else if (right.packageQuantity === null) {
          return -1;
        } else {
          return (left.packageQuantity - right.packageQuantity);
        }
      });
    }
  }

  public findIndexInPackagingArray(packagingArrayModel: Array<any>, packageUnitText: string, packageUnitQuantity: number): number {
    let index: number = 0;
    if ((packagingArrayModel === null) || (packagingArrayModel === undefined)) {
      return -1;
    }
    for (let i = 0; i < packagingArrayModel.length; i++) {
      const arrayModel = packagingArrayModel[i];
      if ((arrayModel.packageUnitText === packageUnitText) &&
        (arrayModel.packageQuantity === packageUnitQuantity)) {
        index = i;
        break;
      }
    }
    return index;
  }

  public setAllPackageUnitDescriptions(packagingArrayModel: Array<any>, netContentQuantity: number, netContentText: string): void {
    this.sortPackagingModel(packagingArrayModel);
    packagingArrayModel[0].innerPackMultiple = null;
    for (let i = 0; i < packagingArrayModel.length; i++) {
      const packagingEntry = packagingArrayModel[i];
      this.setPackageUnitText(packagingEntry);
      packagingEntry.packageUnitDescription =
        this.buildPackageUnitDescriptionSuggestedText(packagingArrayModel,
          netContentQuantity,
          netContentText,
          packagingEntry.innerPackMultiple,
          packagingEntry.packageUnitText,
          packagingEntry.packageQuantity);
    }
  }

  public buildPackageUnitDescriptionSuggestedText(packagingArrayModel: Array<any>,
                                                  netContentQuantity: number,
                                                  netContentText: string,
                                                  innerPackMultiple: number,
                                                  packageUnitText: string,
                                                  packageQuantity: number): string {
    let suggestedText = '';
    this.sortPackagingModel(packagingArrayModel);
    const indexInPackagingArray = this.findIndexInPackagingArray(packagingArrayModel,
      packageUnitText,
      packageQuantity);

    suggestedText = packageUnitText;
    if ((innerPackMultiple === null) || (innerPackMultiple === undefined)) {
      if (Number(packageQuantity) > 1) {
        suggestedText += ' of ' + packageQuantity;
      }
      if ((netContentText !== null) && (netContentText !== undefined) &&
        (netContentQuantity !== null) && (netContentQuantity !== undefined)) {
        if (indexInPackagingArray === 0) {
          suggestedText += ' [' + netContentQuantity + netContentText + ']';
        }
      }
    } else {
      suggestedText += ' of ' + innerPackMultiple;
    }

    if (indexInPackagingArray < 0) {
      return;
    }

    const nextIndex = indexInPackagingArray - 1;
    if (nextIndex >= 0) {
      const nextLevelPackageUnit = packagingArrayModel[nextIndex];
      const nextLevelDescription: string = nextLevelPackageUnit.packageUnitDescription;
      if ((nextLevelDescription !== null) && (nextLevelDescription !== undefined) && (nextLevelDescription.trim() !== '')) {
        suggestedText += ' ' + nextLevelDescription;
      } else {
      }
    }
    return suggestedText;
  }

  public setPackageUnitText(packagingEntry: any): void {
    const packageUnitList = this.abiDropDownListsService.packageUnitList;
    if ((packagingEntry.packageUnit !== null) && (packagingEntry.packageUnit !== undefined) &&
      ((packagingEntry.packageUnitText === null) || (packagingEntry.packageUnitText === undefined))) {
      for (let i = 0; i < packageUnitList.length; i++) {
        if (packagingEntry.packageUnit === packageUnitList[i].ansiPackUnit) {
          packagingEntry.packageUnitText = packageUnitList[i].packText;
          break;
        }
      }
    }
  }

  public isNullOrUndefined(object: any): boolean {
    let isNullOrUndefined: boolean = false;
    if (object === undefined || object === null) {
      isNullOrUndefined = true;
    }
    return isNullOrUndefined;
  }

  public formatDate(dateVal: any): string {
    let formattedDate: string;
    let date: Date;
    date = new Date(dateVal);

    formattedDate = this.leftPad(date.getMonth() + 1, 2, '0') + '/' +
      this.leftPad(date.getDate(), 2, '0') + '/' +
      this.leftPad(date.getFullYear(), 4, '0') + '  ' +
      this.leftPad(date.getHours(), 2, '0') + ':' +
      this.leftPad(date.getMinutes(), 2, '0') + '.' +
      this.leftPad(date.getSeconds(), 2, '0');
    return formattedDate;
  }

  public parseDateString(dateString: string): Date {
    return new Date(dateString);
  }

  public lookupFieldInformation(propertyName: string): any {
    let fieldLabel: string = null;
    let fieldGroup: string = null;

    switch (propertyName) {
      case 'enterpriseProductIdentifier':
        fieldLabel = 'Enterprise Product Identifier';
        fieldGroup = 'Basic Product Information';
        break;
      case 'clinicalDescription':
        fieldLabel = 'Clinical Description';
        fieldGroup = 'Basic Product Information';
        break;
      case 'shortItemDescription':
        fieldLabel = 'Short Item Description';
        fieldGroup = 'Basic Product Information';
        break;
      case 'longItemDescription':
        fieldLabel = 'Long Item Description';
        fieldGroup = 'Basic Product Information';
        break;
      case 'fullDescription':
        fieldLabel = 'Full Description';
        fieldGroup = 'Basic Product Information';
        break;
      case 'manufacturer':
        fieldLabel = 'Manufacturer';
        fieldGroup = 'Basic Product Information';
        break;
      case 'manufacturerCatalogNumber':
        fieldLabel = 'Manufacturer Catalog Number';
        fieldGroup = 'Basic Product Information';
        break;
      case 'ndc':
        fieldLabel = 'NDC';
        fieldGroup = 'Basic Product Information';
        break;
      case 'ghxProductIdentifier':
        fieldLabel = 'GHX Product Identifier';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'mmcProductIdentifier':
        fieldLabel = 'MMC Product Identifier';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'commodityType':
        fieldLabel = 'Commodity Type';
        fieldGroup = 'Basic Product Information';
        break;
      case 'productStatus':
        fieldLabel = 'Product Status';
        fieldGroup = 'Basic Product Information';
        break;
      case 'recordStatus':
        fieldLabel = 'Record Status';
        fieldGroup = 'Approval Information';
        break;
      case 'publishedDate':
        fieldLabel = 'Published Date';
        fieldGroup = 'Approval Information';
        break;
      case 'updatedDate':
        fieldLabel = 'Updated Date';
        fieldGroup = 'Approval Information';
        break;
      case 'approvedBy':
        fieldLabel = 'Approved By';
        fieldGroup = 'Approval Information';
        break;
      case 'approvalNote':
        fieldLabel = 'Change Log';
        fieldGroup = 'Change Log';
        break;
      case 'unspscCode':
        fieldLabel = 'UNSPSC Code';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'unspscSegment':
        fieldLabel = 'UNSPSC Segment';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'unspscFamily':
        fieldLabel = 'UNSPSC Family';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'unspscClass':
        fieldLabel = 'UNSPSC Class';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'unspscCommodity':
        fieldLabel = 'UNSPSC Commodity';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'hcpcsCode':
        fieldLabel = 'HCPCS Code';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'hcpcsDescription':
        fieldLabel = 'HCPCS Description';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'hcpcsStatus':
        fieldLabel = 'HCPCS Status';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'productNoun':
        fieldLabel = 'Product Noun';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'productType':
        fieldLabel = 'Product Type';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'age':
        fieldLabel = 'Age';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'gender':
        fieldLabel = 'Gender';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'sizeShape':
        fieldLabel = 'Size/Shape';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'color':
        fieldLabel = 'Color';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'flavor':
        fieldLabel = 'Flavor';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'fragrance':
        fieldLabel = 'Fragrance';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'sterileNonsterile':
        fieldLabel = 'Sterile/Nonsterile';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'hazardCode':
        fieldLabel = 'Hazard Code';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'latexCode':
        fieldLabel = 'Latex Code';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'disposableReusable':
        fieldLabel = 'Disposable/Reusable';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'productUrl':
        fieldLabel = 'Product URL';
        fieldGroup = 'Basic Product Information';
        break;
      case 'mmcPreferredProductIdentifier':
        fieldLabel = 'MMC Preferred Product Identifier';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'diameter':
        fieldLabel = 'Diameter';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'volume':
        fieldLabel = 'Volume';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'weight':
        fieldLabel = 'Weight';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'lengthWidthHeight':
        fieldLabel = 'Length/Width/Height';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'lengthWidthHeight2':
        fieldLabel = 'Length/Width/Height 2';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'brandGeneric':
        fieldLabel = 'Brand Generic';
        fieldGroup = 'Pharmaceutical Product Information';
        break;
      case 'deaCode':
        fieldLabel = 'DEA Code';
        fieldGroup = 'Pharmaceutical Product Information';
        break;
      case 'dosageForm':
        fieldLabel = 'Dosage Form';
        fieldGroup = 'Pharmaceutical Product Information';
        break;
      case 'drugCategory':
        fieldLabel = 'Drug Category';
        fieldGroup = 'Pharmaceutical Product Information';
        break;
      case 'storageType':
        fieldLabel = 'Drug Storage Type';
        fieldGroup = 'Pharmaceutical Product Information';
        break;
      case 'drugStrength':
        fieldLabel = 'Drug Strength';
        fieldGroup = 'Pharmaceutical Product Information';
        break;
      case 'drugUnit':
        fieldLabel = 'Drug Unit';
        fieldGroup = 'Pharmaceutical Product Information';
        break;
      case 'genericId':
        fieldLabel = 'Generic ID';
        fieldGroup = 'Pharmaceutical Product Information';
        break;
      case 'genericName':
        fieldLabel = 'Generic Name';
        fieldGroup = 'Pharmaceutical Product Information';
        break;
      case 'spDrugCode':
        fieldLabel = 'SP Drug Code';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'upc':
        fieldLabel = 'UPC';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'ecriDeviceCode':
        fieldLabel = 'ECRI Device Code';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'ecriStandardizedProduct':
        fieldLabel = 'ECRI Standardized Product';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'ecriStandardizedCatalogNumber':
        fieldLabel = 'ECRI Standardized Catalog Number';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'ecriStandardizedManufacturer':
        fieldLabel = 'ECRI Standardized Manufacturer';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'ghxManufacturer':
        fieldLabel = 'GHX Manufacturer';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'scriptproManufacturer':
        fieldLabel = 'ScriptPro Manufacturer';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'catalogSource':
        fieldLabel = 'Catalog Source';
        fieldGroup = 'Internal Use';
        break;
      case 'enterpriseProductIdentifierType':
        fieldLabel = 'Enterprise Product Identifier Type';
        fieldGroup = 'Basic Product Information';
        break;
      case 'productSubstituteGroup':
        fieldLabel = 'Product Substitute Group';
        fieldGroup = 'Basic Product Information';
        break;
      case 'productGroup':
        fieldLabel = 'Product Group';
        fieldGroup = 'Basic Product Information';
        break;
      case 'ecriGuid':
        fieldLabel = 'ECRI Guid';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'mergedTo':
        fieldLabel = 'Merged To';
        fieldGroup = 'Internal Use';
        break;
      case 'packagingDescription':
        fieldLabel = 'Packaging Description';
        fieldGroup = 'Packaging';
        break;
      case 'netContentText':
        fieldLabel = 'Net Content Text';
        fieldGroup = 'Packaging';
        break;
      case 'netContentQuantity':
        fieldLabel = 'Net Content Quantity';
        fieldGroup = 'Packaging';
        break;
      case 'inUseIndicator':
        fieldLabel = 'In Use Indicator';
        fieldGroup = 'Internal Use';
        break;
      case 'siteCount':
        fieldLabel = 'Site Count';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'preferredProductIndicator':
        fieldLabel = 'Preferred Product Indicator';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'ghxStandardizedCatalogNumber':
        fieldLabel = 'GHX Standardized Catalog Number';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'storageType':
        fieldLabel = 'Storage Type';
        fieldGroup = 'Basic Product Information';
        break;
      case 'implant':
        fieldLabel = 'Implant';
        fieldGroup = 'Basic Product Information';
        break;
      case 'deviceCode':
        fieldLabel = 'Device Code';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'deviceText':
        fieldLabel = 'Device Text';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'deviceClassCode':
        fieldLabel = 'Device Class Code';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'deviceClassText':
        fieldLabel = 'Device Class Text';
        fieldGroup = 'Related Taxonomies';
        break;
      case 'commonModel':
        fieldLabel = 'Common Model';
        fieldGroup = 'Basic Product Information';
        break;
      case 'equipmentCount':
        fieldLabel = 'Equipment Count';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'configurableItem':
        fieldLabel = 'Configurable Item';
        fieldGroup = 'Basic Product Information';
        break;
      case 'customizableItem':
        fieldLabel = 'Customizable Item';
        fieldGroup = 'Basic Product Information';
        break;
      case 'productComposition':
        fieldLabel = 'Product Composition';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'productProperties':
        fieldLabel = 'Product Properties';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'locations':
        fieldLabel = 'Locations';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'miscellaneous':
        fieldLabel = 'Miscellaneous';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'productImages':
        fieldLabel = 'Product Images';
        fieldGroup = 'Basic Product Information';
        break;
      case 'trademarkBrandnames':
        fieldLabel = 'Trademark Brandnames';
        fieldGroup = 'Descriptive Attributes';
        break;
      case 'otherManufacturerNames':
        fieldLabel = 'Other Manufacturer Names';
        fieldGroup = 'Data Source Cross References';
        break;
      case 'secondaryProductIdentifiers':
        fieldLabel = 'Secondary Product Identifiers';
        fieldGroup = 'Basic Product Information';
        break;
      case 'packaging':
        fieldLabel = 'Packaging Information';
        fieldGroup = 'Packaging';
        break;
      case 'productDocumentation':
        fieldLabel = 'Product Documentation';
        fieldGroup = 'Basic Product Information';
        break;
      default:
        fieldLabel = null;
        fieldGroup = null;
        break;
    }
    let result = null;
    if (fieldLabel !== null) {
      result = {
        'fieldLabel': fieldLabel,
        'fieldGroup': fieldGroup
      };
    }
    return result;
  }
}

