import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {PageChangedEvent} from 'ngx-bootstrap/pagination';
import {LcDataWrapperSettings} from './model';
import {StringArrayCaseInsensitiveSortPipe} from '../../pipes/string-array-case-insensitive-sort.pipe';
import {LoggerService} from '@lc-logger-service';
import {FilterField} from './model/filter-field';

@Component({
  selector: 'lc-data-wrapper',
  templateUrl: './lc-data-wrapper.component.html'
})
export class LcDataWrapperComponent implements OnInit {

  @Input() public settings: LcDataWrapperSettings;
  @Input() public useBuiltInTable: boolean = false;
  @Input() public isMultiSelectEnabled: boolean = false;
  @Input() public recordIdentifier: string = 'id';
  @Input() public isLoading: boolean;
  @Input() public collectOrderedDataMap: boolean = false;
  @Input() public uniqueElementIndex: string = ''; // OPTIONAL - Use if table is used in a loop

  // Used if the data is available when component is initialized, otherwise, use populateDataList()
  @Input()
  public dataList: any[];

  @Input()
  public itemsPerPage: number;

  @Input()
  public pagingSelections: Array<number> = new Array<number>();

  @Input()
  public selectInputOptions: Array<string> = new Array<string>();

  @Input()
  public buttonGroupData: Array<string> = new Array<string>();

  // Callback when data list is manipulated. Returns ALL data, not just data displayed in wrapper. Needed when original list needs to keep in sync with displayed, sorted, filtered list
  @Output() public allDataUpdated: EventEmitter<any[]> = new EventEmitter<any[]>(true);

  // Callback when data list is manipulated. Returns the data so content within wrapper can be updated
  @Output() public dataDisplayUpdated: EventEmitter<any[]> = new EventEmitter<any[]>(true);

  // Callback when a header button is clicked. Only required when providing a LcHeaderButton
  @Output() public headerButtonClicked: EventEmitter<string> = new EventEmitter<string>();

  // Callback when a content view changes. Only required when providing a LcContentSettings
  @Output() public contentViewChanged: EventEmitter<string> = new EventEmitter<string>();

  // Callback when a filter changes.
  @Output() public filterChanged: EventEmitter<FilterField[]> = new EventEmitter<FilterField[]>();

  // Callback filterText.
  @Output() public filterTextChanged: EventEmitter<string> = new EventEmitter<string>();

  @Output() public refreshButtonClicked: EventEmitter<void> = new EventEmitter<void>();

  @Output() public actionsEnabledChanged: EventEmitter<boolean> = new EventEmitter<boolean>();

  @Output() public selectedInputChanged: EventEmitter<string> = new EventEmitter<string>();

  @Output() public buttonGroupSelectionsChanged: EventEmitter<Array<string>> = new EventEmitter<Array<string>>();

  public filterText: string = '';
  protected originalDataList: any[];
  public workingDataList: any[];
  public displayedDataList: any[];
  protected currentSort: string;
  public currentViewId: string;
  public currentPageNumber: number;
  public totalDataListCount: number;
  public showFilter: boolean;
  public showSimpleFilter: boolean;
  public showSort: boolean;
  public showPaging: boolean;
  public maxPagingSize = 10;
  public showRefresh: boolean;
  public showExport: boolean;
  public showButtonGroup: boolean;
  public showSelectInput: boolean;
  public recordCount: number;
  public showHeading: boolean;

  public showDisableActions: boolean;
  public actionsEnabled: boolean = true;
  public disableActionsText: string;
  public selectedItem: string;


  private _orderedDataMap: Map<number, any>;
  public _headerDivClass: string;
  public titleTextSize: string;
  public isCollapsible = false;
  public isCollapsed = false;


  public get orderedDataMap() {
    return this._orderedDataMap;
  }

  constructor(private logger: LoggerService,
    private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe) {
  }

  public ngOnInit(): void {
    this.initializeDefaultSettings();
    this.currentViewId = this.settings.contentSettings ? this.settings.contentSettings.defaultViewId : null;
    this.contentViewChanged.emit(this.currentViewId);
    this.determineContentSettings();

    this.populateDataList(this.dataList);
    this.addPagingOptions();
  }

