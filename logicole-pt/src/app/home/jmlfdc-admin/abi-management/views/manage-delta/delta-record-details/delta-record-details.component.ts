import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AbiDeltaManagementApiService} from '../../../services/abi-delta-management-api.service';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiTypeaheadApiService} from '../../../services/abi-typeahead-api.service';
import {NotificationService, StateNavigationService} from '../../../../../../services/core';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {EhrItemWarningComponent} from '../../../components/ehr-item-warning/ehr-item-warning.component';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-delta-record-details',
  templateUrl: './delta-record-details.component.html'
})
export class DeltaRecordDetailsComponent implements OnInit {

  public updatedFieldsCollapsed: boolean = false;
  public basicProductInfoCollapsed: boolean = true;
  public descriptiveAttributesCollapsed: boolean = true;
  public dataSourceCrossReferencesCollapsed: boolean = true;
  public boundPrintSecondaryProductIdentifierRow: Function;
  public boundPrintProductImageRecord: Function;
  public boundPrintProductDocumentationRecord: Function;
  public boundPrintString: Function;
  public unspscObjectArray: any[] = [
    {
      'label': 'UNSPSC Code',
      'property': 'unspscCode'
    },
    {
      'label': 'UNSPSC Segment',
      'property': 'unspscSegment'
    },
    {
      'label': 'UNSPSC Family',
      'property': 'unspscFamily'
    },
    {
      'label': 'UNSPSC Class',
      'property': 'unspscClass'
    },
    {
      'label': 'UNSPSC Commodity',
      'property': 'unspscCommodity'
    }
  ];
  public hcpcsObjectArray: any[] = [
    {
      'label': 'HCPCS Code',
      'property': 'hcpcsCode'
    },
    {
      'label': 'HCPCS Description',
      'property': 'hcpcsDescription'
    },
    {
      'label': 'HCPCS Status',
      'property': 'hcpcsStatus'
    }
  ];
  public deviceInfoObjectArray: any[] = [
    {
      'label': 'Device Code',
      'property': 'deviceCode'
    },
    {
      'label': 'Device Text',
      'property': 'deviceText'
    },
    {
      'label': 'Device Class Code',
      'property': 'deviceClassCode'
    },
    {
      'label': 'Device Class Text',
      'property': 'deviceClassText'
    }
  ];
  @ViewChild(EhrItemWarningComponent)
  public ehrItemWarningComponent: EhrItemWarningComponent;

  constructor(private logger: LoggerService,
              public abiDeltaManagementService: AbiDeltaManagementApiService,
              public abiRecordNavigationService: AbiRecordNavigationService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              private abiDropDownListsService: DropDownListsApiService,
              private abiTypeAheadService: AbiTypeaheadApiService,
              private notificationService: NotificationService,
              private abiUtilityService: AbiUtilityApiService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    window.scrollTo(0, 0);
    this.abiDropDownListsService.loadDropDownLists();

    this.boundPrintSecondaryProductIdentifierRow = this.printSecondaryProductIdentifierRow.bind(this);
    this.boundPrintProductImageRecord = this.printProductImageRecord.bind(this);
    this.boundPrintProductDocumentationRecord = this.printProductDocumentationRecord.bind(this);
    this.boundPrintString = this.printString.bind(this);

    if (this.abiRecordNavigationService.selectedRecord.siteCount > 0) {
      this.abiRecordNavigationService.selectedRecord.inUseIndicator = 'Y';
    } else {
      this.abiRecordNavigationService.selectedRecord.inUseIndicator = 'N';
    }
    this.abiRecordNavigationService.isProductEhr();
    this.abiDeltaManagementService.ngOnInitDone = true;
  }

  public goBack(): void {
    window.scrollTo(0, 0);
    this.navigationService.back();
  }

  public saveAndApplyButtonsAreEnabled(): boolean {
    return this.abiDeltaManagementService.ngOnInitDone &&
           this.abiDeltaManagementService.pageChangeDone &&
           this.abiDeltaManagementService.onSaveChangesToDeltaClickedDone &&
           this.abiDeltaManagementService.onApplyChangesToStagingClickedDone &&
           this.abiDeltaManagementService.onDiscardDeltaChangesClickedDone &&
           this.abiDeltaManagementService.stagingUpdateDone
      ;
  }

