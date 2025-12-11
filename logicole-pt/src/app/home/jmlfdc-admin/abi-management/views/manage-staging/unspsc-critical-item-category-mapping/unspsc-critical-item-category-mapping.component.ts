import {AfterContentChecked, Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcMessageBoxComponent,
  LcSortByField
} from '@lc-common-components';
import {saveAs} from 'file-saver';
import {AbiCollectionManagerApiService} from '../../../services/abi-collection-manager-api.service';
import {NotificationService, StateNavigationService} from '../../../../../../services/core';
import {CollectionColumn} from '../../../models/collection-column.model';
import {MessageBoxConfiguration} from '@lc-app-models';
import {RouteConstants} from '../../../../../../constants';
import {UtilService} from '../../../../../../services/util.service';
import {FilterField} from '../../../../../../common-components/lc-data-wrapper/model/filter-field';
import {UnspscCriticalItemCategoryMapRecord} from '../../../models/unspsc-critical-item-category-map-record.model';
import {CriticalItemCategoryRef} from '../../../models/critical-item-category-record.model';
import {UnspscCriticalItemCategoryMapDataService} from '../../../services/unspsc-critical-item-category-map-data.service';

@Component({
  selector: 'lc-unspsc-critical-item-category-mapping',
  templateUrl: './unspsc-critical-item-category-mapping.component.html'
})
export class UnspscCriticalItemCategoryMappingComponent implements OnInit, AfterContentChecked {