  private initializeDefaultSettings(): void {
    this.settings.dataFields = this.settings.dataFields || [];
    this.initializeFilterSettings();
    this.initializeSortSettings();
    this.initializeExportSettings();
    this.isCollapsible = this.settings.isCollapsible;
    this.isCollapsed = this.settings.isCollapsed;
  }

  private initializeFilterSettings(): void {
    if (this.settings.filterSettings && this.settings.filterSettings.fields) {
      this.showSimpleFilter = true;
      this.settings.dataFields = this.settings.filterSettings.fields.map(field => {
        return {
          label: field,
          name: field,
          filterable: true
        };
      });
    }
    const filterFields = this.settings.dataFields.filter(field => field.filterable).map(field => {
      return {
        ...field,
        selected: true
      };
    });
    if (filterFields.length) {
      this.settings.filterSettings = this.settings.filterSettings || {};
      this.settings.filterSettings.filterFields = filterFields;
      this.filterChanged.emit(this.settings.filterSettings.filterFields);
    }
  }

  private initializeSortSettings(): void {
    if (this.settings.sortSettings) {
      if (this.settings.sortSettings.sortFields) {
        this.settings.dataFields = this.settings.sortSettings.sortFields.map(field => {
          return {
            label: field.label,
            name: field.name,
            sortable: true
          };
        });
      }
    }
    const sortFields = this.settings.dataFields.filter(field => field.sortable);
    if (sortFields.length) {
      this.settings.sortSettings = this.settings.sortSettings || {};
      this.settings.sortSettings.sortFields = sortFields;
      this.settings.sortSettings.sortDirection = this.settings.sortSettings.sortDirection || '';
      this.settings.sortSettings.defaultSortField = this.settings.sortSettings.defaultSortField || this.settings.sortSettings.sortFields[0].name;
    }
  }

  private initializeExportSettings(): void {
    if (this.settings.exportSettings && this.settings.exportSettings.columns) {
      this.settings.dataFields = this.settings.exportSettings.columns.map(column => {
        return {
          label: column.header,
          name: column.fieldName,
          dataType: column.dataType,
          booleanFalse: column.booleanFalse,
          booleanTrue: column.booleanTrue,
          exportable: true
        };
      });
    }
    const exportFields = this.settings.dataFields.filter(field => field.exportable).map(field => {
      return {
        header: field.label,
        fieldName: field.name,
        dataType: field.dataType,
        booleanFalse: field.booleanFalse,
        booleanTrue: field.booleanTrue
      };
    });
    if (exportFields.length) {
      this.settings.exportSettings = this.settings.exportSettings || { generateHeaders: true, fileName: new Date().getTime() + '_Export' };
      this.settings.exportSettings.generateHeaders = this.settings.exportSettings.generateHeaders !== false;
      this.settings.exportSettings.columns = exportFields;
    }
  }

  // Used when data changes from the parent's perspective, i.e. after a search
  public populateDataList(dataList: any[], skipSort?: boolean) {
    this.originalDataList = (dataList || []).slice(0);
    this.recordCount = this.originalDataList.length;
    this.workingDataList = this.originalDataList.slice(0);
    if (this.filterText) {
      this.filterResults();
    } else {
      const savedShowSort = this.showSort;
      if (skipSort) {
        this.showSort = false;
      }
      this.setupDisplayedDataList();
      if (skipSort) {
        this.showSort = savedShowSort;
      }
    }
  }

  public getExportButtonTitle(): string {
    const extension = (this.settings.exportSettings.exportAsExcelCsv) ? 'to Excel' : 'as CSV';
    let buttonTitle = 'Export data ' + extension;
    if (this.settings.exportSettings && this.settings.exportSettings.exportButtonTooltipExtension) {
      buttonTitle = 'Export ' + this.settings.title + ' table data ' + this.settings.exportSettings.exportButtonTooltipExtension + extension;
    } else if (this.settings.title) {
      buttonTitle = 'Export ' + this.settings.title + ' table data ' + extension;
    }
    return buttonTitle;
  }