  public onPageChanged(currentPageNumber: number): void {
    this.abiDeltaManagementService.pageChangeDone = false;
    this.abiDeltaManagementService.goToPageIndex(currentPageNumber - 1);

    this.abiDeltaManagementService.getDeltaUpdateInformation(this.abiRecordNavigationService.selectedRecord.id).subscribe(response => {
      this.abiDeltaManagementService.deltaUpdateInformation = response;
      this.abiDeltaManagementService.goToPageIndex(currentPageNumber);
      this.abiDeltaManagementService.createOverriddenFieldsLookup();

      this.abiDeltaManagementService.setInitialRecord(this.abiDeltaManagementService.deltaUpdateInformation.deltaRecord);
      this.abiDeltaManagementService.resetSelectedRecord();

      this.abiDeltaManagementService.pageChangeDone = true;
    });

  }

  public onSaveChangesToDeltaClicked() {
    this.abiDeltaManagementService.onSaveChangesToDeltaClickedDone = false;
    this.abiDeltaManagementService.updateRecord(this.abiRecordNavigationService.selectedRecord).subscribe(response => {
      this.notificationService.successMsg('Changes have been saved.', null);
      this.abiRecordNavigationService.selectedRecord = response;
      this.abiDeltaManagementService.setInitialRecord(this.abiRecordNavigationService.selectedRecord);
      this.abiDeltaManagementService.refreshDeltaListNeeded = true;
      this.abiDeltaManagementService.onSaveChangesToDeltaClickedDone = true;
    });
  }

  private printSecondaryProductIdentifierRow(rowData: any): string {
    return rowData.identifier + ' (' + rowData.identifierType + ')';
  }

  public printProductImageRecord(rowData: any): string {
    return JSON.stringify(rowData, null, 3);
  }

  public printProductDocumentationRecord(rowData: any): string {
    return JSON.stringify(rowData, null, 3);
  }

  public printString(rowData: any): string {
    return rowData;
  }

  public onApplyChangesToStagingClicked(): void {
    this.abiDeltaManagementService.stagingUpdateDone = false;
    this.abiDeltaManagementService.onApplyChangesToStagingClickedDone = false;
    const updatedRecord = this.abiRecordNavigationService.selectedRecord;
    const arrayIndex = this.abiRecordNavigationService.selectedRecordIndex;
    if (!this.doesStagingRecordExist()) {
      this.abiDeltaManagementService.insertStagingRecord(updatedRecord).subscribe(() => {
        this.notificationService.successMsg('Changes have been applied to a new Staging record.  Delta record has been deleted.');
        this.removeRecordAndUpdateState(arrayIndex);
        this.abiDeltaManagementService.stagingUpdateDone = true;
      });
    } else {
      const stagingRecordId = this.abiDeltaManagementService.deltaUpdateInformation.stagingRecord.id;
      this.abiDeltaManagementService.updateStagingRecord(stagingRecordId, updatedRecord).subscribe(() => {
        this.notificationService.successMsg('Changes have been applied to Staging record.  Delta record has been deleted.');
        this.removeRecordAndUpdateState(arrayIndex);
        this.abiDeltaManagementService.stagingUpdateDone = true;
      });
    }
    this.abiDeltaManagementService.refreshDeltaListNeeded = true;
    this.abiDeltaManagementService.onApplyChangesToStagingClickedDone = true;
  }

  public showInUseIndicatorMessage(): boolean {
    const deltaRecord: any = this.abiDeltaManagementService.deltaUpdateInformation.deltaRecord;
    const stagingRecord: any = this.abiDeltaManagementService.deltaUpdateInformation.stagingRecord;
    return deltaRecord.inUseIndicator !== stagingRecord.inUseIndicator;
  }

  private removeRecordAndUpdateState(arrayIndex: number) {
    const newPageIndex = this.abiRecordNavigationService.removeRecord(arrayIndex);
    if (newPageIndex >= 0) {
      this.onPageChanged(newPageIndex + 1);
    } else {
      this.goBack();
    }
  }

  public onDiscardDeltaChangesClicked(): void {
    this.abiDeltaManagementService.onDiscardDeltaChangesClickedDone = false;
    const deltaRecordId = this.abiDeltaManagementService.deltaUpdateInformation.deltaRecord.id;
    const arrayIndex = this.abiRecordNavigationService.selectedRecordIndex;
    this.abiDeltaManagementService.discardDeltaRecord(deltaRecordId).subscribe(() => {
      this.notificationService.successMsg('Delta record has been deleted.', null);
      this.removeRecordAndUpdateState(arrayIndex);
      this.abiDeltaManagementService.onDiscardDeltaChangesClickedDone = true;
    });
  }