  public collectionRowToDelete: string;
  public loadingData: boolean;
  public queryObjectKeys: string[];
  @ViewChild('collectionDataWrapper', { static: true })
  public collectionDataWrapper: LcDataWrapperComponent;
  public collectionDataWrapperSettings: LcDataWrapperSettings = {
    id: 'collectionDataWrapper',
    sortSettings: {
      defaultSortField: '',
      sortDirection: '',
      sortFields: []
    },
    filterSettings: {
      placeholder: 'Filter...',
      fields: []
    },
    paginationSettings: {
      itemsPerPage: 100
    }
  };
  @ViewChild('confirmationMessageBox', { static: true })
  public confirmationMessageBox: LcMessageBoxComponent;
  public confirmationMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showCloseButton: false,
    showOkCancelButtons: false
  };


  constructor(private logger: LoggerService,
              public abiCollectionManagerService: AbiCollectionManagerApiService,
              public unspscCriticalItemCategoryMapDataService: UnspscCriticalItemCategoryMapDataService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.abiCollectionManagerService.collectionData = [];
    this.abiCollectionManagerService.collectionQueryObject = null;
    this.abiCollectionManagerService.selectedCollectionName = 'unspscCriticalItemCategoryMap';

      this.abiCollectionManagerService.getCollectionInfo(this.abiCollectionManagerService.selectedCollectionName).subscribe(response => {
        this.clearFilters(response);
        this.abiCollectionManagerService.selectedCollectionInfo = response;

        for ( let i = 0; i < this.abiCollectionManagerService.selectedCollectionInfo.columns.length; i++){

          if (this.abiCollectionManagerService.selectedCollectionInfo.columns[i].columnName === 'criticalItemCategoryRef') {
            this.abiCollectionManagerService.selectedCollectionInfo.columns[i].dataType = 'string';
          }
        }

        this.generateCollectionEditorColumns();
        this.updateDataWrapperSettings();
        this.generateQueryObject();
        this.generateQueryFieldArray();
        this.abiCollectionManagerService.collectionData = [];
        this.abiCollectionManagerService.getRecordCountForCollection(this.abiCollectionManagerService.selectedCollectionName).subscribe(response => {
          this.abiCollectionManagerService.collectionDataRecordCount = response;
          this.onRefreshCollectionData();
        });
      });

  }

  public ngAfterContentChecked(): void {
    if (this.abiCollectionManagerService.refreshDataCollections) {
      this.abiCollectionManagerService.refreshDataCollections = false;
      this.onRefreshCollectionData();
    }
  }

  public onSelectedCollectionNameChanged(): void {
    if (this.abiCollectionManagerService.selectedCollectionName === 'unspscCriticalItemCategoryMap') {
      this.navigationService.navigateToState(RouteConstants.UNSPSC_CRITICAL_ITEM_CATEGORY_MAPPING);
      return;
    } else {
      this.navigationService.navigateToState(RouteConstants.ABI_STAGING_MANAGE_DATA_COLLECTIONS_UTILITY, false);
      return;
    }
  }

  public onRefreshCollectionData() {
    this.abiCollectionManagerService.collectionData = [];

    this.loadingData = true;
    this.abiCollectionManagerService.getCollectionData(this.abiCollectionManagerService.selectedCollectionName,
      this.abiCollectionManagerService.collectionQueryObject).subscribe(response => {
        this.abiCollectionManagerService.collectionData = response;
        this.unspscCriticalItemCategoryMapDataService.tempData = [];


        for (let i = 0; i < this.abiCollectionManagerService.collectionData.length; i++){
          this.unspscCriticalItemCategoryMapDataService.tempData[i] = new UnspscCriticalItemCategoryMapRecord();
          this.unspscCriticalItemCategoryMapDataService.tempData[i].unspscCode = this.abiCollectionManagerService.collectionData[i].unspscCode;
          this.unspscCriticalItemCategoryMapDataService.tempData[i].criticalItemCategoryRef = new CriticalItemCategoryRef();
          this.unspscCriticalItemCategoryMapDataService.tempData[i].criticalItemCategoryRef.id = this.abiCollectionManagerService.collectionData[i].criticalItemCategoryRef.id;
          this.unspscCriticalItemCategoryMapDataService.tempData[i].criticalItemCategoryRef.name = this.abiCollectionManagerService.collectionData[i].criticalItemCategoryRef.name;

          this.abiCollectionManagerService.collectionData[i].criticalItemCategoryRef = this.abiCollectionManagerService.collectionData[i].criticalItemCategoryRef.name;
        }

        this.collectionDataWrapper.populateDataList(this.abiCollectionManagerService.collectionData);
        this.loadingData = false;
      },
      () => this.loadingData = false
    );
  }

  public onCreateNewCollectionRecordClicked(): void {
    this.abiCollectionManagerService.collectionRowBeingEdited = {};
    this.abiCollectionManagerService.addOrEditMode = 'Add';
    for (let i = 0; i < this.abiCollectionManagerService.selectedCollectionInfo.columns.length; i++) {
      const propName = this.abiCollectionManagerService.selectedCollectionInfo.columns[i].columnName;
      this.abiCollectionManagerService.collectionRowBeingEdited[propName] = null;
    }
    this.setAllowDeleteFlag();
    this.navigationService.navigateToState(RouteConstants.EDIT_UNSPSC_CRITICAL_ITEM_CATEGORY_MAPPING);
  }

  public onDownloadCollectionDataFileClicked(): void {
    this.abiCollectionManagerService.downloadCollectionData(this.abiCollectionManagerService.selectedCollectionName).subscribe(response => {
      const file = new Blob([response], {type: 'text/plain;charset=utf-8'});
      const exportFilename = this.abiCollectionManagerService.selectedCollectionName + '.tsv';
      saveAs(file, exportFilename);
    });
  }

  public onManageCollectionsTableCallback(command, record) {
    switch (command) {
      case 'editCollectionRow':
        this.abiCollectionManagerService.addOrEditMode = 'Edit';
        this.abiCollectionManagerService.collectionRowBeingEdited = JSON.parse(JSON.stringify(record));
        this.navigationService.navigateToState(RouteConstants.EDIT_UNSPSC_CRITICAL_ITEM_CATEGORY_MAPPING);
        break;
      case 'deleteCollectionRow':
        let continueWithDelete = true;
        window.scroll(0, 0);
        this.abiCollectionManagerService.selectedCollectionRecordId = record.id;
        const cleanedObject = this.cleanRecordFields(record);
        this.collectionRowToDelete = JSON.stringify(cleanedObject, null, 3);
        if (record.hasOwnProperty('allowDelete')) {
          if (record.allowDelete === false) {
            this.notificationService.errorMsg('This record cannot be deleted.');
            continueWithDelete = false;
          }
        }
        if (continueWithDelete) {
          this.confirmationMessageBox.showDialog();
        }
        break;
      default:
        break;
    }
  }

  private onConfirmDeleteCollectionRecordClicked(): void {
    this.abiCollectionManagerService.deleteCollectionRecord(this.abiCollectionManagerService.selectedCollectionName,
      this.abiCollectionManagerService.selectedCollectionRecordId).subscribe((response) => {
        if (response === 0){
          if (this.abiCollectionManagerService.selectedCollectionName === 'CriticalItemCategory'){
            this.notificationService.errorMsg('No record was deleted, this Critical Item Category is in use.');
          } else {
            this.notificationService.errorMsg('No record was deleted.');
          }
        } else {
          this.notificationService.successMsg('Collection record was successfully deleted.');
        }
      this.onRefreshCollectionData();
    });
  }

  private generateCollectionEditorColumns(): void {
    this.abiCollectionManagerService.collectionEditorColumns = [];

    for (let i = (this.abiCollectionManagerService.selectedCollectionInfo.columns.length - 1); i >= 0 ; i--) {
      if (this.abiCollectionManagerService.selectedCollectionInfo.columns[i].columnName === 'id') {
        continue;
      }
      const column: CollectionColumn = this.abiCollectionManagerService.selectedCollectionInfo.columns[i];
      const gridColumn: any = this.createGridColumn(column);
      this.abiCollectionManagerService.collectionEditorColumns.push(gridColumn);
    }
  }

  private updateDataWrapperSettings(): void {
    this.collectionDataWrapperSettings.title = 'UNSPSC to Critical Item Category Mapping';

    const sortFields: LcSortByField[] = [];
    const filterFields: string[] = [];
    const dataFields: FilterField[] = [];
    this.abiCollectionManagerService.collectionEditorColumns.forEach(column => {
      sortFields.push({name: column.field, label: column.title});
      filterFields.push(column.field);
      dataFields.push(
        {
          label: column.field,
          name: column.field,
          selected: true
        });
    });
    const defaultSortField = sortFields[0].name;
    this.collectionDataWrapperSettings.sortSettings = {
      sortFields,
      defaultSortField,
      sortDirection: ''
    };
    this.collectionDataWrapperSettings.filterSettings.fields = filterFields;
    this.collectionDataWrapperSettings.filterSettings.filterFields = dataFields;
  }

  private generateQueryObject(): void {
    this.abiCollectionManagerService.collectionQueryObject = {};
    for (let i = 0; i < this.abiCollectionManagerService.selectedCollectionInfo.columns.length; i++) {
      if (this.abiCollectionManagerService.selectedCollectionInfo.columns[i].columnName === 'id') {
        continue;
      }
      const columnName: string = this.abiCollectionManagerService.selectedCollectionInfo.columns[i].columnName;
      this.abiCollectionManagerService.collectionQueryObject[columnName] = null;
    }
  }

  private generateQueryFieldArray(): void {
    this.queryObjectKeys = [];
    const keys = Object.keys(this.abiCollectionManagerService.collectionQueryObject);
    for (const key of keys) {
      this.queryObjectKeys.push(key);
    }
  }

  private createGridColumn(column: CollectionColumn): any {
    const newColumn: any = {
      title: this.getColumnTitle(column.columnName),
      field: column.columnName,
      show: this.isColumnVisible(column),
      sortable: column.columnName,
      type: this.getGridColumnType(column.dataType),
      filter: {},
      filterData: null,
      tooltip: null,
      iconClass: null,
    };
    newColumn.filter[column.columnName] = newColumn.type;
    return newColumn;
  }

  private isColumnVisible(column: CollectionColumn): boolean {
    return column.dataType !== 'ObjectIdColumnType';
  }

  private getGridColumnType(dataType: string): string {
    let columnType = 'text';
    switch (dataType) {
      case 'ObjectIdColumnType':
      case 'StringColumnType':
        columnType = 'text';
        break;
      case 'NumberColumnType':
        columnType = 'text';
        break;
    }
    return columnType;
  }

  private clearFilters(data: any): void {
    this.abiCollectionManagerService.filteredCollectionData = data;
    this.abiCollectionManagerService.collectionEditorLastColumnFilters = {};
  }

  private cleanRecordFields(obj: any): any {
    delete obj._isDeleted;
    delete obj.refHash;
    delete obj.ref;
    return obj;
  }

  public showDownloadAllDataButton(): boolean {
    return this.abiCollectionManagerService.selectedCollectionName !== 'enterpriseProductIdentifierType';
  }

  private setAllowDeleteFlag(): void {
    if (this.abiCollectionManagerService.selectedCollectionName === 'enterpriseProductIdentifierType') {
      this.abiCollectionManagerService.collectionRowBeingEdited.allowDelete = true;
    } else {
    }
  }

  public dataUpdated(data: any[]): void {
    this.abiCollectionManagerService.collectionData = data || [];
  }

  public confirmationButtonClicked(value: string): void {
    if (value === 'Yes') {
      this.onConfirmDeleteCollectionRecordClicked();
    }
  }
  public getColumnTitle(name: string): string {
    if (name === 'criticalItemCategoryRef') {
      return 'Critical Item Category';
    } else if (name === 'unspscCode') {
      return 'Unspsc Code';
    }
    return name;


}
}
