import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ReconciliationHistory} from '../models/reconciliation-history.model';
import {PurchaseCardRegister} from '../models/purchase-card-register.model';
import {PurchaseCardReconciliationHistoryService} from '../services/purchase-card-reconciliation-history.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-purchase-card-reconciliation-history',
  templateUrl: './purchase-card-reconciliation-history.component.html',
})
export class PurchaseCardReconciliationHistoryComponent implements OnInit, OnChanges, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  @ViewChild(LcDataWrapperComponent)
  public registerHistoryWrapper: LcDataWrapperComponent;

  @Input() public isLoadingRegisterHistory: boolean = false;
  @Input() public registerHistoryDataList: ReconciliationHistory[] = [];
  @Input() public purchaseCardRegister: PurchaseCardRegister;
  @Output() public reconciliationHistory: EventEmitter<ReconciliationHistory> = new EventEmitter<ReconciliationHistory>();
  @Output() public updateRegister: EventEmitter<boolean> = new EventEmitter<boolean>();

  public registerHistorySettings: LcDataWrapperSettings;
  public registerHistoryDisplayData: ReconciliationHistory[] = [];
  public isVoidingReconciliationHistory: boolean = false;
  constructor(private purchaseCardReconciliationHistoryService: PurchaseCardReconciliationHistoryService) { }

  public ngOnChanges(changes: SimpleChanges) {
    if (this.registerHistoryWrapper && changes && changes.registerHistoryDataList && changes.registerHistoryDataList.currentValue !== changes.registerHistoryDataList.previousValue) {
      this.registerHistoryWrapper.populateDataList(changes.registerHistoryDataList.currentValue);
    }
  }

  public ngOnInit() {
    this.setRegisterHistorySettings();
  }

  private setRegisterHistorySettings() {
    this.registerHistorySettings = {
      id: 'registerHistoryDataWrapper',
      title: 'Reconciliation History',
      isInnerObject: true,
      headerButtons: [],
      dataFields: [
        {label: 'Reconciliation Action', name: 'reconciliationAction', filterable: true, sortable: true},
        {label: 'Bank Statement Date', name: 'bankStatementDate', filterable: true, sortable: true, dataType: 'date'},
        {label: 'Bank Statement Amount', name: 'bankStatementAmount', filterable: true, sortable: true},
        {label: 'Date Occurred', name: 'occurredDate', filterable: true, sortable: true, dataType: 'date'},
        {label: 'By User', name: 'byUser.fullName', filterable: true, sortable: true},
        {label: 'Date Voided', name: 'voidedDate', filterable: true, sortable: true},
        {label: 'Voided By User', name: 'voidedByUser.fullName', filterable: true, sortable: true},
      ],
      sortSettings: {
        sortFields: [
          {label: 'Reconciliation Action', name: 'reconciliationAction'},
          {label: 'Bank Statement Date', name: 'bankStatementDate'},
          {label: 'Bank Statement Amount', name: 'bankStatementAmount'},
          {label: 'Date Occurred', name: 'occurredDate'},
          {label: 'By User', name: 'byUser.fullName'},
          {label: 'Date Voided', name: 'voidedDate'},
          {label: 'Voided By User', name: 'voidedByUser.fullName'}
        ],
        sortDirection: '-',
        defaultSortField: 'occurredDate'
      },
      paginationSettings: {
        itemsPerPage: 10
      },
      showExport: false,
      showRefresh: true
    };
  }

  public onReconciliationHistorySelected(reconciliationHistory: ReconciliationHistory) {
    // Void Line Item action
    this.reconciliationHistory.emit(reconciliationHistory);
  }

  public trackByRegisterHistoryId(index: number, data: ReconciliationHistory): string {
    return data.id;
  }

  public onRefreshClicked() {
    // Refresh Statement History
    this.purchaseCardReconciliationHistoryService
      .getReconciliationHistories(this.purchaseCardRegister.id, this.destroy$)
      .subscribe(reconciliationHistories => {
        this.registerHistoryWrapper.populateDataList([...reconciliationHistories]);
      });
  }

  public onVoidLineItem(reconciliationHistory: ReconciliationHistory) {
    // when set to true, the other row actions are hidden, except this one.
    this.isVoidingReconciliationHistory = true;
    reconciliationHistory.isMarkedForVoiding = true;
  }

  public onVoidReconciliationHistory(reconciliationHistory: ReconciliationHistory) {
    reconciliationHistory.isMarkedForVoiding = false;

    this.purchaseCardReconciliationHistoryService
      .voidReconciliationHistory(reconciliationHistory.id, this.destroy$)
      .subscribe(reconciliationHistory => {
        // Update list
        this.reconciliationHistory.emit(reconciliationHistory);

        // After updating list, show buttons
        this.onCancelVoidReconciliationHistory(reconciliationHistory);
        this.updateRegister.emit(true);
      });
  }

  public onCancelVoidReconciliationHistory(reconciliationHistory: ReconciliationHistory) {
    this.isVoidingReconciliationHistory = false;
    reconciliationHistory.isMarkedForVoiding = false;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
