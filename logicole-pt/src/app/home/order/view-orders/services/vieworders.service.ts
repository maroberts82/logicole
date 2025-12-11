import { Injectable } from '@angular/core';
import {OrderInformation} from '../models/order-information.model';
import {LoggerService} from '@lc-logger-service';
import {ViewOrderApiService} from './view-order-api.service';
import {NotificationService} from '@lc-services/*';
import {BehaviorSubject, Observable} from 'rxjs';
import {tap} from 'rxjs/operators';
import {Note} from '@lc-app-models';
import {PermissionService} from '../../../../services/permission.service';
import {OrderItem} from '../models/order-item.model';
import {OrderDTO} from '../models/order-dto.model';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {DueOutRef} from "../../../receiving/models/dueOut-ref.model";
import { CommodityCodeRef } from 'app/home/catalog/models/commodity-code-ref.model';
import {BuyerOrderItems} from '../../cart/models/buyer-order-items.model';

@Injectable(
  {providedIn: 'root'}
)
export class ViewOrdersService {

  public selectedOrderItem: OrderItem;
  public refreshOrdersDataRequired$ = new BehaviorSubject<boolean>(false);
  public selectedSearchType: string = '';
  public isOrderItemDetailFormEnabled: boolean = false;
  public isOrderInformationFormEnabled: boolean = false;
  public confirmingDelete: boolean = false;
  public receivedQuantity: number;
  public selectedOrder: OrderDTO;

  constructor(private logger: LoggerService,
              private viewOrderApiService: ViewOrderApiService,
              public permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  // public cancelOrder(orderItem: OrderItem){
  //   return this.viewOrderApiService.cancelOrder(orderItem.id).pipe(
  //     tap((result) => {
  //       this.selectedOrder = result;
  //       this.refreshOrdersDataRequired$.next(true);
  //     }));
  // }

  public updateOrderInformation(order: OrderInformation){
    return this.viewOrderApiService.updateOrderInformation(order).pipe(
      tap ((result) => {
        this.refreshOrdersDataRequired$.next(true);
      })
    );
  }

  public updateOrderItemDetails(orderItem: OrderItem){
    return this.viewOrderApiService.updateOrderItemDetails(orderItem).pipe(
      tap ((result) => {
        this.selectedOrderItem = result;
        this.refreshOrdersDataRequired$.next(true);
      })
    );
  }

  public getOrderItem(orderItem: OrderItem) {
    return this.viewOrderApiService.getOrderItemById(orderItem.id).pipe(
      tap((result) => {
        this.selectedOrderItem = result;
      }));
  }

  public getOrderItemById(orderId: string) {
    return this.viewOrderApiService.getOrderItemById(orderId).pipe(
      tap((result) => {
        this.selectedOrderItem = result;
      }));
  }

  public getOrderDetails(orderId: String) {
    return this.viewOrderApiService.getOrderInformationById(orderId);
  }

  // public getOrderDetailsFromOrderRef(orderItem: OrderRef) {
  //   return this.viewOrderApiService.getOrderById(orderRef.id).pipe(
  //     tap((result) => {
  //       this.selectedOrder = result;
  //     }));
  // }

  public getOrders(){
    return this.viewOrderApiService.getOrders();
  }

  public getOrdersForReviewBySite() {
    return this.viewOrderApiService.getOrdersForReviewBySite();
  }

  public getTotalOrderCost(order){
    let totalOrderCost = 0;
    if (order) {
      for (const item of order.orderItems) {
        totalOrderCost = totalOrderCost + item.price * item.requestedQuantity;
      }
    }
    return totalOrderCost;
  }

  public updateItemRemainingQuantity(order, itemId, newQuantity){
    return this.viewOrderApiService.updateItemRemainingQuantity(order.id, itemId, newQuantity)
      .pipe(tap((result) => {
        this.selectedOrderItem = result;
        this.refreshOrdersDataRequired$.next(true);
      }));
  }

  public updateItemPrice(order, itemId, price){
    return this.viewOrderApiService.updateItemPrice(order.id, itemId, price)
      .pipe(tap((result) => {
        this.selectedOrderItem = result;
        this.refreshOrdersDataRequired$.next(true);
      }));
  }

  public addNoteToOrder(orderId: string, note: Note): Observable<OrderDTO>{
    return this.viewOrderApiService.addNoteToOrder(orderId, note);
  }

  public removeNoteFromOrder(orderId: string, noteId: string): Observable<OrderDTO> {
    return this.viewOrderApiService.removeNoteFromOrder(orderId, noteId);
  }

  public getOrderItemSearchResults(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.viewOrderApiService.getOrderItemSearchResults(searchInput);
  }

  public setCompleteOrderDetail(order: OrderDTO){
    this.selectedOrder = order;
  }

  public getOrderById(orderInformationId: string): Observable<OrderDTO>{
    return this.viewOrderApiService.getOrderById(orderInformationId);
  }

  public updateLinkedDueOuts(dueOutRefs: DueOutRef[]) {
    return this.viewOrderApiService.updateLinkedDueOuts(dueOutRefs);
  }

  public getCommodityCodeRefsByTransportation() {
    return this.viewOrderApiService.getCommodityCodeRefsByTransportation();
  }

  public getFundsByCommodity(shippingCommodityCodeRef: CommodityCodeRef) {
    return this.viewOrderApiService.getFundsByCommodity(shippingCommodityCodeRef);
  }

  public rejectOrderItemRemainingQuantity(orderItemId: string){
    return this.viewOrderApiService.rejectOrderItemRemainingQuantity(orderItemId);
  }

  public getBuyerSellerAccountListByOrgId(){
    return this.viewOrderApiService.getBuyerSellerAccountListByOrgId();
  }

  public approveOrder(buyerGroup: BuyerOrderItems){
    return this.viewOrderApiService.approveOrder(buyerGroup);
  }
}
