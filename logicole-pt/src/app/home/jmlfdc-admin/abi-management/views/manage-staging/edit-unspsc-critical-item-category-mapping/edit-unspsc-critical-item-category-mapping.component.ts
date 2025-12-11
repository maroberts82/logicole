import {Component, Input, OnInit} from '@angular/core';
import {CollectionValidationResult} from '../../../models/collection-validation-result.model';
import {LoggerService} from '@lc-logger-service';
import {AbiCollectionManagerApiService} from '../../../services/abi-collection-manager-api.service';
import {NotificationService, StateNavigationService} from '../../../../../../services/core';
import {AbiTaxonomyApiService} from '../../../services/abi-taxonomy-api.service';
import {UnspscCriticalItemCategoryMapRecord} from '../../../models/unspsc-critical-item-category-map-record.model';
import {CriticalItemCategoryRef} from '../../../models/critical-item-category-record.model';
import {UnspscCriticalItemCategoryMapDataService} from '../../../services/unspsc-critical-item-category-map-data.service';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-edit-unspsc-critical-item-category-mapping',
  templateUrl: './edit-unspsc-critical-item-category-mapping.component.html'
})
export class EditUnspscCriticalItemCategoryMappingComponent implements OnInit{

  @Input()
  public unspscCriticalItemCategoryMapRecord: UnspscCriticalItemCategoryMapRecord = this.getRowBeingEdited();
  public validationResult: CollectionValidationResult = null;
  public taxonomyDescription: any;
  public searching: boolean = false;

  constructor(private logger: LoggerService,
              public abiDropDownListsService: DropDownListsApiService,
              public abiTaxonomyApiService: AbiTaxonomyApiService,
              public abiCollectionManagerService: AbiCollectionManagerApiService,
              public unspscCriticalItemCategoryMapDataService: UnspscCriticalItemCategoryMapDataService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
  }

  public ngOnInit(): Array<string> {
    this.taxonomyDescription = '';
    this.unspscCriticalItemCategoryMapRecord = this.getRowBeingEdited();
    const propertyList: Array<string> = [];
    for (let i = 0; i < this.abiCollectionManagerService.selectedCollectionInfo.columns.length; i++) {
      const propname = this.abiCollectionManagerService.selectedCollectionInfo.columns[i].columnName;
      propertyList.push(propname);
    }
    if (this.abiCollectionManagerService.addOrEditMode === 'Edit') {
      this.getTaxonomyLevels(this.unspscCriticalItemCategoryMapRecord.unspscCode);
    }
    return propertyList;
  }

  public onCollectionEditSaveClicked(): void {
    this.abiCollectionManagerService.validateBeforeUpsert(this.abiCollectionManagerService.selectedCollectionName,
      JSON.stringify(this.unspscCriticalItemCategoryMapRecord)).subscribe(response => {
      this.validationResult = response;
      if (this.isValid()) {
        this.upsertRecord();
      }
    });
  }

  private upsertRecord(): void {
    this.abiCollectionManagerService.upsertCollectionRecord(this.abiCollectionManagerService.selectedCollectionName, JSON.stringify(this.unspscCriticalItemCategoryMapRecord)).subscribe(() => {
      this.abiCollectionManagerService.refreshDataCollections = true;
      this.notificationService.successMsg('Changes were saved successfully.');
      this.navigationService.back();
    });
  }

  public onCollectionEditGoBackClicked(): void {
    this.navigationService.back();
  }

  public showValidationErrors(): boolean {
    return this.validationResult !== null && this.isValid() === false;
  }

  private isValid(): boolean {

    if ( this.validationResult.validationMessages === null || ! (this.validationResult.validationMessages.length === 0)  ) {
      return false;
    } else {
      return true;
    }
  }

  public setCriticalItemRef(value) {
    if (!!this.unspscCriticalItemCategoryMapRecord &&
        !!this.unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef &&
        !!this.unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef.id &&
        !(this.unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef.id === value)){

    } else if (!value || typeof value !== 'string') {
      this.unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef = null;
    } else if (typeof value === 'string') {
      for (let i: number = 0; i < this.abiDropDownListsService.criticalItemCategoryList.length; i++) {
        if (this.abiDropDownListsService.criticalItemCategoryList[i].value === value) {

          this.unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef.id = value;
          this.unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef.name = this.abiDropDownListsService.criticalItemCategoryList[i].text;
          break;
        }
      }
    }
  }

  public getRowBeingEdited(): UnspscCriticalItemCategoryMapRecord {
    if (this.unspscCriticalItemCategoryMapDataService.tempData) {
      for (let i = 0; i < this.unspscCriticalItemCategoryMapDataService.tempData.length; i++) {
        if (this.abiCollectionManagerService.collectionRowBeingEdited.criticalItemCategoryRef === this.unspscCriticalItemCategoryMapDataService.tempData[i].criticalItemCategoryRef.name &&
            this.abiCollectionManagerService.collectionRowBeingEdited.unspscCode === this.unspscCriticalItemCategoryMapDataService.tempData[i].unspscCode) {
          return this.unspscCriticalItemCategoryMapDataService.tempData[i];
        }
      }
    }
    return new UnspscCriticalItemCategoryMapRecord();

  }

  public getCriticalItemRef(unspscCode) {
    if (!this.searching && typeof unspscCode === 'number') {
      this.searching = true;

      this.getTaxonomyLevels(unspscCode);

      if (this.unspscCriticalItemCategoryMapDataService.tempData) {
        for (let i = 0; i < this.unspscCriticalItemCategoryMapDataService.tempData.length; i++) {
          if (this.unspscCriticalItemCategoryMapDataService.tempData[i].unspscCode === unspscCode) {
            this.unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef = new CriticalItemCategoryRef();
            this.unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef.id = this.unspscCriticalItemCategoryMapDataService.tempData[i].criticalItemCategoryRef.id;
            this.unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef.name = this.unspscCriticalItemCategoryMapDataService.tempData[i].criticalItemCategoryRef.name;
          }
        }
      }
    }
    this.searching = false;
  }

  public getTaxonomyLevels(unspscCode) {
    if (typeof unspscCode === 'number') {
      this.abiTaxonomyApiService.getTaxonomyLevelDetailsByUnspscCode(unspscCode).subscribe(response => {
          this.taxonomyDescription = response;
        },
        () => {
          this.taxonomyDescription = '';
      });
    }
  }
}
