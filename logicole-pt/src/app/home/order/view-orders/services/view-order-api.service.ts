import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {Note} from '@lc-app-models';
import {OrderDTO} from '../models/order-dto.model';
import {SearchInput} from '../../../../models/search-input.model';
import {OrderInformation} from '../models/order-information.model';
import {OrderItem} from '../models/order-item.model';
import {DueOutRef} from "../../../receiving/models/dueOut-ref.model";
import { CommodityCodeRef } from 'app/home/catalog/models/commodity-code-ref.model';
import {BuyerOrderItems} from '../../cart/models/buyer-order-items.model';

@Injectable(
    {providedIn: 'root'}
)
export class ViewOrderApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ORDER_API, logger, http, authenticationService, loaderService);
  }

  public cancelOrder(orderId: string){
    return this.get('cancelOrder?id=' + orderId);
  }

  public updateOrderInformation(order: OrderInformation){
    return this.post('updateOrderInformation', order);
  }

  public updateOrderItemDetails(orderItem: OrderItem){
    return this.post('updateOrderItemDetails', orderItem);
  }

  public getOrders() {
    return this.get('getOrders');
  }

  public getOrdersForReviewBySite() {
    return this.get('getOrdersForReviewBySite');
  }

  public submitOrder(order: OrderDTO) {
    return this.post('addOrder', order);
  }

  public updateItemRemainingQuantity(orderId: string, orderLineItemId: string, quantity: number ){
    return this.get('updateItemRemainingQuantity?orderId=' + orderId + '&orderLineItemId=' + orderLineItemId + '&quantity=' + quantity);
  }

  public updateItemPrice(orderId: string, orderLineItemId: string, price: number){
    return this.post('updateItemPrice?orderId=' + orderId + '&orderLineItemId=' + orderLineItemId, price);
  }

  public getOrderInformationById(orderId: String) {
    return this.get('getOrderInformationById?orderId=' + orderId);
  }

  public getOrderItemById(orderItemId: string) {
    return this.get('getOrderItemById?orderItemId=' + orderItemId);
  }

  public addNoteToOrder(orderId: string, note: Note){
    return this.post('addNoteToOrder?orderId=' + orderId, note);
  }

  public removeNoteFromOrder(orderId: string, noteId: string){
    return this.get('removeNoteFromOrder?orderId=' + orderId + '&noteId=' + noteId);
  }

  public getOrderItemSearchResults(searchInput: SearchInput) {
    return this.post('getOrderItemSearchResults', searchInput);
  }

  public getOrderById(orderInformationId: string){
    return this.get('getOrderById?orderId=' + orderInformationId);
  }

  public updateLinkedDueOuts(dueOutRefs: DueOutRef[]) {
    return this.post('updateLinkedDueOuts', dueOutRefs);
  }

  public getCommodityCodeRefsByTransportation() {
    return this.get('getCommodityCodeRefsByTransportation');
  }

  public getFundsByCommodity(commodityCodeRef: CommodityCodeRef) {
    return this.post('getFundsByCommodity', commodityCodeRef);
  }

  public rejectOrderItemRemainingQuantity(orderItemId: string){
    return this.get('rejectOrderItemRemainingQuantity?orderItemId=' + orderItemId);
  }

  public getBuyerSellerAccountListByOrgId(){
    return this.get('getBuyerSellerAccountListByOrgId');
  }

  public approveOrder(buyerGroup: BuyerOrderItems){
    return this.post('approveOrder', buyerGroup);
  }
}
