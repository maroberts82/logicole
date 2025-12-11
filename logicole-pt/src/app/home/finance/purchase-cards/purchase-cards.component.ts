import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ElementConstants, RouteConstants} from '../../../constants';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {NotificationService, ProfileService} from '../../../services/core';
import {Observable} from 'rxjs';
import {LcSearchInputComponent} from '../../../common-components/lc-search-input/lc-search-input.component';
import {FinanceService} from '../services/finance.service';
import {PurchaseCard} from '../models/purchase-card.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {finalize, map, take, takeUntil, tap} from 'rxjs/operators';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';
import {UtilService} from '../../../services/util.service';
import {PermissionService} from '../../../services/permission.service';
import {PurchaseCardBase} from '../common/purchase-card.base';
import {PurchaseCardWorkflowSteps} from '../enums/purchase-card-workflow-steps.enum';

@Component({
  selector: 'lc-purchase-cards',
  templateUrl: './purchase-cards.component.html',
})
export class PurchaseCardsComponent extends PurchaseCardBase implements OnInit, OnDestroy {
  @Input() public purchaseCard: PurchaseCard;

  @ViewChild(LcSearchInputComponent, {static: true})
  public searchInputComponent: LcSearchInputComponent;

  @ViewChild(LcDataWrapperComponent)
  public dataWrapperComponent: LcDataWrapperComponent;

