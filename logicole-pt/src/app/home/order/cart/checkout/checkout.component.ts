import {ChangeDetectorRef, Component, Input, OnDestroy, OnInit, ViewChild, ViewChildren} from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {CartService} from '../services/cart.service';
import {RouteConstants} from '@lc-constants/*';
import {OrderItem} from '../../view-orders/models/order-item.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LcAddBuyerAddressMessageBoxComponent} from '../../components/add-buyer-address-message-box/lc-add-buyer-address-message-box.component';
import {BuyerShippingAddress} from '@lc-buyer-models';
import {UtilService} from '../../../../services/util.service';
import {OrderDTO} from '../../view-orders/models/order-dto.model';
import {NgControl} from '@angular/forms';
import {OrderElementConstants} from '../../constants/element.constants';
import {PermissionService} from '../../../../services/permission.service';
import {RouteAssemblageConstants} from '../../../assemblage/constants/route-assemblage.constants';
import { CommodityCodeRef } from 'app/home/catalog/models/commodity-code-ref.model';
import { ViewOrdersService } from '../../view-orders/services/vieworders.service';
import { FundingNodeRef } from 'app/home/finance/models/funding-node-ref.model';

@Component({
  selector: 'cart-checkout',
  templateUrl: './checkout.component.html',
  styleUrls: ['./checkout.component.scss']
})
export class CheckoutComponent implements OnInit, OnDestroy {
  @Input() public application: string = '';
  public currentOrderIndex: number = 0;
  public orderRequests: Array<OrderDTO> = [];
  public shippingCollapsed: boolean = true;
  public submittingOrder: boolean = false;
  public shippingHandling: number = 0;
  public shippingCommodityCodeRefs: Array<CommodityCodeRef> = [];
  public shippingFundingNodeRefs: Array<FundingNodeRef> = [];
  public isPriceValueValid: boolean = true;
  public isDelayedDateValid: boolean = true;
  public isHoldingOrderValid: boolean = true;
  public delayedDateMsg: string = '';
  public delayedDateContractLimit: string = '';
  public delayedDateErrorMsg: string;
  public delayedDateLimit: string;
  public maxDelayedDate: Date;
  public minDelayedDate: Date;
  public showOptions: boolean = false;
  public minItemQuantity: number = 1;
  public maxItemQuantity: number = 99999;
  public isLoadingShippingCommodityCodes: boolean = false;
  public isLoadingShippingFunds: boolean = false;


  @ViewChild('vendorReferenceNumberInput') public vendorReferenceNumberInput: NgControl;

  @ViewChild('checkoutComponentWrapper', {static: true})
  public checkoutWrapperComponent: LcDataWrapperComponent;
  public checkoutWrapperSettings: LcDataWrapperSettings = {
    id: 'checkoutComponentWrapper',
    title: 'Items',
    titleIcon: '',
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: false
  };
  @ViewChild('addressMessageBox', {static: true})
  public addressMessageBox: LcAddBuyerAddressMessageBoxComponent;

  @ViewChild('delayedDeliveryDate', {static: true})
  public delayedDeliveryDateInput: LcDataWrapperComponent;

  public checkoutPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public canUpdateQuantity: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  arraySortPipe: any;

  constructor(
    public cartService: CartService,
    private navigationService: StateNavigationService,
    private notificationService: NotificationService,
    private utilService: UtilService,
    private cdr: ChangeDetectorRef,
    private permissionService: PermissionService,
    private orderService: ViewOrdersService) {
    this.canUpdateQuantity = this.permissionService.checkElements(OrderElementConstants.CART_QUANTITY_UPDATE);
  }

