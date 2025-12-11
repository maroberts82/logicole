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
import { PermissionService } from 'app/services/permission.service';

@Component({
  selector: 'lc-manage-data-collections-utility',
  templateUrl: './manage-data-collections-utility.component.html'
})
export class ManageDataCollectionsUtilityComponent implements OnInit, AfterContentChecked {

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
      itemsPerPage: 20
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
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.getABiCollectionList();
    this.abiCollectionManagerService.collectionQueryObject = null;

    if (this.utilService.isStringNullOrEmpty(this.abiCollectionManagerService.selectedCollectionName) || typeof this.abiCollectionManagerService.selectedCollectionName === 'undefined') {
      this.abiCollectionManagerService.selectedCollectionName = '';
    } else {
      this.onSelectedCollectionNameChanged();
    }
  }

  public ngAfterContentChecked(): void {
    if (this.abiCollectionManagerService.refreshDataCollections) {
      this.abiCollectionManagerService.refreshDataCollections = false;
      this.onRefreshCollectionData();
    }
  }

  private getABiCollectionList() {
    this.abiCollectionManagerService.abiCollectionList = null;
    this.abiCollectionManagerService.collectionData = [];
    this.abiCollectionManagerService.getCollectionList().subscribe(response => {
      const list: string[] = response;
      this.abiCollectionManagerService.abiCollectionList = [];
      list.forEach((item) => {
        const addToList: boolean = true;

        this.logger.info('item: ' + item + ', addToList? ' + addToList);
        if (addToList) {
          this.abiCollectionManagerService.abiCollectionList.push(item);
        }
      });
    });
  }

  public onSelectedCollectionNameChanged(): void {

    if ( typeof this.abiCollectionManagerService.selectedCollectionName !== 'undefined' && !this.utilService.isStringNullOrEmpty(this.abiCollectionManagerService.selectedCollectionName)) {

      if (this.abiCollectionManagerService.selectedCollectionName === 'unspscCriticalItemCategoryMap'){
        const isAllowed: boolean = this.permissionService.checkStates(RouteConstants.UNSPSC_CRITICAL_ITEM_CATEGORY_MAPPING.name);
        if (isAllowed) {
          this.navigationService.navigateToState(RouteConstants.UNSPSC_CRITICAL_ITEM_CATEGORY_MAPPING);
        }
        return;
      }

      this.abiCollectionManagerService.getCollectionInfo(this.abiCollectionManagerService.selectedCollectionName).subscribe(response => {
        this.clearFilters(response);
        this.abiCollectionManagerService.selectedCollectionInfo = response;

        for ( let i = 0; i < this.abiCollectionManagerService.selectedCollectionInfo.columns.length; i++){
          if (this.abiCollectionManagerService.selectedCollectionInfo.columns[i].columnName === 'criticalItemCategoryRef') {
            this.abiCollectionManagerService.selectedCollectionInfo.columns[i].columnName = 'name';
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
  }

  public onRefreshCollectionData() {
    this.abiCollectionManagerService.collectionData = [];
    this.loadingData = true;
    this.abiCollectionManagerService.getCollectionData(this.abiCollectionManagerService.selectedCollectionName,
      this.abiCollectionManagerService.collectionQueryObject).subscribe(response => {
        this.abiCollectionManagerService.collectionData = response;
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
    this.navigationService.navigateToState(RouteConstants.ABI_STAGING_DATA_COLLECTION);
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
        this.abiCollectionManagerService.collectionRowBeingEdited = this.utilService.deepCopy(record);
        this.navigationService.navigateToState(RouteConstants.ABI_STAGING_DATA_COLLECTION);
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

    for (let i = 0; i < this.abiCollectionManagerService.selectedCollectionInfo.columns.length; i++) {
      if (this.abiCollectionManagerService.selectedCollectionInfo.columns[i].columnName === 'id') {
        continue;
      }
      const column: CollectionColumn = this.abiCollectionManagerService.selectedCollectionInfo.columns[i];
      const gridColumn: any = this.createGridColumn(column);
      this.abiCollectionManagerService.collectionEditorColumns.push(gridColumn);
    }
  }

  private updateDataWrapperSettings(): void {
    this.collectionDataWrapperSettings.title = this.abiCollectionManagerService.selectedCollectionName;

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
      title: column.columnName,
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

  public showSearchPanel(): boolean {
    return this.abiCollectionManagerService.collectionQueryObject !== null;
  }

  public getInputTypeForColumnName(columnName: string): string {
    let inputType: string = 'text';
    for (let i = 0; i < this.abiCollectionManagerService.selectedCollectionInfo.columns.length; i++) {
      const col: CollectionColumn = this.abiCollectionManagerService.selectedCollectionInfo.columns[i];
      if (col.columnName === columnName) {
        if (col.dataType === 'NumberColumnType') {
          inputType = 'number';
        } else {
          inputType = 'text';
        }
        break;
      }
    }
    return inputType;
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
}
