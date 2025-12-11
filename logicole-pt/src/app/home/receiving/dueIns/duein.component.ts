import {AfterViewInit, ChangeDetectorRef, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Receipt} from '../models/receipt.model';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {DueInService} from './services/duein.service';
import {DueIn} from '../models/duein.model';
import {BuyerService} from '../../organization/organization-role-services-management/buyer/services/buyer.service';
import {CartService} from '../../order/cart/services/cart.service';
import {ContentConstants, RouteConstants} from '@lc-constants/*';
import {ManifestDetail} from '../models/manifest-detail.model';
import {LoginService, NotificationService} from '@lc-services/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent} from '@lc-common-components';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';
import {SidePanelService} from '../../../services/side-panel.service';
import {FacetConfigurationAndOptions} from '../../../models/facet-configuration-and-options.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchFilter} from '../../../models/search-filter.model';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../services/util.service';
import {Buyer} from '@lc-buyer-models';
import {ViewOrdersService} from '../../order/view-orders/services/vieworders.service';
import {Transition} from '@uirouter/core';
import {FacetOption} from '@lc-app-models';
import {WindowService} from '../../../services/window.service';
import {LcSearchInputComponent} from '../../../common-components/lc-search-input/lc-search-input.component';
import {OrderInformationRef} from '../../order/view-orders/models/order-information-ref.model';
import {EDueInProcessStatus} from '../models/e-duein-process-status';
import {OrderItem} from '../../order/view-orders/models/order-item.model';
import {ReceiptDetailService} from '../receipts/services/receipt-detail-service';
import {ReceiptDetailTabNames} from '../enums/receipt-detail-tab-names.enum';

// temporary until catalog team has restrictions implemented
export interface dummyHazard {
  id: number
  name: string;
  description: string;
}

@Component({
  selector: 'app-duein',
  templateUrl: 'duein.component.html',

})
export class DueInComponent implements OnInit, OnDestroy, AfterViewInit {
  public onChange: any = () => {};

  // temporary until catalog team has restrictions implemented
  public hazards: dummyHazard[] = [];

  public dueIns: DueIn[] = [];
  public searchText: string;
  public searchingForBuyers: boolean = false;
  public scannerMode: boolean = false;
  public receipts: Array<Receipt>;
  public loadingItems: boolean = false;
  public isPriceValid: boolean = true;
  public itemIndexForAlert: number;
  public stratificationState: string = 'Operating Serviceable';
  public minExpirationDate: Date = new Date();
  public maxDate: Date = new Date();
  public minManufacturerDate: Date = new Date();
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public dateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;
  public searchButtonClicked: boolean = false;
  public quantityError: boolean = false;
  public orderItem: OrderItem = new OrderItem();
  public inputPlaceHolderText: string = '';
  public isAllSelected: boolean = false;
  public MAX_NUMBER_RECEIVING_RECEIPTS: number = 100;
  public activeElementOldValue: any = '';
  private readonly OPERATING_SERVICEABLE: string = 'Operating Serviceable';
  private scannerPlaceHolder: string = 'Scanner Input';
  private standardPlaceHolder: string = 'Enter search text for Document Number, Supplier Name, Order Number, Customer Item Number, Description, Call Number, etc.';

  @ViewChild(LcSearchFiltersComponent)
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild(LcSearchInputComponent)
  public searchInputComponent: LcSearchInputComponent;

  // temporary until catalog team has restrictions implemented
  private gimmeDummyItemRestrictions(): void {
    const entries = [1,2,3,4,5,6];
    const description = 'bad stuff - ';
    const restrictTypes = ['Registered controlled items', 'Refrigerated', 'Corrosive item', 'Hazardous', 'Freezer item', 'Flammable'];

    entries.forEach(idx => {
      const newHaz: dummyHazard = new class implements dummyHazard {
        description: string;
        id: number;
        name: string;
      };
      newHaz.id = idx;
      newHaz.name = restrictTypes[idx];
      newHaz.description = description + idx;
      this.hazards.push(newHaz);
    });
  }

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Document Number',
        aggregationIdentifier: 'documentNumber',
        elasticSearchFieldName: 'documentNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Supplier Name',
        aggregationIdentifier: 'sellerName',
        elasticSearchFieldName: 'sellerName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Order Number',
        aggregationIdentifier: 'orderNumber',
        elasticSearchFieldName: 'orderNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Customer Item Number',
        aggregationIdentifier: 'enterpriseProductId',
        elasticSearchFieldName: 'enterpriseProductId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Description',
        aggregationIdentifier: 'longItemDescription',
        elasticSearchFieldName: 'longItemDescription',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Call Number',
        aggregationIdentifier: 'callNumber',
        elasticSearchFieldName: 'callNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Catalog Number',
        aggregationIdentifier: 'catalogNumber',
        elasticSearchFieldName: 'catalogNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];