  public noChangesToApplyToStaging(): boolean {
    let noChangesToApplyToStaging = true;

    if ((!this.abiUtilityService.isNullOrUndefined(this.abiDeltaManagementService.deltaUpdateInformation)) &&
      (!this.abiUtilityService.isNullOrUndefined(this.abiDeltaManagementService.deltaUpdateInformation.deltaRecord)) &&
      (!this.abiUtilityService.isNullOrUndefined(this.abiDeltaManagementService.deltaUpdateInformation.deltaRecord.catalogSource))) {

      if (noChangesToApplyToStaging) {
        noChangesToApplyToStaging = !(this.abiDeltaManagementService.deltaUpdateInformation.deltaRecord.catalogSource === 'SCRIPTPRO');
      }
      if (noChangesToApplyToStaging) {
        noChangesToApplyToStaging = !this.basicProductInformationHasChangesOrOverrides(false);
      }
      if (noChangesToApplyToStaging) {
        noChangesToApplyToStaging = !this.descriptiveAttributesHasChangesOrOverrides(false);
      }
      if (noChangesToApplyToStaging) {
        noChangesToApplyToStaging = !this.packagingHasChangesOrOverrides(false);
      }
      if (noChangesToApplyToStaging) {
        noChangesToApplyToStaging = !this.relatedTaxonomiesHasChangesOrOverrides(false);
      }
      if (noChangesToApplyToStaging) {
        noChangesToApplyToStaging = !this.pharmaceuticalProductInformationHasChangesOrOverrides(false);
      }
      if (noChangesToApplyToStaging) {
        noChangesToApplyToStaging = !this.dataSourceCrossReferencesHasChangesOrOverrides(false);
      }
    }
    return noChangesToApplyToStaging;
  }

  public doesStagingRecordExist(): boolean {
    let doesExist: boolean = false;
    if ((!this.abiUtilityService.isNullOrUndefined(this.abiDeltaManagementService.deltaUpdateInformation)) &&
      (!this.abiUtilityService.isNullOrUndefined(this.abiDeltaManagementService.deltaUpdateInformation.stagingRecord))) {
      doesExist = (this.abiDeltaManagementService.deltaUpdateInformation.stagingRecord !== null);
    }
    return doesExist;
  }

  public basicProductInformationHasChanges(): boolean {
    return this.basicProductInformationHasChangesOrOverrides(true);
  }

  private basicProductInformationHasChangesOrOverrides(checkOverrides: boolean): boolean {
    const propertyList: Array<string> = [
      'enterpriseProductIdentifier',
      'enterpriseProductIdentifierType',
      'manufacturer',
      'manufacturerCatalogNumber',
      'ndc',
      'secondaryProductIdentifiers',
      'configurableItem',
      'customizableItem',
      'implant',
      'commodityType',
      'productStatus',
      'productGroup',
      'productSubstituteGroup',
      'productImages',
      'productUrl',
      'productDocumentation',
      'storageType',
      'commonModel',
      'clinicalDescription',
      'shortItemDescription',
      'longItemDescription',
      'fullDescription'
    ];
    let hasChanges: boolean = this.hasChanges(propertyList);
    if (!hasChanges && checkOverrides) {
      if (this.overridenFieldsLookupExists()) {
        hasChanges = (this.abiDeltaManagementService.overriddenFieldsLookup['Basic Product Information'].length > 0);
      }
    }
    return hasChanges;
  }

  public descriptiveAttributesHasChanges(): boolean {
    return this.descriptiveAttributesHasChangesOrOverrides(true);
  }

  private descriptiveAttributesHasChangesOrOverrides(checkOverrides: boolean): boolean {
    const propertyList: Array<string> = [
      'productNoun',
      'productType',
      'productComposition',
      'trademarkBrandnames',
      'age',
      'gender',
      'sizeShape',
      'color',
      'flavor',
      'fragrance',
      'sterileNonsterile',
      'hazardCode',
      'latexCode',
      'disposableReusable',
      'diameter',
      'volume',
      'weight',
      'lengthWidthHeight',
      'lengthWidthHeight2',
      'productProperties',
      'locations',
      'miscellaneous'
    ];
    let hasChanges: boolean = this.hasChanges(propertyList);
    if (!hasChanges && checkOverrides) {
      if (this.overridenFieldsLookupExists()) {
        hasChanges = (this.abiDeltaManagementService.overriddenFieldsLookup['Descriptive Attributes'].length > 0);
      }
    }
    return hasChanges;
  }

  public packagingHasChanges(): boolean {
    return this.packagingHasChangesOrOverrides(true);
  }

  private packagingHasChangesOrOverrides(checkOverrides: boolean): boolean {
    const propertyList: Array<string> = [
      'packaging',
      'packagingDescription',
      'netContentQuantity',
      'netContentText'
    ];
    let hasChanges: boolean = this.hasChanges(propertyList);
    if (!hasChanges && checkOverrides) {
      if (this.overridenFieldsLookupExists()) {
        hasChanges = (this.abiDeltaManagementService.overriddenFieldsLookup['Packaging'].length > 0);
      }
    }
    return hasChanges;
  }

