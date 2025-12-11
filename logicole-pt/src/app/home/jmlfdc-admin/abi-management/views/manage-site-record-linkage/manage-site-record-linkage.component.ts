import {Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {SiteCatalogSearchType, SiteCatalogSearchTypeLabel} from '../../models/site-catalog-search-type.model';
import {LoggerService, NotificationService} from '../../../../../services/core';
import {UtilService} from '../../../../../services/util.service';
import {SiteCatalogRecord} from '../../models/site-catalog-record.model';
import {Source} from '../../models/site-catalog-source-record.model';
import {AbiToSiteRecordLinkManagerApiService} from '../../services/abi-to-site-record-link-manager-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AbiToSiteRecordLinkResult} from '../../models/abi-to-site-record-link-result.model';

@Component({
  selector: 'lc-manage-site-record-linkage',
  templateUrl: './manage-site-record-linkage.component.html'
})
export class ManageSiteRecordLinkageComponent implements OnInit {

  private SELECTED_ROW_CLASS = 'ag-row-selected';
  public searchType: string;
  public searchTypeOptions: any[] = [
    {text: 'NDC', value: SiteCatalogSearchType.NDC},
    {text: 'Manufacturer Name/Part Number', value: SiteCatalogSearchType.MANUFACTURER_NAME_AND_CATALOG_NUMBER},
    {text: 'Manufacturer Part Number', value: SiteCatalogSearchType.MANUFACTURER_CATALOG_NUMBER},
    {text: 'Enterprise Product Identifier', value: SiteCatalogSearchType.ENTERPRISE_PRODUCT_IDENTIFIER},
    {text: 'MMC ID', value: SiteCatalogSearchType.MMC_PRODUCT_IDENTIFIER},
    {text: 'Enterprise Item Identifier', value: SiteCatalogSearchType.ENTERPRISE_ITEM_IDENTIFIER}
  ];
  public searchField1: string;
  public searchField2: string;
  public siteCatalogData: Array<SiteCatalogRecord>;
  public selectedRows: Array<SiteCatalogRecord>;
  public updatedEnterpriseProductIdentifier: string;
  public updatedEnterpriseProductIdentifierExists: boolean;
  public showLoadingIcon: boolean;
  public linkOperationResult: AbiToSiteRecordLinkResult;
  @ViewChild('siteCatalogDataWrapper', { static: true })
  public siteCatalogDataWrapper: LcDataWrapperComponent;
  public siteCatalogDataWrapperSettings: LcDataWrapperSettings = {
    id: 'siteCatalogDataWrapper',
    title: 'Site Catalog Data',
    headerButtons: [
      {
        actionId: 'selectAll',
        text: 'Select All',
        icon: 'fa-mouse-pointer',
        tooltipSettings: {
          text: 'Click to select all records',
          ariaLabel: 'Click to select all records',
          placement: 'top'
        }
      },
      {
        actionId: 'clearAll',
        text: 'Clear All',
        icon: 'fa-minus-circle',
        tooltipSettings: {
          text: 'Click to clear selections',
          ariaLabel: 'Click to clear selections',
          placement: 'top'
        }
      }
    ],
    sortSettings: {
      defaultSortField: 'enterpriseProductIdentifier',
      sortDirection: '-',
      sortFields: [
        {label: 'Enterprise Product Identifier', name: 'enterpriseProductIdentifier'},
        {label: 'Short Item Description', name: 'shortItemDesc'},
        {label: 'Manufacturer Name', name: 'manufacturerNm'},
        {label: 'Manufacturer Catalog Number', name: 'manufCatNum'},
        {label: 'NDC', name: 'ndc'},
        {label: 'MMC ID', name: 'productSeqId'},
        {label: 'Enterprise Item Identifier', name: 'enterpriseItemIdentifier'},
        {label: 'Deleted Indicator', name: 'deleteInd'}
      ]
    },
    filterSettings: {
      placeholder: 'Filter...',
      fields: [
        'enterpriseProductIdentifier',
        'shortItemDesc',
        'manufacturerNm',
        'manufCatNum',
        'ndc',
        'productSeqId',
        'enterpriseItemIdentifier'
      ]
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };
  @ViewChild('siteCatalogSearchForm', { static: true })
  public siteCatalogSearchForm: NgForm;
  @ViewChild('siteRecordTable', {static: true})
  public siteRecordTable: ElementRef<HTMLTableElement>;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private abiToSiteRecordLinkManagerService: AbiToSiteRecordLinkManagerApiService) {
  }

  public ngOnInit(): void {
    this.searchType = SiteCatalogSearchType.NDC;
    this.siteCatalogData = [];
    this.selectedRows = [];
    this.linkOperationResult = null;
  }

  public clearSearchFields(): void {
    this.searchField1 = null;
    this.searchField2 = null;
    this.clearSearchResults();
  }

  private clearSearchResults(): void {
    this.selectedRows = [];
    this.siteCatalogData = [];
    this.updatedEnterpriseProductIdentifier = '';
    this.updatedEnterpriseProductIdentifierExists = true;
    this.linkOperationResult = null;
  }

  public getSearchField1Label(): string {
    let label: string = '';
    switch (this.searchType) {
      case SiteCatalogSearchType.NDC:
        label = SiteCatalogSearchTypeLabel.NDC;
        break;
      case SiteCatalogSearchType.MANUFACTURER_NAME_AND_CATALOG_NUMBER:
        label = SiteCatalogSearchTypeLabel.MANUFACTURER_NAME;
        break;
      case SiteCatalogSearchType.MANUFACTURER_CATALOG_NUMBER:
        label = SiteCatalogSearchTypeLabel.MANUFACTURER_CATALOG_NUMBER;
        break;
      case SiteCatalogSearchType.ENTERPRISE_PRODUCT_IDENTIFIER:
        label = SiteCatalogSearchTypeLabel.ENTERPRISE_PRODUCT_IDENTIFIER;
        break;
      case SiteCatalogSearchType.MMC_PRODUCT_IDENTIFIER:
        label = SiteCatalogSearchTypeLabel.MMC_PRODUCT_IDENTIFIER;
        break;
      case SiteCatalogSearchType.ENTERPRISE_ITEM_IDENTIFIER:
        label = SiteCatalogSearchTypeLabel.ENTERPRISE_ITEM_IDENTIFIER;
        break;
      default:
        break;
    }
    return label;
  }

  public showSearchField2(): boolean {
    let showSearchField2: boolean = false;
    switch (this.searchType) {
      case SiteCatalogSearchType.MANUFACTURER_NAME_AND_CATALOG_NUMBER:
        showSearchField2 = true;
        break;
      case SiteCatalogSearchType.NDC:
      case SiteCatalogSearchType.ENTERPRISE_PRODUCT_IDENTIFIER:
      case SiteCatalogSearchType.MMC_PRODUCT_IDENTIFIER:
      case SiteCatalogSearchType.MANUFACTURER_CATALOG_NUMBER:
      case SiteCatalogSearchType.ENTERPRISE_ITEM_IDENTIFIER:
      default:
        break;
    }
    return showSearchField2;
  }

  public getSearchField2Label(): string {
    let label: string = '';
    switch (this.searchType) {
      case SiteCatalogSearchType.MANUFACTURER_NAME_AND_CATALOG_NUMBER:
        label = SiteCatalogSearchTypeLabel.MANUFACTURER_CATALOG_NUMBER;
        break;
      case SiteCatalogSearchType.NDC:
      case SiteCatalogSearchType.ENTERPRISE_PRODUCT_IDENTIFIER:
      case SiteCatalogSearchType.MMC_PRODUCT_IDENTIFIER:
      case SiteCatalogSearchType.MANUFACTURER_CATALOG_NUMBER:
      case SiteCatalogSearchType.ENTERPRISE_ITEM_IDENTIFIER:
      default:
        break;
    }
    return label;
  }

  public onSearchButtonClicked(): void {

    this.linkOperationResult = null;
    this.showLinkResultsPanel();
    this.runSearch();
  }

  private runSearch() {
    const valid = 'VALID';
    this.showLoadingIcon = true;
    this.siteCatalogData = [];
    this.selectedRows = [];

    let encodedSearchField1: string = this.searchField1;
    let encodedSearchField2: string = this.searchField2;

    if (encodedSearchField1) {
      encodedSearchField1 = encodedSearchField1.trim();
      encodedSearchField1 = encodeURIComponent(encodedSearchField1);
    }
    if (encodedSearchField2) {
      encodedSearchField2 = encodedSearchField2.trim();
      encodedSearchField2 = encodeURIComponent(encodedSearchField2);
    }

    switch (this.searchType) {
      case SiteCatalogSearchType.NDC:
        if (this.siteCatalogSearchForm.status === valid) {
          this.abiToSiteRecordLinkManagerService.getByNdc(encodedSearchField1).subscribe(response => {
              this.siteCatalogData = response;
              this.siteCatalogDataWrapper.populateDataList(this.siteCatalogData);
              this.onDataReceived();
              this.showLoadingIcon = false;
            },
            () => this.showLoadingIcon = false
          );
        } else {
          this.requiredFieldNotifications(`${SiteCatalogSearchTypeLabel.NDC} is a required field`);
        }

        break;
      case SiteCatalogSearchType.MANUFACTURER_NAME_AND_CATALOG_NUMBER:
        if (this.siteCatalogSearchForm.status === valid) {
          this.abiToSiteRecordLinkManagerService.getByManufacturerNameAndCatalogNumber(encodedSearchField1, encodedSearchField2).subscribe(response => {
              this.siteCatalogData = response;
              this.siteCatalogDataWrapper.populateDataList(this.siteCatalogData);
              this.onDataReceived();
              this.showLoadingIcon = false;
            },
            () => this.showLoadingIcon = false
          );
        } else {
          this.requiredFieldNotifications(`${SiteCatalogSearchTypeLabel.MANUFACTURER_NAME} and ${SiteCatalogSearchTypeLabel.MANUFACTURER_CATALOG_NUMBER} are required fields`);
        }
        break;
      case SiteCatalogSearchType.MANUFACTURER_CATALOG_NUMBER:
        if (this.siteCatalogSearchForm.status === valid) {
          this.abiToSiteRecordLinkManagerService.getByManufacturerCatalogNumber(encodedSearchField1).subscribe(response => {
              this.siteCatalogData = response;
              this.siteCatalogDataWrapper.populateDataList(this.siteCatalogData);
              this.onDataReceived();
              this.showLoadingIcon = false;
            },
            () => this.showLoadingIcon = false
          );
        } else {
          this.requiredFieldNotifications(`${SiteCatalogSearchTypeLabel.MANUFACTURER_CATALOG_NUMBER} is a required field`);
        }
        break;
      case SiteCatalogSearchType.ENTERPRISE_PRODUCT_IDENTIFIER:
        if (this.siteCatalogSearchForm.status === valid) {
          this.abiToSiteRecordLinkManagerService.getByEnterpriseProductIdentifier(encodedSearchField1).subscribe(response => {
              this.siteCatalogData = response;
              this.siteCatalogDataWrapper.populateDataList(this.siteCatalogData);
              this.onDataReceived();
              this.showLoadingIcon = false;
            },
            () => this.showLoadingIcon = false
          );
        } else {
          this.requiredFieldNotifications(`${SiteCatalogSearchTypeLabel.ENTERPRISE_PRODUCT_IDENTIFIER} is a required field`);
        }
        break;
      case SiteCatalogSearchType.MMC_PRODUCT_IDENTIFIER:
        if (this.siteCatalogSearchForm.status === valid) {
          if (this.searchField1 === null || this.searchField1.length === 0 || isNaN(Number(this.searchField1))) {
            this.notificationService.warningMsg('MMC Product Identifier must be numeric');
            break;
          } else if (Number(this.searchField1) < 0 || Number(this.searchField1)  > 2147483647){
            this.utilService.getFormValidationError(this.siteCatalogSearchForm);
            this.notificationService.warningMsg('MMC Product Identifier search value is Invalid (Valid Range: 0 - 2147483647)');
            break;
          }
          this.abiToSiteRecordLinkManagerService.getByMmcProductIdentifier(encodedSearchField1).subscribe(response => {
              this.siteCatalogData = response;
              this.siteCatalogDataWrapper.populateDataList(this.siteCatalogData);
              this.onDataReceived();
              this.showLoadingIcon = false;
            },
            () => this.showLoadingIcon = false
          );
        } else {
          this.requiredFieldNotifications(`${SiteCatalogSearchTypeLabel.MMC_PRODUCT_IDENTIFIER} is a required field`);
        }
        break;
      case SiteCatalogSearchType.ENTERPRISE_ITEM_IDENTIFIER:
        if (this.siteCatalogSearchForm.status === valid) {
          this.abiToSiteRecordLinkManagerService.getByEnterpriseItemIdentifier(encodedSearchField1).subscribe(response => {
              this.siteCatalogData = response;
              this.siteCatalogDataWrapper.populateDataList(this.siteCatalogData);
              this.onDataReceived();
              this.showLoadingIcon = false;
            },
            () => this.showLoadingIcon = false
          );
        } else {
          this.requiredFieldNotifications(`${SiteCatalogSearchTypeLabel.ENTERPRISE_ITEM_IDENTIFIER} is a required field`);
        }
        break;
      default:
        break;
    }
  }

  private requiredFieldNotifications(message): void {
    this.showLoadingIcon = false;
    this.utilService.getFormValidationError(this.siteCatalogSearchForm);
    this.notificationService.errorMsg(message);
  }

  private onDataReceived(): void {
    const numRowsReturned: number = this.siteCatalogData.length;
    const message: string = 'Search returned ' + numRowsReturned + ' records.';
    this.notificationService.infoMsg(message, null);
  }

  public showEditPanel(): boolean {
    return this.selectedRows !== null && this.selectedRows.length > 0;
  }

  public getEditPanelHeading(): string {
    let heading: string = 'Add, Update, or Remove Enterprise Product Identifier';
    if (this.selectedRows !== null) {
      if (this.selectedRows.length > 1) {
        heading += 's';
      }
    }
    return heading;
  }

  public onUpdateEnterpriseProductIdentifierClicked(): void {
    const entProdId: string = this.updatedEnterpriseProductIdentifier;
    const idList: Array<string> = this.getSelectedIdList();
    this.abiToSiteRecordLinkManagerService.updateEnterpriseProductIdentifiersByIds(entProdId, idList).subscribe(response => {
      if (response.updateWasSuccessful) {
        this.notificationService.successMsg('Site Catalog Link Operation was successful.');
      } else {
        this.notificationService.errorMsg('Site Catalog Link Operation was not completed.');
      }
      this.linkOperationResult = response;
      this.runSearch();
    });
  }

  public onUpdatedEnterpriseProductIdentifierChanged(): void {
    const entProdId: string = this.updatedEnterpriseProductIdentifier;
    if (!this.utilService.isNullOrEmpty(entProdId)) {
      this.abiToSiteRecordLinkManagerService.doesEnterpriseProductIdentifierExist(entProdId).subscribe(response => {
        this.updatedEnterpriseProductIdentifierExists = response;
      });
    } else {
      this.updatedEnterpriseProductIdentifierExists = true;
    }
  }

  public onRemoveEnterpriseProductIdentifierClicked(): void {
    const idList: Array<string> = this.getSelectedIdList();
    this.abiToSiteRecordLinkManagerService.removeEnterpriseProductIdentifiersByIds(idList).subscribe(response => {
      if (response.updateWasSuccessful) {
        this.notificationService.successMsg('Site Catalog Link Operation was successful.');
      } else {
        this.notificationService.errorMsg('Site Catalog Link Operation was not completed.');
      }
      this.linkOperationResult = response;
      this.runSearch();
    });
  }

  private getSelectedIdList(): Array<string> {
    const list: Array<string> = [];
    this.selectedRows.forEach(row => {
      const id: string = row.id;
      if (!this.utilService.isNullOrEmpty(id)) {
        list.push(id);
      }
    });
    return list;
  }

  public dataUpdated(data: any[]): void {
    this.siteCatalogData = data || [];
  }

  public clickRow(row: HTMLTableRowElement, record: any): void {
    const classList = row.classList;
    if (classList.contains(this.SELECTED_ROW_CLASS)) {
      classList.remove(this.SELECTED_ROW_CLASS);
      const index = this.selectedRows.indexOf(record);
      this.selectedRows.splice(index, 1);
    } else {
      classList.add(this.SELECTED_ROW_CLASS);
      this.selectedRows.push(record);
    }
  }

  public headerButtonClicked(actionId: string): void {
    if (actionId === 'selectAll') {
      this.selectAllRecords();
    } else if (actionId === 'clearAll') {
      this.clearSelections();
    }
  }

  private selectAllRecords(): void {
    this.selectedRows = [];
    this.siteCatalogData.forEach(stagingRecord => {
      this.selectedRows.push(stagingRecord);
    });
    const rowCollection = this.siteRecordTable.nativeElement.rows;
    for (let i = 1, collectionLength = rowCollection.length; i < collectionLength; i++) {
      const row = rowCollection.item(i);
      const classList = row.classList;
      if (!classList.contains(this.SELECTED_ROW_CLASS)) {
        classList.add(this.SELECTED_ROW_CLASS);
      }
    }
  }

  private clearSelections(): void {
    this.selectedRows = [];
    const rowCollection = this.siteRecordTable.nativeElement.rows;
    for (let i = 1, collectionLength = rowCollection.length; i < collectionLength; i++) {
      const row = rowCollection.item(i);
      const classList = row.classList;
      if (classList.contains(this.SELECTED_ROW_CLASS)) {
        classList.remove(this.SELECTED_ROW_CLASS);
      }
    }
  }

  public getPackageInfo(sourceModels: Source[]) {
    const LOG: string = 'LOG';
    try {
      for (const sourceRecord of sourceModels) {
        if (sourceRecord.sosTypeCd === LOG) {
          for (const packageRecord of sourceRecord.packaging) {
            if (sourceRecord.ipPackSerial === packageRecord.ipPackSerial) {
              return packageRecord.ipPackCd + '/' + packageRecord.ipPackQty;
            }
          }
        }
      }
    } catch (error) {
      return '';
    }
    return '';
  }

  public getLinkResultTextColor(): string {
    let textColor: string = 'text-danger';
    if (this.linkOperationResult !== null) {
      textColor = (this.linkOperationResult.updateWasSuccessful ? 'text-success' : 'text-danger');
    }
    return textColor;
  }

  public showLinkResultsPanel(): boolean {
    return (this.linkOperationResult !== null);
  }

  public getLinkResultStatusMessage(): string {
    let statusMessage: string = '';
    if (this.linkOperationResult !== null) {
      statusMessage = (this.linkOperationResult.updateWasSuccessful ? 'Site Catalog Link Operation was successful.' :
        'Site Catalog Link Operation was not completed.');
    }
    return statusMessage;
  }

  public onCloseResultsButtonClicked(): void {
    this.linkOperationResult = null;
  }

}