  @ViewChild('receiptsListComponentWrapper')
  public receiptsListComponentWrapper: LcDataWrapperComponent;
  public receiptsListWrapperSettings: LcDataWrapperSettings = {
    id: 'receiptsListComponentWrapper',
    title: 'Inbound Items',
    titleIcon: 'fas fa-parachute-box',
    dataFields: [
      {name: 'dueIn.documentNumber', label: 'Document Number', filterable: true, sortable: true},
      {name: 'dueIn.catalog.itemRef.longItemDescription', label: 'Description', filterable: true, sortable: true},
      {name: 'dueIn.sellerRef.sellerName', label: 'Seller Name', filterable: true, sortable: true},
      {name: 'dueIn.catalog.catalogItemIdentifier', label: 'Customer Item Number', filterable: true, sortable: true},
      {name: 'dueIn.orderInformationRef.orderIdentifier', label: 'Order Number', filterable: true, sortable: true},
      {name: 'dueIn.quantity', label: 'Quantity', filterable: true, sortable: true},
      {name: 'dueIn.catalog.itemPackaging.packageUnitDescription', label: 'Packaging', filterable: true, sortable: true},
      {name: 'price', label: 'Price', filterable: true, sortable: true},
      {name: 'dueIn.orderInformationRef.callNumber', label: 'Call Number', filterable: true, sortable: true},
      {name: 'dueIn.createdDateFormatted', label: 'Created Date', filterable: true, sortable: true, dataType: 'date'},
    ],
    headerButtons: [],
    sortSettings: {
      sortFields: [
        {name: 'dueIn.documentNumber', label: 'Document Number'},
        {name: 'dueIn.catalog.itemRef.longItemDescription', label: 'Description'},
        {name: 'dueIn.sellerRef.sellerName', label: 'Seller Name'},
        {name: 'dueIn.catalog.catalogItemIdentifier', label: 'Customer Item Number'},
        {name: 'dueIn.orderInformationRef.orderIdentifier', label: 'Order Number'},
        {name: 'dueIn.quantity', label: 'Quantity'},
        {name: 'dueIn.catalog.itemPackaging.packageUnitDescription', label: 'Packaging'},
        {name: 'price', label: 'Price'},
        {name: 'dueIn.orderInformationRef.callNumber', label: 'Call Number'},
        {name: 'dueIn.createdDateFormatted', label: 'Created Date'},
      ],
      sortDirection: '-',
      defaultSortField: 'dueIn.createdDateFormatted'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: false
  };

  private processReceiptsHeaderButton: LcHeaderButton = {
    text: 'Process Receipts',
    actionId: 'processReceipts',
    icon: 'fa-check',
    tooltipSettings: {
      text: 'Process Selected Receipts',
      placement: 'right',
      ariaLabel: 'Process Selected Receipts'
    }
  };

  @ViewChild('inboundItemsProcessingForm') public inboundItemsProcessingForm: NgForm;

  public receiptsListPagingSelections: Array<number> = [5, 10, 25, 50];

  constructor(private cdr: ChangeDetectorRef,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              public dueInService: DueInService,
              private notificationService: NotificationService,
              public cartService: CartService,
              public buyerService: BuyerService,
              public sidePanelService: SidePanelService,
              private datePipe: DmlesDatePipe,
              private utilService: UtilService,
              private loginService: LoginService,
              public viewOrderService: ViewOrdersService,
              private transition: Transition,
              public windowService: WindowService,
              public searchUtilityService: SearchUtilityService,
              public receiptDetailService: ReceiptDetailService) { }

  public ngOnInit() {
    const year = this.minExpirationDate.getFullYear();
    this.maxDate.setFullYear(year + 10);
    this.minManufacturerDate.setFullYear(year - 10);
    this.loadBuyerForCurrentOrganization();
    this.scannerMode = this.windowService.isTouchScreenDevice();
    this.dueInService.scannerInput = this.scannerMode;
    this.inputPlaceHolderText = this.scannerMode ? this.scannerPlaceHolder : this.standardPlaceHolder;
    this.resetSearchFilters();

    this.receiptsListWrapperSettings.headerButtons.push(this.processReceiptsHeaderButton);
    this.gimmeDummyItemRestrictions();

  }

  public ngAfterViewInit() {
    // If we want to reload the same searchResults
    // This populates all the aggregations if you're returning to search from order details. It won't any other time ( this can be removed if we want)
    if (this.navigationService.isPreviousState(RouteConstants.ORDER_VIEW_DETAIL.name)) {
      if (!this.utilService.isNullOrEmpty(this.dueInService.searchInput)) {
        this.searchButtonClicked = true;
      }
      this.processSearchResponse();
    }
    this.cdr.detectChanges();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public processAllReceipts() {
    // TODO I think we only want to process the ones that are displayed on the screen at the time the user hits the button.
    // So we need to pass in the list
  }

  public acknowledgeHARWasRead() {
    this.receipts[this.itemIndexForAlert].dueIn.alertForHARAcknowledged = true;
    this.receipts[this.itemIndexForAlert].dueIn.hasHARAlerts = false;
    if (this.receipts[this.itemIndexForAlert].dueIn.isRestricted) {
      this.receipts[this.itemIndexForAlert].dueIn.hasRestrictionAlert = true;
    }
  }

  public onSearch() {
    this.loadData();
  }

  public executeSearch(search?: string): void {
    if (search) {
      this.dueInService.searchInput = search;
    } else {
      this.dueInService.searchInput = '';
    }
    this.searchButtonClicked = true;
    this.resetSearchFilters();
    this.loadData();
  }

  public removeManifestItem(receiptItem: Receipt, index: number) {
    if (receiptItem.manifestItems[index]) {
       const sum: number = receiptItem.manifestItems[0].quantity + receiptItem.manifestItems[index].quantity;
       if (sum <= receiptItem.dueIn.quantity) {
         receiptItem.manifestItems[0].quantity = sum;
       }
      receiptItem.manifestItems.splice(index, 1);
    }
  }

  public addManifestItem(receiptItem: Receipt) {
    const manifest = new ManifestDetail();
    // set the manifest details default values
    if (receiptItem.manifestItems.length === 0) {
      manifest.quantity = receiptItem.dueIn.quantity;
    }
    manifest.inventoryLocationRef = receiptItem.dueIn.inventoryLocationRefList.find(location => location.isPrimaryLocation === true);
    if (this.utilService.isNullOrEmpty(manifest.inventoryLocationRef) && receiptItem.dueIn.inventoryLocationRefList.length > 0) {
      manifest.inventoryLocationRef = receiptItem.dueIn.inventoryLocationRefList[0];
    }
    manifest.stratification = receiptItem.dueIn.stratificationList.find(strat => strat.name === this.OPERATING_SERVICEABLE);
    // TODO: why are we hard coding '5b4375fddebc88fe080ac6ba'?
    // manifest.stratification = receiptItem.dueIn.stratificationList.find(strat => strat.id === '5b4375fddebc88fe080ac6ba');
    receiptItem.manifestItems.push(manifest);
  }

  private loadBuyerForCurrentOrganization() {
    this.searchingForBuyers = true;
    this.buyerService.getBuyerForOrganization(
      this.loginService.getCurrentUser().profile.currentNodeRef.id)
      .pipe(
        finalize(() => {
          this.searchingForBuyers = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          const buyer: Buyer = response;
          this.buyerService.selectedBuyerId = null;
          this.dueInService.autoReceiptsOff = false;
          if (buyer) {
            this.dueInService.autoReceiptsOff = buyer.isAutoReceipts;
            this.buyerService.selectedBuyerId = buyer.id;
            if (this.transition.params()) {
              const rerunSearch: string = this.transition.params().rerunSearch;
              if (rerunSearch === 'true') {
                this.executeSearch(this.dueInService.searchInput);
              } else {
                this.clearSearchInput();
              }
            }
          }
        }
      );
  }

  public loadData() {
    this.loadingItems = true;
    this.dueIns = [];
    this.dueInService.getDueInSearchResults(
      this.dueInService.searchInput,
      this.buyerService.selectedBuyerId,
      this.buildSearchCriteria())
      .pipe(
        finalize(() => {
          this.loadingItems = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
        this.dueInService.rawDueIns = response.results;
        if (response.aggregations) {
          this.dueInService.aggregations = response.aggregations;
        }
        this.processSearchResponse();
        }
      );
  }

  private processSearchResponse() {
    const dueIns = this.dueInService.rawDueIns;
    if (!this.utilService.isNullOrUndefined(dueIns)) {
      for (let i = 0; i < dueIns.length; i++) {
        this.dueIns[i] = new DueIn(dueIns[i]);
        this.dueIns[i].processStatusList = this.getStringValFromEnum(this.dueIns[i].processStatusList);
        this.dueIns[i].createdDateFormatted = this.datePipe.transform(this.dueIns[i].createdDate);
      }
    }
    if (this.dueInService.aggregations) {
      this.updateSearchFilters(this.dueInService.aggregations);
    }

    // This selects any facets that were selected
    if (this.dueInService.facets) {
      this.dueInService.facets.forEach(facet => {
        // This adds the breadcrumb
        this.searchFiltersComponent.processFacetOption(facet);
        // This checks the checkbox
        this.searchFiltersComponent.setFacetOptionSelected(facet);
      });
    }
    this.createReceipts();
    this.resetScannerInput();

  }

  private createReceipts() {
      this.receipts = [];
      for (let i = 0; i < this.dueIns.length; i++) {
        const receipt: Receipt = new Receipt();
        receipt.price = this.dueIns[i].price;
        receipt.dueIn = this.dueIns[i];
        receipt.dueOutQuantity = this.dueIns[i].dueoutQuantity; // Note: BT non-camelcase on 'dueout'
        receipt.dueIn.hasHARAlerts = this.dueIns[i].catalog.itemRef.isHazardous;
        if (!this.dueIns[i].catalog.itemRef.isHazardous) {
          receipt.dueIn.hasRestrictionAlert = this.dueIns[i].isRestricted;
        }


        receipt.dueIn.selected = this.canSelectDueInForProcessing(receipt);
        this.addManifestItem(receipt);
        this.receipts.push(receipt);
      }
      this.setAllReceiptsQuantities(this.receipts);
      this.checkIfAllSelected();
      if (!this.utilService.isNullOrUndefined(this.receiptsListComponentWrapper)) {
        this.receiptsListComponentWrapper.populateDataList(this.receipts);
      }
      this.loadingItems = false;
  }

  private setAllReceiptsQuantities(receipts: Receipt[]) {
    receipts.forEach(x => this.setReceiptQuantity(x));
  }

  private resetScannerInput() {
    if (this.scannerMode && this.receipts !== null && this.receipts.length < 1) {
       this.searchInputComponent.onClearAndSetFocus();
    }
  }

  public setReceiptQuantity(receipt: Receipt) {
    receipt.receiptQty = this.sumReceiptManifestQuantities(receipt);
  }

  private validateManifestQuantities(receiptItem: Receipt): boolean {
    const sumManifestQuantity = this.sumReceiptManifestQuantities(receiptItem);
    const receivedQuantity = (receiptItem.dueIn.quantity - receiptItem.cancelledQuantity);

    let atLeastOneQuantityIsZero = false;
    if (receiptItem.manifestItems?.length) {
      atLeastOneQuantityIsZero = receiptItem.manifestItems?.map(mItm => mItm.quantity).some(x => x===0);
    }

    let okToProcess: boolean = false;
    if (sumManifestQuantity > receivedQuantity) {
      this.quantityError = true;
      this.notificationService.errorMsg('The quantity received cannot exceed the Due In quantity.');
    } else if (receiptItem.cancelledQuantity === 0 && atLeastOneQuantityIsZero) {
      this.quantityError = true;
      this.notificationService.errorMsg('The quantity received cannot be zero without a cancel quantity.');
    } else if ((sumManifestQuantity + receiptItem.cancelledQuantity) > receiptItem.dueIn.quantity) {
      this.quantityError = true;
      this.notificationService.errorMsg('The quantity received cannot exceed the Due In quantity');
    } else {
      okToProcess = true;
    }
    return okToProcess;
  }

  public onFocusSetOriginalValue(origValue: number) {
    this.activeElementOldValue = origValue;
  }

  public uiManifestQuantityChange(receiptIdx: number, manifestIdx: number, uiValueEntered: number) {
    const dueInQuant = this.getDueInQuantityOfReceiptByListIndex(receiptIdx);
    const cancelQuant = this.getCancelQuantityOfReceiptByListIndex(receiptIdx);
    const manifestQuantitiesExceptUiSelection = this.sumReceiptManifestQuantitiesExceptForUiEntryChangeVal(this.receipts[receiptIdx], manifestIdx);
    const combinedCancelAndNonUiSelectionQuantities = cancelQuant + manifestQuantitiesExceptUiSelection;
    if ((uiValueEntered + combinedCancelAndNonUiSelectionQuantities) > dueInQuant ) {
      this.receipts[receiptIdx].manifestItems[manifestIdx].quantity = this.activeElementOldValue;
      this.notificationService.errorMsg('Your location quantity entry caused the sum of the receipt total and cancel quantity to exceed that which is due in.  The location quantity has been reset to its prior value.');
    } else {
      // things are ok, so set the 'original value' to the new value
      this.activeElementOldValue = uiValueEntered;
      this.setReceiptQuantity(this.receipts[receiptIdx]);
    }
  }

  public uiCancelQuantityChange(receiptIdx, uiValueEntered: number) {
    const dueInQuant = this.getDueInQuantityOfReceiptByListIndex(receiptIdx);
    const manifestQuantities: number = this.sumReceiptManifestQuantities(this.receipts[receiptIdx]);
    if ((uiValueEntered + manifestQuantities) > dueInQuant ) {
      this.receipts[receiptIdx].cancelledQuantity = this.activeElementOldValue;
      this.notificationService.errorMsg('The value entered for cancel quantity has caused the sum of the receipt total and cancel quantity to exceed that which is due in.  The cancel quantity has been reset to its prior value.');
    } else {// things are ok, so set the 'original value' to the new value
      this.activeElementOldValue = uiValueEntered;
    }
  }

  private getDueInQuantityOfReceiptByListIndex(receiptIndex: number) {
    return this.receipts[receiptIndex]?.dueIn.quantity;
  }

  private getCancelQuantityOfReceiptByListIndex(receiptIndex: number) {
    return this.receipts[receiptIndex]?.cancelledQuantity;
  }

  private sumReceiptManifestQuantitiesExceptForUiEntryChangeVal(receipt: Receipt, uiSelectionIndex: number): number {
    const manQuantitiesMinusSelected =  receipt.manifestItems
      .filter( (x, idx) => idx !== uiSelectionIndex)
      .map(item => item.quantity)
      .reduce((a,b) => a + b, 0);
    return manQuantitiesMinusSelected;
  }

  private sumReceiptManifestQuantities(receipt: Receipt) : number {
    return receipt.manifestItems.map(item => item.quantity).reduce((a,b) => a + b, 0);
  }

  public receiptsListDataDisplayUpdated(data: any): void {
    this.receipts = data.length ? data : [];
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.dueInService.searchInput = '';
    // this.sectionsWrapperComponent.populateDataList([]);
    this.resetSearchFilters();
  }

  public resetSearchFilters(): void {
    if (this.searchFiltersComponent) {
      this.searchFiltersComponent.reset();
    }
    this.dueInService.aggregations = null;
  }

  public searchFacetsUpdated(): void {
    this.loadData();
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    // get the array of search filters that is output from lc-search-filters common component
    const lcSearchFilters = this.getLcSearchFilters();
    // convert the filters from lc-search-filters format to the new PT/BT request API format
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    // this.logger.debug(`buildSearchCriteria() returned searchCriteria: ${JSON.stringify(searchCriteria)}`);
    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];

    // retrieve the category and facet filters from the lc-search-filters common component
    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, this.dueInService.rawDueIns.length);
  }

  private isFormValid(form: NgForm, item: Receipt): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    } else {
      for (let i = 0; i < item.manifestItems.length; i++) {
        if (!item.manifestItems[i].inventoryLocationRef && item.dueIn.catalog.itemRef.enterpriseProductIdentifier) {
          this.notificationService.errorMsg('Location is not valid. Please select a Location');
          return false;
        } else if (!item.manifestItems[i].stratification) {
          this.notificationService.errorMsg('Condition is not valid. Please select a Condition');
          return false;
        }
      }
    }
    return true;
  }
  public setManufacturerDate(manifestDetail: ManifestDetail, newValue?): void {
    if (this.isDateValid(newValue)) {
      manifestDetail.manufacturerDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      manifestDetail.manufacturerDate = null;
    }
  }
  public setExpirationDate(manifestDetail: ManifestDetail, newValue?): void {
    if (this.isDateValid(newValue)) {
      manifestDetail.expirationDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      manifestDetail.expirationDate = null;
    }
  }
  public isDateValid(dateValue?: Date): boolean {
    let isValidDate: boolean = false;
    const date = dateValue;
    if (date && date.toString() !== 'Invalid Date' && date <= this.maxDate) {
      isValidDate = true;
    }
    return isValidDate;
  }
  public goToOrderDetails(orderInformationRef: OrderInformationRef): void {
   // this.viewOrderService.getOrderDetailsFromOrderRef(orderRef)
   //   .pipe(takeUntil(this.destroy$))
   //   .subscribe(result => {
        this.notificationService.infoMsg('Under Construction');
       // this.navigationService.navigateToStateWithDataParameters(RouteConstants.ORDER_VIEW_DETAIL, {backToPage: 'inboundItems'});
   //   });
  }

