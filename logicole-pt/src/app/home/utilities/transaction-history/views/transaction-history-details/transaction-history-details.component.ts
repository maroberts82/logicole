import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Transition} from '@uirouter/core';
import {TransactionHistoryApiService} from '../../services/transaction-history-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {RouteUtilitiesConstants} from '../../../constants/route-utilities.constants.ts';
import {LoggerService} from '@lc-logger-service';
import {BusinessEventHistory} from '../../models/business-event-history.model';
import {TransactionHistoryService} from '../../services/transaction-history.service';
import {FinanceBusinessEventDetailsComponent} from '../../components/business-event-details/finance-business-event-details/finance-business-event-details.component';
@Component({
  selector: 'lc-transaction-history-details',
  templateUrl: './transaction-history-details.component.html'
})
export class TransactionHistoryDetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  private id: string;
  private area: string;

  public isLoading: boolean;
  public displayData: BusinessEventHistory = new BusinessEventHistory();

  @ViewChild('financeBusinessEventDetailsComponent', {static: false})
  public financeBusinessEventDetailsComponent: FinanceBusinessEventDetailsComponent;

  constructor(private transition: Transition,
              private navigationService: StateNavigationService,
              private logger: LoggerService,
              private transactionHistorySelectorService: TransactionHistoryService,
              private transactionHistoryApiService: TransactionHistoryApiService) {
  }

  public ngOnInit(): void {
    if (this.transition.params()) {
      this.id = this.transition.params().id;
      this.area = this.transition.params().area;

      this.logger.info('ID: ' + this.id);
      this.logger.info('Area: ' + this.area);

      if (this.id && this.area) {
        this.loadDetails();
      } else {
        this.navigationService.navigateToState(RouteUtilitiesConstants.TRANSACTION_HISTORY_SHELL);
      }

    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadChildDetails(){
    if (this.financeBusinessEventDetailsComponent) {

      if (this.displayData.financeBusinessEvent?.balanceUpdates) {
        this.financeBusinessEventDetailsComponent.getFinanceOutputGroup(this.displayData.financeBusinessEvent?.balanceUpdates);
      }

      this.financeBusinessEventDetailsComponent.loadTableData();
    }
  }

  private loadDetails() {
    if (this.area) {
      this.transactionHistoryApiService.getBusinessEventById(this.id, this.area)
        .pipe(finalize(() => {this.isLoading = false;}), takeUntil(this.destroy$)).subscribe(response => {
        this.displayData = response;
        if (this.displayData) {
          this.displayData.isReversal = this.transactionHistorySelectorService.getReversalDisplayData(this.displayData.reversalOfBusinessEventId);
          setTimeout(_=> this.loadChildDetails());
        }
      });
    }
  }

  public goBack() {
    this.navigationService.navigateToState(RouteUtilitiesConstants.TRANSACTION_HISTORY_SHELL);
  }
}