  public ngOnInit() {
    this.orderRequests = this.cartService.getOrderRequests();
    if (this.orderRequests.length > 0) {
      setTimeout(this.loadCheckoutDataWrapper, 1000, this.checkoutWrapperComponent, this.checkoutWrapperSettings, this.orderRequests[this.currentOrderIndex].orderItems);
    }
    if (this.orderRequests[this.currentOrderIndex] && this.orderRequests[this.currentOrderIndex].sellerTypeOrderConfiguration.canAcceptPurchaseCard) {
      this.setDefaultPurchaseCard();
    }
    this.setOrderOptions();
    this.cdr.detectChanges();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public calculateDelayedDeliveryDateRange() {
    this.maxDelayedDate = this.utilService.getFutureDate(0, 0, 180);

    if (!this.utilService.isNullOrUndefined(this.orderRequests[this.currentOrderIndex].contractExpirationDate)) {
      const contractEndDate = this.utilService.formatDateToCompare(this.orderRequests[this.currentOrderIndex].contractExpirationDate);
      if (contractEndDate < this.utilService.formatDateToCompare(this.maxDelayedDate)) {
        this.maxDelayedDate = this.orderRequests[this.currentOrderIndex].contractExpirationDate;
        this.delayedDateMsg = 'Delayed Delivery Date cannot be beyond contract end date.';
        this.delayedDateContractLimit = 'Contract Ends: ' + this.utilService.formatDatePretty(this.orderRequests[this.currentOrderIndex].contractExpirationDate);
      }
      this.validateDelayedDate();
    }

    switch (this.orderRequests[this.currentOrderIndex].orderItems[0].catalogPurchase.catalog.commodityCodeRef.commodityType) {
      case 'Med/Surg' : {
        this.minDelayedDate = new Date();
        break;
      }
      case 'Pharmaceutical' : {
        this.minDelayedDate = this.utilService.getFutureDate(0, 0, 30);
        break;
      }
      default : {
        this.minDelayedDate = new Date();
      }
    }
  }

  public getOrderItemQuantity(or) {
    let total: number = 0;
    for (let i = 0; i < or.items.length; i++) {
      total = or.items[i].quantity + total;
    }
    return total;
  }

  public getTotalOrderCost(index) {
    let totalOrderCost = this.getTotalOrderItemsCost(index);
    this.orderRequests[this.currentOrderIndex].shippingHandling = this.shippingHandling;
    totalOrderCost = totalOrderCost + this.shippingHandling;
    return totalOrderCost;
  }

  public getTotalOrderItemsCost(index) {
    let totalItemsCost: number = 0;
    for (let i = 0; i < this.orderRequests[index].orderItems.length; i++) {
      totalItemsCost = this.orderRequests[index].orderItems[i].requestedQuantity * this.orderRequests[index].orderItems[i].price + totalItemsCost;
    }
    return totalItemsCost;
  }

  public selectPurchaseRequest(selected: number) {
    this.currentOrderIndex = selected;
    this.checkoutWrapperComponent.populateDataList(this.orderRequests[this.currentOrderIndex].orderItems);
    this.checkoutWrapperSettings.title = 'Items (' + this.orderRequests[this.currentOrderIndex].orderItems.length + ')';
    this.setDefaultPurchaseCard();
    this.setOrderOptions();
  }

  public setShippingAddress(address) {
    this.orderRequests[this.currentOrderIndex].shippingAddress = address;
    this.shippingCollapsed = !this.shippingCollapsed;
  }

  public setOrderOptions() {
    this.showOptions = false;
    if (!this.utilService.isNullOrUndefined(this.orderRequests[this.currentOrderIndex]) &&
      (this.orderRequests[this.currentOrderIndex].sellerTypeOrderConfiguration.canDoANonSubmitOrder ||
        this.orderRequests[this.currentOrderIndex].sellerTypeOrderConfiguration.canAllowDelayedDeliveryOrders)) {
      this.showOptions = true;
      if (!this.utilService.isNullOrUndefined(this.orderRequests[this.currentOrderIndex]) &&
          this.orderRequests[this.currentOrderIndex].sellerTypeOrderConfiguration.canAllowDelayedDeliveryOrders) {
        this.calculateDelayedDeliveryDateRange();
      }
    }
  }

  public submitOrder() {
    if (!this.shippingCollapsed) {
      this.notificationService.errorMsg('Please confirm your shipping address', 'Checkout Error');
      return;
    }
    if (this.orderRequests[this.currentOrderIndex].shippingAddressList.length === 0 &&
     this.orderRequests[this.currentOrderIndex].sellerTypeOrderConfiguration.shippingAddressRequired) {
      this.notificationService.errorMsg('A Shipping Address is Required', 'Checkout Error');
      return;
    }
    if (this.orderRequests[this.currentOrderIndex].sellerTypeOrderConfiguration.requirePurchaseCard &&
      this.utilService.isNullOrUndefined(this.orderRequests[this.currentOrderIndex].purchaseCardRef)) {
      this.notificationService.errorMsg('Please select a purchase card', 'Checkout Error');
      return;
    }
    if (this.orderRequests[this.currentOrderIndex].sellerTypeOrderConfiguration.canEnterShippingCost && this.orderRequests[this.currentOrderIndex].shippingHandling > 0 &&
      this.utilService.isNullOrUndefined(this.orderRequests[this.currentOrderIndex].shippingCommodityCodeRef)) {
      this.notificationService.errorMsg('Please select a Shipping Commodity Code', 'Checkout Error');
      return;
    }
    if (this.orderRequests[this.currentOrderIndex].sellerTypeOrderConfiguration.canEnterShippingCost && this.orderRequests[this.currentOrderIndex].shippingHandling > 0 &&
      this.utilService.isNullOrUndefined(this.orderRequests[this.currentOrderIndex].shippingFundingNodeRef)) {
      this.notificationService.errorMsg('Please select a Shipping Fund', 'Checkout Error');
      return;
    }
    if (this.isDelayedDateValid && this.isHoldingOrderValid) {
      this.submittingOrder = true;
      this.cartService.submitOrder(this.orderRequests[this.currentOrderIndex], this.currentOrderIndex)
        .pipe(takeUntil(this.destroy$))
        .subscribe((response) => {
          if (response[0].fundingExceptions && response[0].fundingExceptions.length > 0) {
            this.notificationService.errorMsg(response[0].fundingExceptions);
          } else {
            this.submittingOrder = false;
            this.currentOrderIndex = 0;
            this.orderRequests = this.cartService.getOrderRequests();
            if (this.orderRequests.length === 0) {
              this.navigationService.navigateTo(this.application === 'AM' ? RouteAssemblageConstants.ASSEMBLAGE_CART_SUMMARY : RouteConstants.ORDER_CART_SUMMARY);

            } else {
              this.setDefaultPurchaseCard();
              this.setOrderOptions();
            }
          }
        });
    } else {
      this.notificationService.errorMsg(this.delayedDateErrorMsg, this.delayedDateLimit);
    }
  }

  private loadCheckoutDataWrapper(checkoutWrapperComponent: LcDataWrapperComponent, checkoutWrapperSettings: LcDataWrapperSettings, orderItems: Array<OrderItem>) {
    checkoutWrapperComponent.populateDataList(orderItems);
    checkoutWrapperSettings.title = 'Items (' + orderItems.length + ')';
  }

  public getCurrentOrderItems(): Array<OrderItem> {
    if (this.orderRequests && this.orderRequests[this.currentOrderIndex]) {
      return this.orderRequests[this.currentOrderIndex].orderItems;
    } else {
      return new Array<OrderItem>();
    }
  }

  public trackByLine1(index: number, o: any): string {
    return o.line1;
  }

  public checkoutDataDisplayUpdated(data: any): void {
    if (this.orderRequests[this.currentOrderIndex]) {
      this.orderRequests[this.currentOrderIndex].orderItems = data.length ? data : [];
    }
  }

  public addBuyersAddress() {
    this.addressMessageBox.buyerShippingAddress = new BuyerShippingAddress();
    this.addressMessageBox.buyerAddressForm.resetForm();
    this.addressMessageBox.messageBoxOpen();
  }

  public saveAddress(address: BuyerShippingAddress) {
    this.orderRequests[this.currentOrderIndex].shippingAddressList.push(address);
    this.orderRequests[this.currentOrderIndex].shippingAddress = address;

  }

  public setDefaultPurchaseCard(){
    if (this.utilService.isNullOrEmpty(this.orderRequests[this.currentOrderIndex].purchaseCardRef)) {
      const purchaseCards = this.orderRequests[this.currentOrderIndex].purchaseCards;
      if (purchaseCards){
        if (purchaseCards.length === 1) {
          this.orderRequests[this.currentOrderIndex].purchaseCardRef = purchaseCards[0];
        } else {
          const primaryPurchaseCard = purchaseCards.find(card => card.isPrimary);
          if (primaryPurchaseCard) {
            this.orderRequests[this.currentOrderIndex].purchaseCardRef = primaryPurchaseCard;
          }
        }
      }
    }
  }

  public onPurchaseCardChange(event, index){
      this.orderRequests[index].purchaseCardRef = event;
  }

  public updateCheckoutQuantity(orderItem: OrderItem, i: number){
    this.orderRequests[this.currentOrderIndex].orderItems[i].requestedQuantity = orderItem.remainingQuantity;
    this.orderRequests[this.currentOrderIndex].orderItems[i].remainingQuantity = orderItem.remainingQuantity;
  }

  public validateDelayedDate() {
    this.isDelayedDateValid = true;
    this.delayedDateErrorMsg = '';
    this.delayedDateLimit = '';
    const delayedDeliveryDate = this.utilService.formatDateToCompare(this.orderRequests[this.currentOrderIndex].delayedDeliveryDate);
    const endOfFiscalYear = ''; // TODO need to get the end of fiscal year from finance
    for (const item of this.orderRequests[this.currentOrderIndex].orderItems) {
      if (!this.utilService.isNullOrUndefined(item.catalogPurchase.catalog.priceExpireDate)) {
        const itemPricingAgreementExpireDate = this.utilService.formatDateToCompare(item.catalogPurchase.catalog.priceExpireDate);
        if (delayedDeliveryDate > itemPricingAgreementExpireDate) {
          this.isDelayedDateValid = false;
          this.delayedDateErrorMsg = 'Delayed Delivery Date is beyond item\'s pricing agreement expiration date.';
          this.delayedDateErrorMsg = this.delayedDateErrorMsg + 'Item: ' + item.catalogPurchase.catalog.itemRef.shortItemDescription;
          this.delayedDateLimit = 'Delivery Date must be before ' + this.utilService.formatDatePretty(item.catalogPurchase.catalog.priceExpireDate);
          break;
        }
      }
    }

    if (delayedDeliveryDate > this.utilService.formatDateToCompare(this.maxDelayedDate)) {
      this.isDelayedDateValid = false;
      this.delayedDateErrorMsg = 'Delayed Delivery Date is beyond allowed date';
      this.delayedDateLimit = 'Delivery Date must be before ' + this.utilService.formatDatePretty(this.maxDelayedDate);
    }

    if (!this.utilService.isNullOrUndefined(this.orderRequests[this.currentOrderIndex].delayedDeliveryDate) && this.orderRequests[this.currentOrderIndex].isEmergencyOrder) {
      this.isDelayedDateValid = false;
      this.delayedDateErrorMsg = 'Delayed Delivery Date is unavailable for Emergency orders';
    }

    // TODO add a check for the fiscal year
    // switch (this.orderRequests[this.currentOrderIndex].orderItems[0].catalogRecord.commodityCodeRef.commodityType) {
    //   case 'Med/Surg' : {
    //     // Delayed delivery date can cross Fiscal Years if Operations and Maintenance funds are used,
    //     // Delayed delivery date cannot cross Fiscal Years for Air Force Assemblage Management
    //   }
    //   case 'Pharmaceutical' : {
    //     // Delayed delivery date cannot cross Fiscal Years for Operations and Maintenance funded sites
    //     // Delayed delivery can cross Fiscal Years for Air Force Assemblage Management
    //   }
    //   default : {
    //     this.isDelayedDateValid = true;
    //   }
    // }
    if (!this.isDelayedDateValid) {
      this.notificationService.errorMsg(this.delayedDateErrorMsg, this.delayedDateLimit);
    }
  }

  public returnToCart(i: number) {
    this.orderRequests[this.currentOrderIndex].orderItems.splice(i, 1);

    if (this.orderRequests[this.currentOrderIndex].orderItems.length === 0) {
      this.orderRequests.splice(this.currentOrderIndex, 1);
      this.currentOrderIndex = 0;
    }

    if (this.orderRequests.length === 0) {
      this.navigationService.navigateTo(this.application === 'AM' ? RouteAssemblageConstants.ASSEMBLAGE_CART : RouteConstants.ORDER_CART);
    } else {
      this.checkoutWrapperComponent.populateDataList(this.orderRequests[this.currentOrderIndex].orderItems);
      this.checkoutWrapperSettings.title = 'Items (' + this.orderRequests[this.currentOrderIndex].orderItems.length + ')';
    }

    this.notificationService.successMsg('Item returned to cart', 'Checkout Update');
  }

  public setDefaultShippingCommodityCode(){
    if (this.shippingCommodityCodeRefs.length > 0){
      this.orderRequests[this.currentOrderIndex].shippingCommodityCodeRef = this.shippingCommodityCodeRefs[0];
    }
  }

  public loadShippingCommodityCodes() {
    this.isLoadingShippingCommodityCodes= true;
    this.orderService.getCommodityCodeRefsByTransportation()
      .pipe(
        finalize(() => {
          this.isLoadingShippingCommodityCodes = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
        this.shippingCommodityCodeRefs = this.utilService.sortResults(result, 'name', true);
        this.setDefaultShippingCommodityCode();
        this.loadShippingFunds(this.orderRequests[this.currentOrderIndex].shippingCommodityCodeRef);
      });
  }

  public onShippingCommodityCodeChange(event, index){
    this.orderRequests[index].shippingCommodityCodeRef = event;
    this.loadShippingFunds(this.orderRequests[this.currentOrderIndex].shippingCommodityCodeRef);
  }

  public loadShippingFunds(commodityCodeRef) {
    this.isLoadingShippingFunds= true;
    this.orderService.getFundsByCommodity(commodityCodeRef)
      .pipe(
        finalize(() => {
          this.isLoadingShippingFunds = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
        this.shippingFundingNodeRefs =   this.utilService.sortResults(result, 'name', true);
        this.setDefaultShippingFund();
      });
  }

  public setDefaultShippingFund(){
    if (this.shippingFundingNodeRefs.length > 0){
      this.orderRequests[this.currentOrderIndex].shippingFundingNodeRef = this.shippingFundingNodeRefs[0];
    }
  }

  public onShippingFundChange(event, index){
    this.orderRequests[index].shippingFundingNodeRef = event;
  }
}