  public relatedTaxonomiesHasChanges(): boolean {
    return this.relatedTaxonomiesHasChangesOrOverrides(true);
  }

  private relatedTaxonomiesHasChangesOrOverrides(checkOverrides: boolean): boolean {
    const propertyList: Array<string> = [
      'unspscCode',
      'unspscSegment',
      'unspscFamily',
      'unspscClass',
      'unspscCommodity',
      'hcpcsCode',
      'hcpcsDescription',
      'hcpcsStatus',
      'deviceCode',
      'deviceText',
      'deviceClassCode',
      'deviceClassText'
    ];
    let hasChanges: boolean = this.hasChanges(propertyList);
    if (!hasChanges && checkOverrides) {
      if (this.overridenFieldsLookupExists()) {
        hasChanges = (this.abiDeltaManagementService.overriddenFieldsLookup['Related Taxonomies'].length > 0);
      }
    }
    return hasChanges;
  }

  public pharmaceuticalProductInformationHasChanges(): boolean {
    return this.pharmaceuticalProductInformationHasChangesOrOverrides(true);
  }

  private pharmaceuticalProductInformationHasChangesOrOverrides(checkOverrides: boolean): boolean {
    const propertyList: Array<string> = [
      'brandGeneric',
      'deaCode',
      'dosageForm',
      'drugCategory',
      'drugStrength',
      'drugUnit',
      'genericId',
      'genericName'
    ];
    let hasChanges: boolean = this.hasChanges(propertyList);
    if (!hasChanges && checkOverrides) {
      if (this.overridenFieldsLookupExists()) {
        hasChanges = (this.abiDeltaManagementService.overriddenFieldsLookup['Pharmaceutical Product Information'].length > 0);
      }
    }
    return hasChanges;
  }

  public dataSourceCrossReferencesHasChanges(): boolean {
    return this.dataSourceCrossReferencesHasChangesOrOverrides(true);
  }

  private dataSourceCrossReferencesHasChangesOrOverrides(checkOverrides: boolean): boolean {
    const propertyList: Array<string> = [
      'ghxManufacturer',
      'ghxProductIdentifier',
      'ghxStandardizedCatalogNumber',
      'mmcProductIdentifiers',
      'scriptproManufacturer',
      'ecriStandardizedManufacturer',
      'ecriStandardizedCatalogNumber',
      'ecriStandardizedProduct',
      'ecriDeviceCode',
      'otherManufacturerNames',
      'preferredProductIndicator',
      'mmcPreferredProductIdentifier',
      'spDrugCode',
      'siteCount',
      'equipmentCount'
    ];
    let hasChanges: boolean = this.hasChanges(propertyList);
    if (!hasChanges && checkOverrides) {
      if (this.overridenFieldsLookupExists()) {
        hasChanges = (this.abiDeltaManagementService.overriddenFieldsLookup['Data Source Cross References'].length > 0);
      }
    }
    return hasChanges;
  }

  private hasChanges(propertyList: Array<string>): boolean {
    let hasChanges = false;
    if ((!this.abiUtilityService.isNullOrUndefined(propertyList)) &&
      (!this.abiUtilityService.isNullOrUndefined(this.abiDeltaManagementService.deltaUpdateInformation)) &&
      (!this.abiUtilityService.isNullOrUndefined(this.abiDeltaManagementService.deltaUpdateInformation.deltaRecord)) &&
      (!this.abiUtilityService.isNullOrUndefined(this.abiDeltaManagementService.deltaUpdateInformation.stagingRecord))) {
      for (let i = 0; i < propertyList.length; i++) {
        const propertyName = propertyList[i];
        const deltaValue = this.abiDeltaManagementService.deltaUpdateInformation.deltaRecord[propertyName];
        const stagingValue = this.abiDeltaManagementService.deltaUpdateInformation.stagingRecord[propertyName];
        if (JSON.stringify(deltaValue) !== JSON.stringify(stagingValue)) {
          hasChanges = true;
          break;
        }
      }
    }
    return hasChanges;
  }

  private overridenFieldsLookupExists(): boolean {
    let overridenFieldsLookupExists = false;

    const lookup = this.abiDeltaManagementService.overriddenFieldsLookup;
    if ((lookup !== null) && (lookup !== undefined)) {
      overridenFieldsLookupExists = true;
    }

    return overridenFieldsLookupExists;
  }

}
