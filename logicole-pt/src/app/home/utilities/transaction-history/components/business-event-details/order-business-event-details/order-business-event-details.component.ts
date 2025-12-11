import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {OrderBusinessEvent} from '../../../models/order-models/order-business-event.model';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import { TransactionHistoryService } from '../../../services/transaction-history.service';

@Component({
  selector: 'lc-order-business-event-details',
  templateUrl: './order-business-event-details.component.html'
})
export class OrderBusinessEventDetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoading: boolean;

  @Input()
  public orderBusinessEvent: OrderBusinessEvent;

  constructor(private utilService: UtilService,
              private notificationService: NotificationService,
              private transactionHistoryService: TransactionHistoryService) {
  }

  public ngOnInit(): void {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
