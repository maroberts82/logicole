import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../services/util.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {CommunicationsSubmitRequestApiService} from '../services/communications-submit-request-api.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {OrderInformation} from '../../order/view-orders/models/order-information.model';

@Component({
  selector: 'lc-edi-testing',
  templateUrl: './edi-testing.component.html'
})
export class EdiTestingComponent implements OnInit, OnDestroy {

  @ViewChild('orderWrapper', {static: true})
  public orderWrapperComponent: LcDataWrapperComponent;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public orderId: string;
  public isLoadingOrders: boolean = false;
  public response: string;

  public orderWrapperSettings: LcDataWrapperSettings = {
    id: 'orderWrapper',
    title: 'Orders',
    filterSettings: {
      fields: [
        'id',
        'orderIdentifier',
        'seller.sellerName',
        'createdBy',
        'createdDate'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'id', label: 'ID'},
        {name: 'orderIdentifier', label: 'Order Identifier'},
        {name: 'seller.sellerName', label: 'Seller Name'},
        {name: 'createdBy', label: 'Created By'},
        {name: 'createdDate', label: 'Created Date'}
      ],
      sortDirection: '-',
      defaultSortField: 'createdDate'
    },
    paginationSettings: {
      itemsPerPage: 100
    },
    showRefresh: true
  };

  public orders: OrderInformation[] = [];

  public orderDataDisplayUpdated(data: any): void {
    this.orders = data.length ? data : [];
  }

  constructor(private logger: LoggerService,
              private utilService: UtilService,
              public loginService: LoginService,
              public notificationService: NotificationService,
              private api: CommunicationsSubmitRequestApiService) {
  }

  public ngOnInit() {
    this.loadOrders();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public submitData() {
    this.api.processOrderResubmit(this.orderId)
      .pipe(takeUntil(this.destroy$)).subscribe(resp => {
      this.response = JSON.stringify(resp, null, 4);
    });
  }

  public clearFields() {
    this.orderId = '';
    this.response = '';
  }

  public loadOrders(): void {
    this.isLoadingOrders = true;
    this.api.getDlaGsaOrderList()
      .pipe(takeUntil(this.destroy$)).subscribe(profiles => {
      this.orders = profiles;
      this.orderWrapperComponent.populateDataList(this.orders);
      this.isLoadingOrders = false;
    });
  }

  public trackOrders(index: number, order: OrderInformation) {
    return order.id;
  }

  public orderSelected(order: OrderInformation): void {
    this.orderId = order.id;
    this.submitData();
  }

}