  public setScanMode(scannerSwitch: boolean) {
    if (scannerSwitch !== this.scannerMode) {
      this.scannerMode = !this.scannerMode;
      this.dueInService.scannerInput = !this.dueInService.scannerInput;
      this.inputPlaceHolderText = this.scannerMode ? this.scannerPlaceHolder : this.standardPlaceHolder;
    }
  }

  public goToViewSelectedReceipts() {
    this.dueInService.selectedReceiptsForReceiving = [];
    for (let i: number = 0; i < this.receipts.length; i++) {
      const receipt: Receipt = this.receipts[i];
      if (receipt.dueIn.selected) {
        if ((receipt.dueIn.hasHARAlerts && !receipt.dueIn.alertForRestrictionAcknowledged) ||
          (receipt.dueIn.hasRestrictionAlert && !receipt.dueIn.alertForRestrictionAcknowledged)) {
          this.notificationService.warningMsg('There is an item that cannot be received until you acknowledge that you have read alert notification.',
            'Notification has not been read',
            {positionClass: 'toast-top-center'});
        } else {
          if (this.isFormValid(this.inboundItemsProcessingForm, receipt) && this.validateManifestQuantities(receipt) &&
              this.contractNumberCheckAtProcessing(receipt)) {
              this.dueInService.selectedReceiptsForReceiving.push(receipt);
          }
        }
      }
    }
    if (this.dueInService.selectedReceiptsForReceiving.length === 0) {
      if (this.quantityError === false) {
        this.notificationService.errorMsg('At least one receipt must be selected for receiving.');
        return;
      }
    } else if (this.dueInService.selectedReceiptsForReceiving.length > this.MAX_NUMBER_RECEIVING_RECEIPTS) {
      this.notificationService.errorMsg('Only ' + this.MAX_NUMBER_RECEIVING_RECEIPTS + ' receipts can be received at one time.');
      return;
    } else {
      this.processReceipts(this.dueInService.selectedReceiptsForReceiving);
      this.dueInService.selectedReceiptsForReceiving = [];
    }
  }

