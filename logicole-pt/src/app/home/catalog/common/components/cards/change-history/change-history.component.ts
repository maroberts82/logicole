import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {PermissionService} from '../../../../../../services/permission.service';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {ExpandCollapseEditService} from '../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {ChangeHistory} from '../../../../models/update/change-history.model';
import {CatalogChangeHistoryService} from '../../../../catalog-management/services/catalog-change-history.service';
import {ItemChangeHistoryService} from '../../../../item-management/services/item-change-history.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ChangeHistoryRow} from '../../../../models/update/change-history-row.model';
import {FieldChange} from '../../../../models/update/field-change.model';
import {FieldValue} from '../../../../item-management/models/field-value.model';
import {FormattedFieldChange} from '../../../../models/update/formatted-field-change.model';


@Component({
  selector: 'lc-change-history',
  templateUrl: './change-history.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class ChangeHistoryComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public changedRecordId: string;
  // 'item', 'catalog', 'abi', 'sourcing'
  @Input() public pageDisplayMode: string = 'item';
  @Input() public currentlyActive: boolean;

  public formattedFieldChanges: Array<FormattedFieldChange> = [];

  public isReadOnly: true;
  public isABIItem: boolean = false;
  public changeHistories: ChangeHistory[];
  public changeHistoriesGroupedByFields: any[];
  public labels: any = {};
  public isLoading: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('changeHistoryWrapper', {static: true})
  public changeHistoryWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'changeHistoryWrapper',
    title: 'Change History',
    headerButtons: [],
    dataFields: [
      {label: 'Change Date', name: 'createdDate', sortable: true, filterable: true, exportable: true},
      {label: 'Changed By', name: 'fullName', sortable: true, filterable: true, exportable: true},
      {label: 'Operation', name: 'operation', sortable: true, filterable: true, exportable: true},
      {label: 'Field Name', name: 'fieldName', sortable: true, filterable: true, exportable: true},
      {label: 'Initial Value', name: 'initialValue', sortable: true, filterable: true, exportable: true},
      {label: 'Updated Value', name: 'updatedValue', sortable: true, filterable: true, exportable: true},
    ],
    sortSettings: {
      sortFields: [
        {name: 'createdDate', label: 'Change Date'},
        {name: 'fullName', label: 'Changed By'},
        {name: 'operation', label: 'Operation'},
        {name: 'fieldName', label: 'Field Name'},
        {name: 'initialValue', label: 'Initial Value'},
        {name: 'updatedValue', label: 'Updated Value'},
      ],
      sortDirection: '-',
      defaultSortField: 'createdDate'
    },
    exportSettings: {
      generateHeaders: false,
      fileName: 'changeHistory',
      columns: [
        {fieldName: 'createdDate', header: 'Change Date'},
        {fieldName: 'fullName', header: 'Changed By'},
        {fieldName: 'operation', header: 'Operation'},
        {fieldName: 'fieldName', header: 'Field Name'},
        {fieldName: 'initialValue', header: 'Initial Value'},
        {fieldName: 'updatedValue', header: 'Updated Value'},
      ]
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  constructor(
    protected permissionService: PermissionService,
    public utilService: UtilService,
    public itemChangeHistoryService: ItemChangeHistoryService,
    public catalogChangeHistoryService: CatalogChangeHistoryService,
    public notificationService: NotificationService,
    public expandCollapseEditService: ExpandCollapseEditService,
  ) {
    this.labels = {
      catalogItemIdentifier: 'Catalog Item Identifier',
      commodityCodeRef: 'Fund Category',
      isActive: 'Active',
      isStandardized: 'Standardized',
      customAttributes: 'Custom Attributes',
      shortDescription: 'Short Description',
      longDescription: 'Long Description',
      additionalCatalogItemIdentifiers: 'Previous Catalog Item Identifiers',

      enterpriseProductIdentifier: 'Enterprise Product Identifier',
      enterpriseProductIdentifierType: 'Enterprise Product Identifier Type',
      productStatus: 'Product Status',
      manufacturer: 'Manufacturer',
      manufacturerCatalogNumber: 'Manufacturer Catalog Number',
      ndc: 'National Drug Code (NDC)',
      secondaryProductIdentifiers: 'Secondary Product Identifiers',
      productImages: 'Product Images',
      productUrl: 'Product Uniform Resource Locator (URL)',
      productNoun: 'Product Noun',
      productType: 'Product Type',
      unspscCode: 'UNSPSC Code',
      criticalItemCategoryRef: 'Critical Item Category',
      shortItemDescription: 'Short Item Description',
      longItemDescription: 'Long Item Description',

      hasExpirationDate: 'Has Expiration Date',
      isExtendableExpirationDate: 'Date Is Extendable',
      hasLotNumber: 'Has Lot Number',
      hasManufactureDate: 'Has Manufacturer Date',
      isGreenProduct: 'Green Product',
      isColdChainManaged: 'Cold Chain',
      isSterile: 'Sterile',
      isHazardous: 'Hazardous',

      unspscFamily: 'UNSPSC Family',
      unspscClass: 'UNSPSC Class',
      unspscCommodity: 'UNSPSC Commodity',
      unspscSegment: 'UNSPSC Segment',

      sterileNonsterile: 'Sterile/Nonsterile',

      ehrIndicator: 'Electronic Healthcare Record Enabled',
      implant: 'Implant',
      chargeableIndicator: 'Chargeable',
      clinicalDescription: 'Clinical Description',
      hcpcsCode: 'Healthcare Common Procedure Coding System (HCPCS) Code',
      hcpcsDescription: 'HCPCS Description',

      productComposition: 'Product Composition',
      trademarkBrandnames: 'Trademark Brandnames',
      age: 'Age',
      gender: 'Gender',
      sizeShape: 'Size/Shape',
      color: 'Color',
      flavor: 'Flavor',
      fragrance: 'Fragrance',
      hazardCode: 'Hazard',
      latexCode: 'Latex',
      disposableReusable: 'Disposable/Reusable',
      diameter: 'Diameter',
      volume: 'Volume',
      weight: 'Weight',
      lengthWidthHeight: 'Primary Length/Width/Height',
      lengthWidthHeight2: 'Secondary Length/Width/Height',
      productProperties: 'Properties',
      locations: 'Locations',
      miscellaneous: 'Miscellaneous',

      enterprisePackageIdentifier: 'Enterprise Package Identifier',
      gtin: 'Global Trade Item Number (GTIN)',
      gudidIdentifierType: 'Global Unique Device Identification Database (GUDID) Identifier Type',
      packageQuantity: 'Package Quantity',
      packageUnit: 'Package Unit',
      packageUnitText: 'Package Unit Text',
      packageUnitDescription: 'Package Unit Description',
      nsns: 'National Stock Numbers (NSNs)',
      otherPackageIdentifiers: 'Other Package Identifiers',
      barcodes: 'Barcodes',
      packageUnitQuantity: 'Packaging',
      innerPackMultiple: 'Inner Pack Multiple',
      doseOrUseCount: 'Dose or Use Count',
      packCubeUnitAmount: 'Cube',
      packWeightUnitAmount: 'Weight',
      packHeightUnitAmount: 'Height',
      packWidthUnitAmount: 'Width',
      packLengthUnitAmount: 'Length',

      packagingDescription: 'Product Packaging Description',
      netContentQuantity: 'Net Content Quantity',
      netContentText: 'Net Content Text',

      unit: 'Unit',
      quantity: 'Quantity',

      packaging: 'Packaging Information',

      productDocumentation: 'Product Documentation',

      note: 'Note',

      sellerRef: 'Supplier',
      price: 'Price',
      priceEffectiveDate: 'Price Effective Date',
      priceExpireDate: 'Price Expire Date',
      pricingAgreementIdentifier: 'Pricing Agreement Number',
      pricingAgreementType: 'Pricing Agreement Type',
      sellerPackageQuantity: 'Seller Package Quantity',
      sellerPackageUnit: 'Seller Package Unit',
      sellerPackageUnitText: 'Seller Package Unit Text',
      sellerProductIdentifier: 'Supplier Item Identifier',
      sellerProductIdentifierType: 'Seller Product Identifier Type',
      leadTimeDays: 'Lead Time Days',
      minimumOrderQuantity: 'Minimum Order Quantity',
      maximumOrderQuantity: 'Maximum Order Quantity',
      multipleOrderQuantity: 'Multiple Order Quantity',

      nomenclatureRefList: 'Nomenclature',
      isNetworkCapable: 'Network Capable',
      ecriManufacturer: 'ECRI Manufacturer',
      ecriUniqueIdentifier: 'ECRI Unique Identifier',
      ecriProduct: 'ECRI Product',
    }
  }

  public ngOnInit() {
    this.isABIItem = false;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['currentlyActive']) {
      const change = changes['currentlyActive'];
      if (change && this.currentlyActive === true) {
        if (!this.utilService.isNullOrUndefined(this.changedRecordId)){
          this.getChangedHistoryRecords();
        }
      }
    }
  }

  private getChangedHistoryRecords(): void {
    this.isLoading = true;
    switch (this.pageDisplayMode){
      case 'item':
        this.itemChangeHistoryService.getAllHistoryRecords(this.changedRecordId)
          .pipe(
            takeUntil(this.destroy$))
          .subscribe(result => {
            this.changeHistories = result;
            this.changeHistoriesGroupedByFields = this.getChangeHistoriesGroupByFields(this.changeHistories);
            this.populateDataWrapper();
            this.isLoading = false;
          });
        break;
      case 'catalog':
        this.catalogChangeHistoryService.getAllHistoryRecords(this.changedRecordId)
          .pipe(
            takeUntil(this.destroy$))
          .subscribe(result => {
            this.changeHistories = result;
            this.changeHistoriesGroupedByFields = this.getChangeHistoriesGroupByFields(this.changeHistories);
            this.populateDataWrapper();
            this.isLoading = false;
          });
        break;
      default:
        break;
    }
  }

  public getOperation(operation: string): string{
    switch(operation){
      case 'delete':
        return 'Delete';
        break;
      case 'create':
        return 'Create';
        break;
      case 'update':
        return 'Update'
        break;
      default:
        return 'Unknown';
        break;
    }
  }

  public onRefreshClick() {
    this.getChangedHistoryRecords();
  }

  private populateDataWrapper() {
    if (!this.utilService.isNullOrUndefined(this.changeHistoryWrapperComponent)) {
      this.changeHistoryWrapperComponent.populateDataList(this.changeHistoriesGroupedByFields);
    }
  }

  public dataDisplayUpdated(data: ChangeHistory[]) {
    this.changeHistoriesGroupedByFields = data.length ? data : [];
  }

  public getChangeHistoriesGroupByFields(changeHistories: ChangeHistory[]): ChangeHistoryRow[]{
  let changeHistoryRows: ChangeHistoryRow[] = [];
    for( let i = 0; i < changeHistories.length; i++){
      let tempHistory: ChangeHistory = changeHistories[i];
      this.buildFormattedFieldChanges(tempHistory)

      for (let j = 0; j < this.formattedFieldChanges.length; j++){
        let tempField: FormattedFieldChange = this.formattedFieldChanges[j];
        let temp: ChangeHistoryRow = new ChangeHistoryRow();
          temp.fullName = tempHistory.changedBy.fullName;
          temp.createdDate = tempHistory._metadata.createdDate;
          temp.operation = tempHistory.operation;
          temp.fieldName = tempField.fieldName;
          temp.initialValue = this.convertToPrettyString(tempField.fieldName, tempField.initialValues);
          temp.updatedValue = this.convertToPrettyString(tempField.fieldName, tempField.updatedValues);
          changeHistoryRows.push(temp);
      }

    }
  return changeHistoryRows;
  }

  private convertToPrettyString(fieldName: string, values: FieldValue[]): string{
    let tempString: string = '';
    for (let value of values) {
      if (fieldName === value.fieldName) {
        tempString = tempString + value.value + '\n';
      } else {
        tempString = tempString + value.fieldName + ':' + value.value + '\n';
      }
      tempString.substring(0, tempString.length-3);
    }
    return tempString.trim();
  }

  private buildFormattedFieldChanges(changeHistory: ChangeHistory): void {
    this.formattedFieldChanges = [];
    changeHistory.fieldChanges.forEach((fieldChange) => {
      this.formatFieldChange(changeHistory.operation, fieldChange);
    });
  }

  private createFieldValue(fieldName: string, value: string) {
    const fieldValue: FieldValue = new FieldValue();
    fieldValue.fieldType = 'string';
    fieldValue.fieldName = fieldName;
    fieldValue.value = value;
    return fieldValue;
  }

  private formatFieldChange(operation: string, fieldChange: FieldChange): void {
    const formattedFieldChange: FormattedFieldChange = new FormattedFieldChange();
    if (!this.changeShouldBeSuppressed(operation, fieldChange)) {
      if (fieldChange.fieldType !== 'object') {
        formattedFieldChange.fieldName = this.getFormattedFieldName(fieldChange.fieldName);
        formattedFieldChange.initialValues.push(this.createFieldValue(formattedFieldChange.fieldName, fieldChange.initialValue));
        formattedFieldChange.updatedValues.push(this.createFieldValue(formattedFieldChange.fieldName, fieldChange.updatedValue));
      } else {
        formattedFieldChange.fieldName = this.getFormattedFieldName(fieldChange.fieldName);
        formattedFieldChange.initialValues = this.buildFieldValueList(formattedFieldChange.fieldName, fieldChange.initialValue);
        formattedFieldChange.updatedValues = this.buildFieldValueList(formattedFieldChange.fieldName, fieldChange.updatedValue);
      }
      this.formattedFieldChanges.push(formattedFieldChange);
    }
  }

  private buildFieldValueList(prefix: string, complexValueJson: string): Array<FieldValue> {
    const fieldValues: Array<FieldValue> = new Array<FieldValue>();
    try {
      const obj: object = JSON.parse(complexValueJson);
      this.addFieldValues(prefix, obj, fieldValues);
    } catch {
      fieldValues.push(this.createFieldValue(prefix, complexValueJson));
    }
    return fieldValues;
  }

  private addFieldValues(prefix: string, obj: object, fieldValues: Array<FieldValue>): void {
    if (Array.isArray(obj)) {
      for (let i: number = 0; i < obj.length; i++) {
        const newPrefix: string = '[' + (i + 1) + ']';
        this.addFieldValues(newPrefix, obj[i], fieldValues);
      }
    } else {
      switch (typeof(obj)) {
        case 'string':
        case 'number':
        case 'boolean':
          const fieldValue: FieldValue = new FieldValue();
          fieldValue.fieldType = typeof(obj);
          fieldValue.fieldName = prefix;
          fieldValue.value = obj;
          fieldValues.push(fieldValue);
          break;
        case 'object':
          for (var key in obj) {
            let newPrefix: string = key;
            if (!this.utilService.isNullOrEmpty(prefix) && prefix.includes('[')){
              newPrefix =  key + prefix;
            }
            this.addFieldValues(newPrefix, obj[key], fieldValues);
          }
          break;
      }
    }
  }

  private fieldNameHasLabel(fieldName: string): boolean {
    const label: string = this.labels[fieldName];
    if (!this.utilService.isNullOrUndefined(label)) {
      return true;
    } else {
      return false;
    }
  }

  private getFormattedFieldName(fieldName: string): string {
    let formattedFieldName: string = fieldName;
    const label: string = this.labels[fieldName];
    if (!this.utilService.isNullOrUndefined(label)) {
      formattedFieldName = label;
    }
    return formattedFieldName;
  }

  private changeShouldBeSuppressed(operation: string, fieldChange: FieldChange): boolean {
    let changeShouldBeSuppressed: boolean = false;
    if (!this.fieldNameHasLabel(fieldChange.fieldName)) {
      changeShouldBeSuppressed = true;
    } else if (operation === 'create') {
      if (fieldChange.fieldName === 'isActive') {
        changeShouldBeSuppressed = true;
      }
    }
    return changeShouldBeSuppressed;
  }
}