  protected determineContentSettings(): void {
    this.determineShowFilter();
    this.determineShowSort();
    this.determineShowPaging();
    this.determineInitialSelectedItem();
    this.showRefresh = this.settings.showRefresh;
    this.showExport = (this.settings.showExport != null && this.settings.showExport === false) ? false : true;
    this.showDisableActions = this.settings.showDisableActions;
    this.showButtonGroup = this.settings.showButtonGroup;
    this.showSelectInput = this.settings.showSelectInput;
    if (this.showDisableActions) {
      this.setDisableEnableActions();
    }
    this.showHeading = true;
    if (this.settings.showHeading != null) {
      this.showHeading = this.settings.showHeading;
    }
    this.determineHeaderDivClass();
    this.determineTitleTextSize();
  }

  protected determineHeaderDivClass(): void {
    const isInnerObject = this.settings.isInnerObject;
    if (isInnerObject) {
      this._headerDivClass = 'card-header lc-card-header';
    } else {
      this._headerDivClass = 'card-header bg-gradient-secondary lc-card-header text-white';
    }
  }

  protected determineShowFilter(): void {
    const content = this.settings.contentSettings;
    let filtering = true;
    if (content) {
      filtering = content.contentViews.find(view => view.id === this.currentViewId).showFiltering;
    }
    this.showFilter = this.settings.filterSettings && filtering;
  }

  protected determineShowSort(): void {
    const content = this.settings.contentSettings;
    let sorting = true;
    if (content) {
      sorting = content.contentViews.find(view => view.id === this.currentViewId).showSorting;
    }
    this.showSort = this.settings.sortSettings && sorting;
  }

  protected determineShowPaging(): void {
    const content = this.settings.contentSettings;
    let paging = true;
    if (content) {
      paging = content.contentViews.find(view => view.id === this.currentViewId).showPagination;
    }
    this.showPaging = this.settings.paginationSettings && paging;
  }

  protected determineInitialSelectedItem() {
    if (this.selectInputOptions && this.selectInputOptions.length > 0) {
      this.selectedItem = this.selectInputOptions[0];
    }
  }

  protected determineTitleTextSize() {
    const textSize = this.settings.titleTextSize;
    if (textSize != null) {
      this.titleTextSize = textSize;
    } else {
      this.titleTextSize = 'h5';
    }
  }

  public filterResults(): void {
    if (this.filterText) {
      this.workingDataList = this.originalDataList.filter(obj => {
        for (const field of this.settings.filterSettings.filterFields) {
          if (!field.selected) {
            continue;
          }
          const property: number | string | boolean = this.getProperty(obj, field.name);
          // If the property isn't defined include the data. This is used for our own custom filtering in the component
          // See the cart component for filtering nested lists
          switch (this.settings.id){
            case 'cartComponentWrapper' :
              return true;
              break;
            case 'reviewListComponentWrapper':
              return true;
              break;
          }
          if (String(property) && String(property).toString().toLowerCase().includes(this.filterText.toLowerCase())) {
            return true;
          }
        }
        return false;
      });
    } else {
      this.workingDataList = this.originalDataList;
    }
    this.filterTextChanged.emit(this.filterText);
    this.setupDisplayedDataList();
  }

  private getProperty(value: { [key: string]: any }, key: string): number | string {
    if (value == null || typeof value !== 'object') {
      return undefined;
    }

    const keys: string[] = key.split('.');
    let result: any = value[keys.shift()];

    for (const key of keys) {
      if (result == null) { // check null or undefined
        return undefined;
      }

      result = result[key];
    }

    return result;
  }

  public updateSort(sort: string): void {
    this.currentSort = sort;
    this.setupDisplayedDataList();
  }

  public _headerButtonClicked(action: string, callback?: Function) {
    this.headerButtonClicked.emit(action);
    if (callback) {
      callback();
    }
  }