  public newButtonElementCheck = 'finance-purchase-cards-new';
  public searchText: string = '';
  public searchButtonClicked: boolean;
  public isLoading: boolean = false;
  public dataList: PurchaseCard[] = [];
  public displayData: PurchaseCard[] = [];
  public dataWrapperSettings: LcDataWrapperSettings = {
    id: 'purchaseCardsDataWrapper',
    title: 'Purchase Cards',
    headerButtons: [],
    dataFields: [
      {label: 'Card Name', name: 'name', filterable: true, sortable: true},
      {label: 'User Name', name: 'userProfileRef.fullName', filterable: true, sortable: true},
      {label: 'Bank Name', name: 'bankName', filterable: true, sortable: true},
      {label: 'Approving Official', name: 'fundingSourceRef.owningOrg.name', filterable: true, sortable: true},
      {label: 'Order Limit', name: 'orderLimit', filterable: true, sortable: true},
      {label: 'Monthly Limit', name: 'monthlyLimit', filterable: true, sortable: true},
      {label: 'Available Balance', name: 'availableBalance', filterable: true, sortable: true},
      {label: 'Type', name: 'type', filterable: true, sortable: true},
      {label: 'Primary', name: 'isPrimary', filterable: true, sortable: true},
      {label: 'Active', name: 'isActive', filterable: true, sortable: true},
      {label: 'Expiration Date', name: 'expirationDateFormatted', filterable: true, sortable: true},
      {label: 'Step Name', name: 'workflowState.currentStep.name', filterable: true, sortable: true},
    ],
    sortSettings: {
      sortFields: [
        {label: 'Card Name', name: 'name'},
        {label: 'User Name', name: 'userProfileRef.fullName'},
        {label: 'Bank Name', name: 'bankName'},
        {label: 'Approving Official', name: 'approvingOfficial.fullName'},
        {label: 'Order Limit', name: 'orderLimit'},
        {label: 'Monthly Limit', name: 'monthlyLimit'},
        {label: 'Available Balance', name: 'availableBalance'},
        {label: 'Type', name: 'type'},
        {label: 'Primary', name: 'isPrimary'},
        {label: 'Active', name: 'isActive'},
        {label: 'Expiration Date', name: 'expirationDateFormatted'},
        {label: 'Step Name', name: 'workflowState.currentStep.name'},
      ],
      sortDirection: '-',
      defaultSortField: 'expirationDateFormatted'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true,
    showExport: false,
  };

  // const used in template
  public ElementConstants = ElementConstants;
  constructor(private financeService: FinanceService,
              private currentProfileService: ProfileService,
              private navigationService: StateNavigationService,
              public notificationService: NotificationService,
              private datePipe: DmlesDatePipe,
              public utilService: UtilService,
              private permissionService: PermissionService) {
    super(notificationService, utilService);
  }

  public ngOnInit() {
    // Wait until userProfile is loaded to retrieve purchase cards
    this.currentProfileService.initSignedInProfile().pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.getPurchaseCards();
      this.subscribeToRefresh();
    });
  }

  public getPurchaseCards() {
    this.isLoading = true;
    const purchaseCards$: Observable<PurchaseCard[]> = (this.isOrg())
      // Owning Org or Creator
      ? this.financeService.getPurchaseCardsByOrg(this.currentProfileService.selectedAccess, this.destroy$)
      // User
      : this.financeService.getPurchaseCardsByRef(this.currentProfileService.selectedProfile.id, this.destroy$)
        .pipe(
          // Only show cards the User can verify && cards that have been approved
          map(purchaseCards => purchaseCards
            // Make sure there is a workflowState & currentStep
            .filter(purchaseCard => !!purchaseCard.workflowState && !!purchaseCard.workflowState.currentStep)
            .filter(purchaseCard => !this.isOrg()
              && purchaseCard.workflowState.currentStep.name === PurchaseCardWorkflowSteps.VERIFICATION
              || purchaseCard.workflowState.currentStep.name === PurchaseCardWorkflowSteps.APPROVED)),
        );
    purchaseCards$
      .pipe(
        map(purchaseCards => purchaseCards.map(purchaseCard => new PurchaseCard(purchaseCard))),
        tap(purchaseCards => this.populateDataList(purchaseCards)),
        finalize(() => this.isLoading = false),
        take(1)
      ).subscribe();
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.financeService.refreshPurchaseCards$,
      this.getPurchaseCards.bind(this));
  }

  public goToNewPurchaseCardView() {
    this.navigationService.navigateTo(RouteConstants.FINANCE_PURCHASE_CARD_NEW);
  }

  public executeSearch(search?: string) {
    this.searchText = (search || '').trim();
    if (this.searchText.length >= 3) {
      this.searchButtonClicked = true;
      this.getSearchResults();
    } else {
      this.notificationService.warningMsg('Search criteria must be at least 3 characters');
    }
  }

  private getSearchResults() {
    const id = this.isOrg()
      ? this.currentProfileService.selectedAccess.id
      : this.currentProfileService.selectedProfile.id;
    if (id) {
      this.isLoading = true;
      this.financeService.getPurchaseCardsBySearchText(this.searchText, id, this.destroy$)
        .pipe(takeUntil(this.destroy$),
          map(purchaseCards => purchaseCards.map(purchaseCard => new PurchaseCard(purchaseCard))),
          tap(purchaseCards => this.populateDataList(purchaseCards)),
          finalize(() => this.isLoading = false)
        )
        .subscribe();
    }
  }

  private populateDataList(purchaseCards: PurchaseCard[]) {
    this.dataList = purchaseCards.map(purchaseCard => {
      // Format the data for UI display
      purchaseCard.expirationDateFormatted = this.datePipe.transform(purchaseCard.expirationDate);
      return purchaseCard;
    });
    this.dataWrapperComponent.populateDataList(this.dataList);
  }

  public clearSearchInput() {
    this.searchText = '';
  }

  public trackById(index: number, data: PurchaseCard): string {
    return data.id;
  }

  public onPurchaseCardClick(id: string) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_PURCHASE_CARD_DETAILS, {
      'id': id,
      'purchaseCard': null,
    });
  }

  private isOrg(): boolean {
    return this.permissionService.checkElements(ElementConstants.FINANCE_PURCHASE_CARDS_NEW);
  }

  public onPurchaseCardReconciliationClick(purchaseCard: PurchaseCard) {
    this.navigationService.navigateToStateWithDataParameters(
      RouteConstants.FINANCE_PURCHASE_CARD_RECONCILIATION_DETAILS, {
        'id': null,
        'purchaseCard': purchaseCard
      }
    );
  }

  public onRefreshClicked() {
    this.getPurchaseCards();
  }
}
