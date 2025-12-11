import {Component, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {AbiTypeaheadApiService} from '../../../services/abi-typeahead-api.service';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationService, StateNavigationService} from '../../../../../../services/core';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-set-attributes',
  templateUrl: './set-attributes.component.html'
})
export class SetAttributesComponent implements OnInit {

  public basicProductInfoCollapsed: boolean = false;
  public descriptiveAttributesCollapsed: boolean = true;
  public dataSourceCrossReferencesCollapsed: boolean = true;
  public updatedFields: any;

  constructor(private logger: LoggerService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              public abiSelectedRowsService: AbiSelectedRowsService,
              private notificationService: NotificationService,
              public abiDropDownListsService: DropDownListsApiService,
              public abiTypeAheadService: AbiTypeaheadApiService,
              private navigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.abiDropDownListsService.loadDropDownLists();
    this.updatedFields = {};
    this.updatedFields.productImages = [];
    this.updatedFields.productDocumentation = [];
    this.updatedFields.productComposition = [];
    this.updatedFields.trademarkBrandnames = [];
    this.updatedFields.productProperties = [];
    this.updatedFields.locations = [];
    this.updatedFields.miscellaneous = [];
    this.updatedFields.mmcProductIdentifiers = [];
  }

  public onCancelClicked(): void {
    this.navigationService.back();
  }

  public onSaveClicked(): void {
    const selectedRowsData = this.abiSelectedRowsService.selectedRowsData;
    for (let i = 0, length = selectedRowsData.length; i < length; i++) {
      const record = selectedRowsData[i];

      if (this.recordCannotBeUpdated(record)) {
        this.notificationService.infoMsg('Skipping update record with status of ' + record.recordStatus + '.');
        continue;
      }

      delete record.selected;

      const propertyList: string[] = [
        'manufacturer',
        'commodityType',
        'productStatus',
        'configurableItem',
        'customizableItem',
        'productGroup',
        'productSubstituteGroup',
        'productNoun',
        'productType',
        'flavor',
        'packagingDescription',
        'age',
        'gender',
        'sizeShape',
        'color',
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
        'mmcProductIdentifiers',
      ];

      propertyList.forEach(propname => {
        const value = this.updatedFields[propname];
        if ((value !== undefined) && (!this.utilService.isNullOrEmpty(value))) {
          record[propname] = value;
        }
      });

      this.insertIntoArray(record.productImages, this.updatedFields.productImages);
      this.insertIntoArray(record.productDocumentation, this.updatedFields.productDocumentation);
      this.insertIntoArray(record.productComposition, this.updatedFields.productComposition);
      this.insertIntoArray(record.trademarkBrandnames, this.updatedFields.trademarkBrandnames);
      this.insertIntoArray(record.productProperties, this.updatedFields.productProperties);
      this.insertIntoArray(record.locations, this.updatedFields.locations);
      this.insertIntoArray(record.miscellaneous, this.updatedFields.miscellaneous);

      this.abiStagingManagementService.updateRecord(record).subscribe(() => {
          this.notificationService.infoMsg('Changes have been saved.');
          if (i === length - 1) {
            this.navigationService.back();
          }
      });
    }
  }

  private recordCannotBeUpdated(record: any): boolean {
    let recordCannotBeUpdated: boolean = false;

    switch (record.recordStatus.toLowerCase()) {
      case 'approved':
      case 'published':
        recordCannotBeUpdated = true;
        break;
      default:
        recordCannotBeUpdated = false;
    }
    return recordCannotBeUpdated;
  }

  private insertIntoArray(sourceArray: Array<string>, itemsToInsert: Array<string>): void {
    if ((itemsToInsert !== null) && (itemsToInsert !== undefined) && (itemsToInsert.length > 0)) {
      if ((sourceArray === null) || (typeof sourceArray === 'undefined')) {
        sourceArray = [];
      }
      for (let i = 0; i < itemsToInsert.length; i++) {
        sourceArray.push(itemsToInsert[i]);
      }
    }
  }

}