  public refreshList(): void {
    this.refreshButtonClicked.emit();
  }

  public contentSelectionChanged(): void {
    this.contentViewChanged.emit(this.currentViewId);
    this.determineContentSettings();
    this.setupDisplayedDataList();
  }

  public pageChanged(event: PageChangedEvent): void {
    const startItem = (event.page - 1) * event.itemsPerPage;
    const endItem = event.page * event.itemsPerPage;
    this.displayedDataList = this.workingDataList.slice(startItem, endItem);
    this.dataDisplayUpdated.emit(this.displayedDataList);
  }

  protected setupDisplayedDataList(): void {
    if (this.showSort && this.workingDataList && this.workingDataList.length) {
      this.currentSort = this.currentSort || (this.settings.sortSettings.sortDirection + this.settings.sortSettings.defaultSortField);

      if (this.settings.sortSettings.customSort) {
        this.workingDataList = this.settings.sortSettings.customSort(this.workingDataList, this.currentSort);
      } else {
        this.workingDataList = this.stringArrayCaseInsensitiveSortPipe.transform(this.workingDataList, this.currentSort);
      }
    }

    if (this.showPaging) {
      this.currentPageNumber = 1;
      this.totalDataListCount = this.workingDataList.length;
      this.displayedDataList = this.workingDataList.slice(0, this.settings.paginationSettings.itemsPerPage);
    } else {
      this.displayedDataList = this.workingDataList;
    }

    this.dataDisplayUpdated.emit(this.displayedDataList);
    this.allDataUpdated.emit(this.workingDataList);
    if (this.collectOrderedDataMap) {
      this.setOrderedDataMap();
    }
  }

  private addPagingOptions() {
    let index = 0;
    if (this.pagingSelections.length < 1) {
      this.pagingSelections.push(5);
      this.pagingSelections.push(10);
      this.pagingSelections.push(25);
      this.pagingSelections.push(50);
      this.pagingSelections.push(100);
    }
    if (this.settings.paginationSettings && this.settings.paginationSettings.itemsPerPage) {
      index = this.pagingSelections.indexOf(this.settings.paginationSettings.itemsPerPage);
      if (index < 0) {
        this.pagingSelections.splice(0, 0, this.settings.paginationSettings.itemsPerPage);
        index = 0;
      }
    }
    this.itemsPerPage = this.pagingSelections[index];

  }

  public pagingSelectionChanged() {
    if (this.itemsPerPage) {
      this.settings.paginationSettings.itemsPerPage = this.itemsPerPage;
      this.contentSelectionChanged();
    }
  }

  public disableEnableActions() {
    this.actionsEnabled = !this.actionsEnabled;
    this.setDisableEnableActions();
  }

  public onButtonGroupSelectionChanged(values) {
    this.buttonGroupSelectionsChanged.emit(values);
  }

  public onSelectValueChanged(value) {
    this.selectedInputChanged.emit(value);
  }

  private setDisableEnableActions() {
    if (this.actionsEnabled) {
      this.disableActionsText = 'Actions Enabled';
    } else {
      this.disableActionsText = 'Actions Disabled';
    }
    this.actionsEnabledChanged.emit(this.actionsEnabled);
  }

  public selectAllFilters(): void {
    this.settings.filterSettings.filterFields.forEach(field => field.selected = true);
  }

  public clearAllFilters(): void {
    this.settings.filterSettings.filterFields.forEach(field => field.selected = false);
  }

  public filterOpenChanged(opened: boolean): void {
    if (!opened) {
      this.filterResults();
    }
    this.filterChanged.emit(this.settings.filterSettings.filterFields);
  }

  public resetFilter(): void {
    this.filterText = null;
    this.filterResults();
  }

  private setOrderedDataMap() {
    let index = 1;
    if (!this._orderedDataMap) {
      this._orderedDataMap = new Map();
    } else {
      this._orderedDataMap.clear();
    }
    this.displayedDataList.forEach((item) => {
      this._orderedDataMap.set(index++, item);
    });
  }
}
