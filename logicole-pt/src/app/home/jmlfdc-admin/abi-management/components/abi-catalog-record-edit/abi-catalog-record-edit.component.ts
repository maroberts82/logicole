import {Component, EventEmitter, Input, OnChanges, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AbiTypeaheadApiService} from '../../services/abi-typeahead-api.service';
import {UnspscRecord} from '../../models/unspsc-record.model';
import {TaxonomyDataService} from '../../services/taxonomy-data.service';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-abi-catalog-record-edit',
  templateUrl: './abi-catalog-record-edit.component.html'
})
export class AbiCatalogRecordEditComponent implements OnInit, OnChanges {

  @Input()
  public abiCatalogRecordModel: any;
  @Output()
  public filesUpdated: EventEmitter<void> = new EventEmitter<void>();
  public showTaxonomyControl: boolean = false;
  public basicProductInfoCollapsed: boolean = false;
  public descriptiveAttributesCollapsed: boolean = true;
  public packagingCollapsed: boolean = true;
  public relatedTaxonomiesCollapsed: boolean = true;
  public pharmaceuticalProductInformationCollapsed: boolean = true;
  public dataSourceCrossReferencesCollapsed: boolean = true;
  public approvalInformationCollapsed: boolean = true;
  public changeLogCollapsed: boolean = true;
  public dtcSelectedUnspscRecord: UnspscRecord;
  public selectedCriticalItem: string = '';

  public isInUse: boolean;

  constructor(private logger: LoggerService,
              public abiDropDownListsService: DropDownListsApiService,
              public abiTypeAheadService: AbiTypeaheadApiService,
              private taxonomyDataService: TaxonomyDataService) {
  }

  public ngOnInit(): void {
    this.dtcSelectedUnspscRecord = new UnspscRecord();
    this.isInUse = this.abiCatalogRecordModel.inUseIndicator === 'Y';
    if (this.abiCatalogRecordModel.criticalItemCategoryRef) {
      this.selectedCriticalItem = this.abiCatalogRecordModel.criticalItemCategoryRef.id;
    }
  }

  public ngOnChanges(changes) {
    if (this.abiCatalogRecordModel.criticalItemCategoryRef) {
      this.selectedCriticalItem = this.abiCatalogRecordModel.criticalItemCategoryRef.id;
    }
  }

  public onTaxonomyCancelButtonClicked() {
    this.showTaxonomyControl = false;
  }

  public onTaxonomyUpdateButtonClicked(value) {
    this.dtcSelectedUnspscRecord = value;
    this.showTaxonomyControl = false;
    if (this.dtcSelectedUnspscRecord === null) {
      this.abiCatalogRecordModel.unspscCode = null;
      this.abiCatalogRecordModel.unspscSegment = null;
      this.abiCatalogRecordModel.unspscFamily = null;
      this.abiCatalogRecordModel.unspscClass = null;
      this.abiCatalogRecordModel.unspscCommodity = null;
    } else {
      this.abiCatalogRecordModel.unspscCode = this.taxonomyDataService.getUnspscCode(this.dtcSelectedUnspscRecord);
      this.abiCatalogRecordModel.unspscSegment = this.dtcSelectedUnspscRecord.segmentTitle;
      this.abiCatalogRecordModel.unspscFamily = this.dtcSelectedUnspscRecord.familyTitle;
      this.abiCatalogRecordModel.unspscClass = this.dtcSelectedUnspscRecord.classTitle;
      this.abiCatalogRecordModel.unspscCommodity = this.dtcSelectedUnspscRecord.commodityTitle;
    }
  }

  public isUseIndicatorChanges(value: boolean): void {
    this.abiCatalogRecordModel.inUseIndicator = value ? 'Y' : 'N';
  }

  public setCriticalItemRef(value) {
    if (!value || typeof value !== 'string') {
      this.abiCatalogRecordModel.criticalItemCategoryRef = null;
    } else if (typeof value === 'string') {
      for (let i: number = 0; i < this.abiDropDownListsService.criticalItemCategoryList.length; i++) {
        if (this.abiDropDownListsService.criticalItemCategoryList[i].value === value && this.abiCatalogRecordModel.criticalItemCategoryRef) {

          this.abiCatalogRecordModel.criticalItemCategoryRef.id = value;
          this.abiCatalogRecordModel.criticalItemCategoryRef.name = this.abiDropDownListsService.criticalItemCategoryList[i].text;
          break;
        }
      }
    }
  }

}
