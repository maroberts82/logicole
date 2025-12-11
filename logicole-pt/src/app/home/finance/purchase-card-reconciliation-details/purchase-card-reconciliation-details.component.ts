import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {concatMap, finalize, take, takeUntil, tap} from 'rxjs/operators';
import {DatePipe} from '@angular/common';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Observable, Subject} from 'rxjs';
import {Transition} from '@uirouter/core';

import {NotificationService} from '@lc-services/*';
import {PurchaseCardReconciliationHistoryService} from '../services/purchase-card-reconciliation-history.service';
import {PurchaseCardRegisterService} from '../services/purchase-card-register.service';
import {StateNavigationService} from '../../../services/state-navigation.service';

import {PurchaseCard} from '../models/purchase-card.model';
import {PurchaseCardRegister} from '../models/purchase-card-register.model';
import {ReconciliationHistory} from '../models/reconciliation-history.model';
import {ReconciliationPeriod} from '../models/reconciliation-period.model';

export enum RegisterAction {
  RECONCILE,
  DISPUTE,
}

@Component({
  selector: 'lc-purchase-card-reconciliation-details',
  templateUrl: './purchase-card-reconciliation-details.component.html',
})
export class PurchaseCardReconciliationDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public purchaseCardReconciliationPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public reconciling: Array<boolean> = [];
  public clicked: Array<boolean> = [];

  public lookups: Array<PurchaseCardRegister> = [];
  public displayData: PurchaseCardRegister[] = [];
  public reconciliationPeriods: ReconciliationPeriod[] = [];
  public reconciliationHistories: ReconciliationHistory[] = [];
  public periodList: any[] = [];

  public purchaseCard: PurchaseCard = new PurchaseCard();
  public reconciliationPeriod: ReconciliationPeriod = new ReconciliationPeriod();
  public selectedPurchaseCardRegister: PurchaseCardRegister;

  public selectedPeriod: string = null;
  public selectedPeriodId: string = null;
  public currentPeriodId: string = null;

  public loadingPeriods: boolean = false;
  public isReconciling: boolean = false;
  public statementAmount: number = 0;

  @ViewChild('purchaseCardReconciliationDetailsWrapper')
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'purchaseCardReconciliationDetailsWrapper',
    title: 'Card Register',
    isInnerObject: true,
    headerButtons: [],
    dataFields: [
      {name: 'reconciliationState', label: 'Reconciliation Status', sortable: true, filterable: true, exportable: true},
      {name: 'orderRef.orderStatus', label: 'Order Status', sortable: true, filterable: true, exportable: true},
      {name: 'orderRef.orderTotal', label: 'Order Total', sortable: true, filterable: true, exportable: true},
      {name: 'currentStatement', label: 'Current Statement Amount', sortable: true, filterable: true, exportable: true},
      {name: 'outstandingTotal', label: 'Previous Balance Paid', sortable: true, filterable: true, exportable: true},
      {name: 'reconciledTotal', label: 'Total Balance Paid', sortable: true, filterable: true, exportable: true},
      {name: 'orderDate', label: 'Order Date', sortable: true, filterable: true, exportable: true},
      {name: 'callNumber', label: 'Order Call Number', sortable: true, filterable: true, exportable: true},
      {name: 'sellerRef.sellerName', label: 'Supplier Name', sortable: true, filterable: true, exportable: true},
    ],
    sortSettings: {
      sortFields: [
        {label: 'Reconciliation Status', name: 'reconciliationState'},
        {label: 'Order Status', name: 'orderRef.orderStatus'},
        {label: 'Order Total', name: 'orderRef.orderTotal'},
        {label: 'Current Statement Amount', name: 'currentStatement'},
        {label: 'Previous Balance Paid', name: 'outstandingTotal'},
        {label: 'Total Balance Paid', name: 'reconciledTotal'},
        {label: 'Order Date', name: 'orderDate'},
        {label: 'Order Call Number', name: 'callNumber'},
        {label: 'Supplier Name', name: 'sellerRef.sellerName'},
      ],
      sortDirection: '-',
      defaultSortField: 'orderDate'
    },
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 200
    },
  };

  constructor(private navigationService: StateNavigationService,
              public transition: Transition,
              private notificationService: NotificationService,
              private datePipe: DatePipe,
              private purchaseCardRegisterService: PurchaseCardRegisterService,
              private purchaseCardReconciliationHistoryService: PurchaseCardReconciliationHistoryService) { }

  public ngOnInit() {
    const transitionParams = this.transition.params();
    if (transitionParams.purchaseCard) {
      this.purchaseCard = new PurchaseCard(transitionParams.purchaseCard);
      this.loadPeriods();
      this.loadDetails().subscribe();
    }
  }

  private loadPeriods() {
    this.loadingPeriods = true;
    this.purchaseCardRegisterService.getReconciliationPeriods(this.purchaseCard.id).pipe(
      finalize(() => {
        this.loadingPeriods = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe(periods => {
      this.reconciliationPeriods = periods;

      for (const period of periods) {
        this.periodList.push({
          optionValue: this.datePipe.transform(period.startDate) + ' - ' + this.datePipe.transform(period.endDate),
          id: period.id
        });
      }
    });
  }

  private loadDetails(): Observable<PurchaseCardRegister[]> | undefined {
    return this.purchaseCardRegisterService.getCurrentReconciliationPeriod(this.purchaseCard.id).pipe(
      tap(reconciliationPeriod => {
        this.reconciliationPeriod = reconciliationPeriod;
        this.currentPeriodId = reconciliationPeriod.id;
        this.selectedPeriodId = reconciliationPeriod.id;
        this.selectedPeriod = this.datePipe.transform(reconciliationPeriod.startDate)
          + ' - ' + this.datePipe.transform(reconciliationPeriod.endDate);
      }),
      concatMap(reconciliationPeriod =>
        this.purchaseCardRegisterService.getRegisterForPeriod(this.purchaseCard.id, reconciliationPeriod.id)),
      tap(purchaseCardReconciliation => {
        this.lookups = purchaseCardReconciliation;
        this.loadReconcilingChecks(purchaseCardReconciliation.length);
        this.populateDataWrapper();
      }),
      take(1)
    );
  }

  private loadDetailsByPeriodId(periodId: string) {
    this.purchaseCardRegisterService.getRegisterForPeriod(this.purchaseCard.id, periodId).pipe(takeUntil(this.destroy$))
      .subscribe(purchaseCardReconciliation => {
        this.lookups = purchaseCardReconciliation;
        if (periodId === this.currentPeriodId) {
          this.loadReconcilingChecks(purchaseCardReconciliation.length);
        } else {
          this.resetClickedChecks(purchaseCardReconciliation.length);
        }
        this.populateDataWrapper();
      });
  }

  private loadReconcilingChecks(lookupsLength: number) {
    for (let i = 0; i < lookupsLength; i++) {
      this.reconciling[i] = false;
    }
    this.resetClickedChecks(lookupsLength);
  }

  private resetClickedChecks(lookupsLength: number) {
    for (let i = 0; i < lookupsLength; i++) {
      this.clicked[i] = false;
    }
  }

  public populateDataWrapper() {
    if (this.lookupWrapperComponent) {
      this.lookupWrapperComponent.populateDataList(this.lookups);
    }
  }

  public onCancelReconcile(index: number) {
    this.reconciling[index] = false;
    this.isReconciling = false;
  }

  public onReconcilePurchaseCard(index: number) {
    this.statementAmount = 0;
    this.isReconciling = true;
    this.reconciling[index] = true;
  }

  public reconcile(index: number, registerId: string) {
    if (this.statementAmountValid()) {
      this.registerAction(registerId, index, RegisterAction.RECONCILE).pipe(
        concatMap(_ => this.loadDetails())
      ).subscribe();
    }
  }

  public dispute(index: number, registerId: string) {
    if (this.statementAmountValid()) {
      this.registerAction(registerId, index, RegisterAction.DISPUTE).pipe(
        concatMap(_ => this.loadDetails())
      ).subscribe();
    }
  }

  private statementAmountValid(): boolean {
    if (this.statementAmount && this.statementAmount !== 0) {
      return true;
    } else {
      return false;
      this.notificationService.errorMsg('Cannot provide a Statement Amount of $0.00');
    }
  }

  private registerAction(registerId, index: number, action: RegisterAction): Observable<PurchaseCardRegister> | undefined {
    let registerAction$: Observable<PurchaseCardRegister>;
    let message: string;
    switch (action) {
      case RegisterAction.DISPUTE:
        registerAction$ = this.purchaseCardRegisterService.dispute(registerId, this.statementAmount);
        message = `Register ${registerId} disputed successfully`;
        break;
      case RegisterAction.RECONCILE:
        registerAction$ = this.purchaseCardRegisterService.reconcile(registerId, this.statementAmount);
        message = `Register ${registerId} reconciled successfully`;
        break;
    }

    if (registerAction$) {
      return registerAction$.pipe(
        tap(purchaseRegister => {
          this.notificationService.successMsg(message);
          this.isReconciling = false;
          this.reconciling[index] = true;
          this.onRegisterClick(index, purchaseRegister);
        }),
        take(1)
      );
    }
  }

  public onRegisterClick(index: number, purchaseCardRegister: PurchaseCardRegister) {
    this.resetClickedChecks(this.lookups.length);
    this.clicked[index] = true;
    this.onShowHistory(purchaseCardRegister);
  }

  public onShowHistory(purchaseCardRegister: PurchaseCardRegister) {
    this.selectedPurchaseCardRegister = purchaseCardRegister;
    // Show statement history
    this.purchaseCardReconciliationHistoryService
      .getReconciliationHistories(purchaseCardRegister.id, this.destroy$)
      .subscribe(reconciliationHistories => {
        this.reconciliationHistories = [...reconciliationHistories];
      });
  }

  public onReconciliationHistory(reconciliationHistory: ReconciliationHistory) {
    // Update list with new record
    this.onShowHistory(this.selectedPurchaseCardRegister);
  }

  private onPeriodSelected(periodId: string) {
    this.loadDetailsByPeriodId(periodId);
  }

  public onPeriodChanged(periodOption: any) {
    // User selected "x" to clear values, default back to current period
    if (!periodOption) {
      this.selectedPeriodId = this.currentPeriodId;
      this.reconciliationPeriod = this.reconciliationPeriods[0];
      this.onPeriodSelected(this.currentPeriodId);
    } else {
      for (let i = 0; i < this.periodList.length; i++) {
        if (this.periodList[i].id === periodOption.id) {
          this.selectedPeriodId = this.periodList[i].id;
          this.reconciliationPeriod = this.reconciliationPeriods[i];
          this.onPeriodSelected(this.periodList[i].id);
          break;
        }
      }
    }
  }

  public trackLookups(index: number, record: PurchaseCardRegister) {
    return record.id;
  }

  public back() {
    this.navigationService.back();
  }

  public onRefreshClicked() {
    this.loadDetails().subscribe(_ => {
      this.isReconciling = false;
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onUpdateRegister($event: boolean) {
    this.onRefreshClicked();
  }
}
