import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSortByField} from '@lc-common-components';
import {SearchAndReplaceType} from '../../../models/search-and-replace-type.model';
import {AbiSearchAndReplaceManagementApiService} from '../../../services/abi-search-and-replace-management-api.service';
import {LoggerService, NotificationService} from '../../../../../../services/core';

@Component({
  selector: 'lc-search-and-replace-utility',
  templateUrl: './search-and-replace-utility.component.html'
})
export class SearchAndReplaceUtilityComponent implements OnInit {

  public selectedField: string;
  public searchFieldOptions: any[] = [
    {text: 'Descriptions', value: SearchAndReplaceType.DESCRIPTIONS},
    {text: 'Manufacturer Name', value: SearchAndReplaceType.MANUFACTURER_NAME},
    {text: 'Product Noun', value: SearchAndReplaceType.PRODUCT_NOUN},
    {text: 'Product Type', value: SearchAndReplaceType.PRODUCT_TYPE}
  ];
  public searchForText: string;
  public replaceWithText: string;
  public matchingData: Array<any>;
  public matchEntireAttribute: boolean;
  private recordsUpdatedCount: number;
  private tableHeading: string = '';
  public showLoadingIcon: boolean;
  public searchAndReplaceColumns: any[];
  private descriptionColumns = [
    {title: 'ID', field: 'id', show: false, sortable: 'id', type: 'text', filter: null, filterData: null},
    {
      title: 'Enterprise Product Identifier',
      field: 'enterpriseProductIdentifier',
      show: true,
      sortable: 'enterpriseProductIdentifier',
      type: 'text',
      filter: {enterpriseProductIdentifier: 'text'},
      filterData: null
    },
    {
      title: 'Short Item Description',
      field: 'shortItemDescription',
      show: true,
      sortable: 'shortItemDescription',
      type: 'text',
      filter: {shortItemDescription: 'text'},
      filterData: null
    },
    {
      title: 'Long Item Description',
      field: 'longItemDescription',
      show: true,
      sortable: 'longItemDescription',
      type: 'text',
      filter: {longItemDescription: 'text'},
      filterData: null
    },
    {
      title: 'Full Description',
      field: 'fullDescription',
      show: true,
      sortable: 'fullDescription',
      type: 'text',
      filter: {fullDescription: 'text'},
      filterData: null
    },
    {
      title: 'Clinical Description',
      field: 'clinicalDescription',
      show: true,
      sortable: 'clinicalDescription',
      type: 'text',
      filter: {clinicalDescription: 'text'},
      filterData: null
    },
    {
      title: 'Catalog Source',
      field: 'catalogSource',
      show: true,
      sortable: 'catalogSource',
      type: 'text',
      filter: {catalogSource: 'text'},
      filterData: null
    },
    {
      title: 'Record Status',
      field: 'recordStatus',
      show: true,
      sortable: 'recordStatus',
      type: 'text',
      filter: {recordStatus: 'text'},
      filterData: null
    },
    {
      title: 'In Use?',
      field: 'inUseIndicator',
      show: true,
      sortable: 'inUseIndicator',
      type: 'text',
      filter: {inUseIndicator: 'text'},
      filterData: null
    },
  ];
  private manufacturerColumns = [
    {title: 'ID', field: 'id', show: false, sortable: 'id', type: 'text', filter: null, filterData: null},
    {
      title: 'Enterprise Product Identifier',
      field: 'enterpriseProductIdentifier',
      show: true,
      sortable: 'enterpriseProductIdentifier',
      type: 'text',
      filter: {enterpriseProductIdentifier: 'text'},
      filterData: null
    },
    {
      title: 'Manufacturer',
      field: 'manufacturer',
      show: true,
      sortable: 'manufacturer',
      type: 'text',
      filter: {manufacturer: 'text'},
      filterData: null
    },
    {
      title: 'Catalog Source',
      field: 'catalogSource',
      show: true,
      sortable: 'catalogSource',
      type: 'text',
      filter: {catalogSource: 'text'},
      filterData: null
    },
    {
      title: 'Record Status',
      field: 'recordStatus',
      show: true,
      sortable: 'recordStatus',
      type: 'text',
      filter: {recordStatus: 'text'},
      filterData: null
    },
    {
      title: 'In Use?',
      field: 'inUseIndicator',
      show: true,
      sortable: 'inUseIndicator',
      type: 'text',
      filter: {inUseIndicator: 'text'},
      filterData: null
    },
  ];
  private productNounColumns = [
    {title: 'ID', field: 'id', show: false, sortable: 'id', type: 'text', filter: null, filterData: null},
    {
      title: 'Enterprise Product Identifier',
      field: 'enterpriseProductIdentifier',
      show: true,
      sortable: 'enterpriseProductIdentifier',
      type: 'text',
      filter: {enterpriseProductIdentifier: 'text'},
      filterData: null
    },
    {
      title: 'Product Noun',
      field: 'productNoun',
      show: true,
      sortable: 'productNoun',
      type: 'text',
      filter: {productNoun: 'text'},
      filterData: null
    },
    {
      title: 'Catalog Source',
      field: 'catalogSource',
      show: true,
      sortable: 'catalogSource',
      type: 'text',
      filter: {catalogSource: 'text'},
      filterData: null
    },
    {
      title: 'Record Status',
      field: 'recordStatus',
      show: true,
      sortable: 'recordStatus',
      type: 'text',
      filter: {recordStatus: 'text'},
      filterData: null
    },
    {
      title: 'In Use?',
      field: 'inUseIndicator',
      show: true,
      sortable: 'inUseIndicator',
      type: 'text',
      filter: {inUseIndicator: 'text'},
      filterData: null
    },
  ];
  private productTypeColumns = [
    {title: 'ID', field: 'id', show: false, sortable: 'id', type: 'text', filter: null, filterData: null},
    {
      title: 'Enterprise Product Identifier',
      field: 'enterpriseProductIdentifier',
      show: true,
      sortable: 'enterpriseProductIdentifier',
      type: 'text',
      filter: {enterpriseProductIdentifier: 'text'},
      filterData: null
    },
    {
      title: 'Product Type',
      field: 'productType',
      show: true,
      sortable: 'productType',
      type: 'text',
      filter: {productType: 'text'},
      filterData: null
    },
    {
      title: 'Catalog Source',
      field: 'catalogSource',
      show: true,
      sortable: 'catalogSource',
      type: 'text',
      filter: {catalogSource: 'text'},
      filterData: null
    },
    {
      title: 'Record Status',
      field: 'recordStatus',
      show: true,
      sortable: 'recordStatus',
      type: 'text',
      filter: {recordStatus: 'text'},
      filterData: null
    },
  ];
  @ViewChild('searchReplaceDataWrapper')
  public searchReplaceDataWrapper: LcDataWrapperComponent;
  public searchReplaceDataWrapperSettings: LcDataWrapperSettings = {
    id: 'searchReplaceDataWrapper',
    title: this.tableHeading,
    filterSettings: {
      fields: [],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [],
      sortDirection: '-',
      defaultSortField: ''
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };

  constructor(private logger: LoggerService,
              private abiSearchAndReplaceManagementService: AbiSearchAndReplaceManagementApiService,
              private notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.selectedField = SearchAndReplaceType.DESCRIPTIONS;
    this.resetGrid(this.descriptionColumns);
    this.matchEntireAttribute = false;
  }

  public searchFieldChanged(field: string): void {
    switch (field) {
      case SearchAndReplaceType.DESCRIPTIONS:
        this.resetGrid(this.descriptionColumns);
        break;
      case SearchAndReplaceType.MANUFACTURER_NAME:
        this.resetGrid(this.manufacturerColumns);
        break;
      case SearchAndReplaceType.PRODUCT_NOUN:
        this.resetGrid(this.productNounColumns);
        break;
      case SearchAndReplaceType.PRODUCT_TYPE:
        this.resetGrid(this.productTypeColumns);
        break;
      default:
      // Do nothing
    }
  }

  public isSearchPreviewDisabled(): boolean {
    return this.searchForText.trim().length === 0;
  }

  public isSearchAndReplaceDisabled(): boolean {
    return this.isSearchPreviewDisabled() || this.replaceWithText.trim().length === 0;
  }

  public onSearchPreviewButtonClicked(): void {
    const attribute: string = this.selectedField;
    this.matchingData = [];
    this.displayLoadingIcon();

    this.abiSearchAndReplaceManagementService.searchForWordInStagingRecords(this.selectedField,
      this.searchForText,
      this.matchEntireAttribute).subscribe(response => {
        this.tableHeading = `Find '${this.searchForText}' in ${attribute} attributes.`;
        this.searchReplaceDataWrapperSettings.title = 'Search Preview';
        this.matchingData = response;
        this.searchReplaceDataWrapper.populateDataList(this.matchingData);
        this.hideLoadingIcon();
      },
      () => this.hideLoadingIcon()
    );
  }

  public onSearchAndReplaceButtonClicked(): void {
    const attribute: string = this.selectedField;
    this.matchingData = [];
    this.displayLoadingIcon();
    this.abiSearchAndReplaceManagementService.replaceWordInStagingRecords(this.selectedField,
      this.searchForText,
      this.replaceWithText,
      this.matchEntireAttribute).subscribe(response => {
        const idsThatWereUpdated: Array<string> = response;
        this.recordsUpdatedCount = idsThatWereUpdated.length;
        this.notificationService.successMsg('Update successful');
        this.abiSearchAndReplaceManagementService.getRecordsInIdList(this.selectedField, idsThatWereUpdated).subscribe(response => {
            this.tableHeading = `Replaced '${this.searchForText}' with '${this.replaceWithText}' in
              ${attribute} attributes. ${this.recordsUpdatedCount} records were updated.`;
            this.searchReplaceDataWrapperSettings.title = 'Search and Replace Results';
            this.matchingData = response;
            this.searchReplaceDataWrapper.populateDataList(this.matchingData);
            this.hideLoadingIcon();
          },
          () => this.hideLoadingIcon()
        );
      }
    );
  }

  private resetGrid(columns: any[]) {
    this.searchAndReplaceColumns = columns;
    this.matchingData = null;
    this.searchForText = '';
    this.replaceWithText = '';

    const sortFields: LcSortByField[] = [];
    const filterFields: string[] = [];
    this.searchAndReplaceColumns.forEach(column => {
      sortFields.push({name: column.field, label: column.title});
      filterFields.push(column.field);
    });

    this.searchReplaceDataWrapperSettings.sortSettings.sortFields = sortFields;
    this.searchReplaceDataWrapperSettings.sortSettings.defaultSortField = sortFields[1].name;
    this.searchReplaceDataWrapperSettings.filterSettings.fields = filterFields;
  }

  private displayLoadingIcon(): void {
    this.tableHeading = '';
    this.showLoadingIcon = true;
  }

  private hideLoadingIcon(): void {
    this.showLoadingIcon = false;
  }

  public dataUpdated(data: any[]): void {
    this.matchingData = data || [];
  }

}
