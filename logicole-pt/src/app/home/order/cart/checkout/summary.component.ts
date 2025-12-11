import { Component, OnInit } from '@angular/core';
import {CartService} from '../services/cart.service';
import {LoggerService} from '../../../../services/logger/logger.service';
import {StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {ViewOrdersService} from '../../view-orders/services/vieworders.service';
import {OrderDTO} from '../../view-orders/models/order-dto.model';
import {Subject} from 'rxjs';
import {RouteConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'app-summary',
  templateUrl: './summary.component.html'
})
export class SummaryComponent implements OnInit {

  public orders: Array<OrderDTO> = [];
  public collapseItemFlag: Array<boolean> = [];
  public shippingHandling: number;
  public orderSubmittedForReview: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService, private cartService: CartService,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              private viewOrderService: ViewOrdersService) { }

  // This is a hack to get the expand and collapse icons switching on a list in an ngFor
  public collapseToggle(i){
    this.collapseItemFlag[i] = !this.collapseItemFlag[i];
  }

  public print(){

  }
  public generateForm(orderId: string) {
    this.viewOrderService.getOrderById(orderId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        const order: OrderDTO = result;
        this.viewOrderService.setCompleteOrderDetail(order);
        this.navigationService.navigateTo(RouteConstants.ORDER_CART_SUMMARY_FORM_GENERATION);
      });
  }

  public ngOnInit() {
    this.orders = this.cartService.getSubmittedOrders();
    this.orderSubmittedForReview = this.orders[0]?.seller?.reviewSubmittedOrders;
    for (let i = 0; i < this.orders.length; i++){
      this.collapseItemFlag.push(true);
    }
  }

  public getTotalItemsCost(index){
    let totalItemsCost: number = 0;
    totalItemsCost = totalItemsCost + this.viewOrderService.getTotalOrderCost(this.orders[index]);
    return totalItemsCost;
  }

  public getTotalOrderCost(index){
    let totalOrderCost: number = 0;
    totalOrderCost = totalOrderCost + this.getTotalItemsCost(index);
    if (this.orders[index].sellerTypeOrderConfiguration.canEnterShippingCost){
      if (this.utilService.isNullOrUndefined(this.orders[index].shippingHandling)){
        this.orders[index].shippingHandling = 0;
      }
      totalOrderCost = totalOrderCost + this.orders[index].shippingHandling;
    }
    return totalOrderCost;
  }
}