  public headerButtonClicked(actionId: string): void {
    if (actionId === 'processReceipts') {
      this.goToViewSelectedReceipts();
    } else {
      this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(event) {
    for (let i = 0; i < this.receipts.length; i++) {
      this.validateDeliveryListProcessed(this.receipts[i]);
      this.validateLocalContractNumber(this.receipts[i]);
      if (event.target.checked) {
        this.receipts[i].dueIn.selected =
          (this.checkIfGoodToSelect(this.receipts[i].dueIn.processStatusList));
      } else {
        this.receipts[i].dueIn.selected = false;
      }
    }
    this.receiptsListComponentWrapper.populateDataList(this.receipts);
  }

  public checkIfGoodToSelect(processStatusList: string[]): boolean {
    let isGoodToSelect = true;
    for (const processItem of processStatusList) {
      if (processItem !== EDueInProcessStatus.GOOD_FOR_PROCESSING) {
        isGoodToSelect = false;
        break;
      }
    }
    return isGoodToSelect;
  }

  public processReceipts(item: Receipt[]) {
    this.dueInService.processSelectedReceipts(item)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.notificationService.successMsg('Items have been received');
          this.loadData();
        } else {
          this.notificationService.errorMsg('The items could not be received');
        }
    });
  }

  public checkIfAllSelected() {
    let allIsSelected = true;
    for (let i: number = 0; i < this.receipts.length; i++) {
      if (!this.receipts[i].dueIn.selected) {
        allIsSelected = false;
        break;
      }
    }
    this.isAllSelected = allIsSelected;
  }

  public canSelectDueInForProcessing(receipt: Receipt): boolean {
    let isGoodForProcessing = true;
    this.validateDeliveryListProcessed(receipt);
    this.validateLocalContractNumber(receipt);
    for (let j: number = 0; j < receipt.dueIn.processStatusList.length; j++) {
      if (receipt.dueIn.processStatusList[j] !== EDueInProcessStatus.GOOD_FOR_PROCESSING
          || receipt.dueIn.hasRestrictionAlert || receipt.dueIn.hasHARAlerts) {
           isGoodForProcessing = false;
           break;
      }
    }
      return isGoodForProcessing;
  }

  private validateDeliveryListProcessed(receipt: Receipt) {
    if (this.dueInService.autoReceiptsOff && (receipt.dueIn.isDeliveryListProcessed !== null && !receipt.dueIn.isDeliveryListProcessed)) {
      if (!this.isStatusAlreadyThere(receipt.dueIn.processStatusList, EDueInProcessStatus.DELIVERY_LIST_NOT_PROCESSED_ERROR_STATUS)) {
        const index = receipt.dueIn.processStatusList.indexOf(EDueInProcessStatus.GOOD_FOR_PROCESSING, 0);
        if (index > -1) {
          receipt.dueIn.processStatusList.splice(index, 1);
        }
        receipt.dueIn.processStatusList.push(EDueInProcessStatus.DELIVERY_LIST_NOT_PROCESSED_ERROR_STATUS);
      }
    }
  }
  public validateLocalContractNumber(receipt: Receipt) {
    if ((receipt.dueIn.sellerRef.sellerType === 'ECA' || receipt.dueIn.sellerRef.sellerType === 'CON')
      && this.utilService.isNullOrEmpty(receipt.contractNumber)) {
      if (!this.isStatusAlreadyThere(receipt.dueIn.processStatusList, EDueInProcessStatus.LOCAL_CONTRACT_NUMBER_ERROR_STATUS)) {
        receipt.dueIn.processStatusList.push(EDueInProcessStatus.LOCAL_CONTRACT_NUMBER_ERROR_STATUS);
      }
    } else if ((receipt.dueIn.sellerRef.sellerType === 'ECA' || receipt.dueIn.sellerRef.sellerType === 'CON')
      && !this.utilService.isNullOrEmpty(receipt.contractNumber)) {
       const index = receipt.dueIn.processStatusList.indexOf(EDueInProcessStatus.LOCAL_CONTRACT_NUMBER_ERROR_STATUS, 0);
       if (index > -1) {
         receipt.dueIn.processStatusList.splice(index, 1);
       }
    }
  }

  public loadReceiptDetail(receipt: Receipt): void {
    this.receiptDetailService.selectedReceipt = receipt;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.RECEIVE_RECEIPT_DETAILS, {backToPage: 'inboundItems'});
  }

  public loadReceiptDetailDueOuts(receipt: Receipt): void {
    this.receiptDetailService.selectedReceipt = receipt;
    this.receiptDetailService.receiptDetailActiveTab = ReceiptDetailTabNames.DUEOUTS;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.RECEIVE_RECEIPT_DETAILS, {backToPage: 'inboundItems'});
  }

  public onCheckboxChangeForSelected(index, receipt: Receipt, event) {
    if (event.target.checked) {
      let isGoodForProcessing = true;
      this.validateDeliveryListProcessed(receipt);
      this.validateLocalContractNumber(receipt);
      for (const processStatus of receipt.dueIn.processStatusList) {
         if (processStatus !== EDueInProcessStatus.GOOD_FOR_PROCESSING) {
          isGoodForProcessing = false;
        }
      }

      if (!isGoodForProcessing) {
        receipt.dueIn.selected = false;
        const errorMsgStr = this.printErrorMsg(receipt.dueIn);
        this.notificationService.errorMsg(`${errorMsgStr}`);
        if (receipt.dueIn.hasHARAlerts || receipt.dueIn.hasRestrictionAlert) {
          this.notificationService.warningMsg(`Acknowledge the alerts before processing.`);
        }
        event.target.checked = false;
        event.preventDefault();
        event.stopPropagation();

      } else {
        receipt.dueIn.selected = true;
        if (receipt.dueIn.hasHARAlerts || receipt.dueIn.hasRestrictionAlert) {
          this.notificationService.warningMsg(`Acknowledge the alerts before processing.`);
        }
      }
    } else {
      receipt.dueIn.selected = false;
    }
    this.receipts[index].dueIn.selected = receipt.dueIn.selected;
    this.checkIfAllSelected();
    this.receiptsListComponentWrapper.populateDataList(this.receipts);
  }

  public printErrorMsg(dueIn: DueIn): string {
    let errorMsg: string = '';
    for (let i: number = 0; i < dueIn.processStatusList.length; i++) {
      if (dueIn.processStatusList[i] !== EDueInProcessStatus.GOOD_FOR_PROCESSING) {
        if (i === dueIn.processStatusList.length - 1) {
          errorMsg += dueIn.processStatusList[i];
        } else {
          errorMsg += dueIn.processStatusList[i] + ', ';
        }
      }
    }
    return errorMsg;
  }

 public ackRestrictionAlertWasRead() {
    this.receipts[this.itemIndexForAlert].dueIn.hasRestrictionAlert = false;
    this.receipts[this.itemIndexForAlert].dueIn.alertForRestrictionAcknowledged = true;
 }

 private getStringValFromEnum(processList: string[]): string[] {
    const enumValArr: string[] = [];
    for (const process of processList) {
      enumValArr.push(EDueInProcessStatus[process]);
    }
    return enumValArr;
 }

 private isStatusAlreadyThere(processStatusList: string[], statusToCheck: string): boolean {
    let isStatusThere: boolean = false;
    for (const status of processStatusList) {
      if (status === statusToCheck) {
        isStatusThere = true;
        break;
      }
    }
    return isStatusThere;
 }

 private contractNumberCheckAtProcessing(receipt: Receipt): boolean {
    let canProcessing = true;
    if ((receipt.dueIn.sellerRef.sellerType === 'ECA' || receipt.dueIn?.sellerRef?.sellerType === 'CON') &&
         this.utilService.isNullOrEmpty(receipt.contractNumber)) {
       receipt.dueIn.selected = false;
       canProcessing = false;
    }
    return canProcessing;
 }
}
