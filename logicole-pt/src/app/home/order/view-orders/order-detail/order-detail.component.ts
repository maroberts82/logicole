import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ViewOrdersService} from '../services/vieworders.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {OrderItemAction} from '../constants/order-item-action.constants';
import {NotificationService} from '@lc-services/*';
import {
  ButtonTypeEnum,
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcMessageBox2Component,
  LcNotes2Component
} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../services/util.service';
import {MessageBoxConfiguration, Note} from '@lc-app-models';
import {Transition} from '@uirouter/core';
import {OrderElementConstants} from '../../constants/element.constants';
import {PermissionService} from '../../../../services/permission.service';
import {OrderItem} from '../models/order-item.model';
import {OrderInformation} from '../models/order-information.model';
import {CartService} from '../../cart/services/cart.service';
import {NgForm} from '@angular/forms';
import {UserSellerAccount} from '../../../fulfillment/models/user-seller-account.model';
import {RouteConstants} from '@lc-constants/*';
import {OrderDTO} from '../models/order-dto.model';
import {DueOutRef} from "../../../receiving/models/dueOut-ref.model";
import {OrderReviewStatus} from '../models/order-review-status.enum';

@Component({
  selector: 'lc-order-detail',
  templateUrl: './order-detail.component.html',
})
export class OrderDetailComponent implements OnInit, OnDestroy {

  public cancellingOrder: boolean = false;
  public collapseItemStatusFlags: boolean = true;
  public completingAction: boolean = false;
  public fundName: string;
  public fundDescription: string;
  public itemAction: string;
  public newItemQuantity: number;
  public orderItem: OrderItem = new OrderItem();
  public order: OrderInformation =  new OrderInformation();
  public userSellerAccount: UserSellerAccount = new UserSellerAccount();
  public totalOrderCost: number = 0;
  public sellerName: string;
  public shippingAddressTitle: string;
  public shippingAddressLine1: string;
  public shippingAddressLine2: string;
  public city: string;
  public state: string;
  public zipCode: string;
  public country: string;
  public supplementalShippingAddressTitle: string;
  public supplementalShippingAddressLine1: string;
  public supplementalShippingAddressLine2: string;
  public supplementalAddressCity: string;
  public supplementalAddressState: string;
  public supplementalAddressZipCode: string;
  public supplementalAddressCountry: string;
  public notesCount: number = 0;
  public totalItemsCost: number;
  public minItemQuantity: number = 0;
  public maxItemQuantity: number = 99999;
  public canManageItems: boolean;
  public isUpdatingOrderInfo: boolean = false;
  public isUpdatingOrderDetails: boolean = false;
  public isStartingOrderInfoUpdate: boolean = false;
  public isStartingOrderDetailsUpdate: boolean = false;
  public isEditingOrderInformation: boolean = false;
  public isUpdatingDueIn: boolean = false;
  public isPriceValueValid: boolean = true;
  public collapsed: boolean = false;
  public originalOrderItem: OrderItem;
  public originalOrderInformation: OrderInformation;
  public linkedDueOuts: Array<DueOutRef>;
  public shipmentMode: string;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private backToPage: string = 'orderHistory';
  @ViewChild('orderDetailsForm') public orderDetailsForm: NgForm;

  @ViewChild('orderNotes', { static: true })
  public orderNotes: LcNotes2Component;

  @ViewChild('messageBoxNotes', {static: true})
  public messageBoxNotes: LcMessageBox2Component;
  public messageBoxNotesConfig: MessageBoxConfiguration = {
    showButtons: 'showCloseButton',
    modalSize: 'large'
  };

  @ViewChild('messageBoxDueOuts', {static: true})
  public messageBoxDueOuts: LcMessageBox2Component;
  public messageBoxDueOutsConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'medium'
  };

  @ViewChild('messageBoxDueOutsQuantityChange', {static: true})
  public messageBoxDueOutsQuantityChange: LcMessageBox2Component;
  public messageBoxDueOutsQuantityChangeConfig: MessageBoxConfiguration = {
    showButtons: 'showOkCancelButtons',
    modalSize: 'large'
  };

  @ViewChild('dueInHistoryWrapper',  {static: true})
  public dueInHistoryWrapper: LcDataWrapperComponent;
  public dueInHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'dueInHistoryWrapper',
    title: 'Due-In History',
    titleIcon: '',
    dataFields: [
      {name: 'reason', label: 'Action', filterable: true, sortable: false, exportable: false},
      {name: 'userRef?.fullName', label: 'User', filterable: true, sortable: false, exportable: false},
      {name: 'createdDate', label: 'Date', filterable: true, sortable: true, exportable: false},
      {name: 'quantity', label: 'Quantity', filterable: true, sortable: false, exportable: false},
      {name: 'price', label: 'Price', filterable: true, sortable: false, exportable: false},
    ],
    showRefresh: false,
    headerButtons: [],
    sortSettings: {
      sortDirection: '-',
      defaultSortField: 'createdDate'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    isCollapsible: true
  };

  @ViewChild('purchasingStatusWrapper',  {static: true})
  public purchasingStatusWrapper: LcDataWrapperComponent;
  public purchasingStatusWrapperSettings: LcDataWrapperSettings = {
    id: 'purchasingStatusWrapper',
    title: 'Due-In Status',
    titleIcon: '',
    dataFields: [
      {name: 'statusCode', label: 'Status Code', filterable: true, sortable: true, exportable: false},
      {name: 'purchasingStatusDTO.transactionDate', label: 'Transaction Date', filterable: true, sortable: false, exportable: false, dataType: 'dateTime'},
      {name: 'purchasingStatusDTO.quantity', label: 'Purchase Quantity', filterable: true, sortable: false, exportable: false},
      {name: 'purchasingStatusDTO.packCode', label: 'Unit of Purchase Code', filterable: true, sortable: false, exportable: false},
      {name: 'purchasingStatusDTO.packPriceAmount', label: 'Unit of Purchase Price', filterable: true, sortable: false, exportable: false},
      {name: 'purchasingStatusDTO.createdDate', label: 'Date Posted', filterable: true, sortable: true, exportable: false, dataType: 'dateTime'},
      {name: 'purchasingStatusDTO.tcnGbl', label: 'Transportation Control Number (TCN)/Government Bill of Lading (GBL)', filterable: true, sortable: false, exportable: false},
      {name: 'purchasingStatusDTO.creditCard', label: 'Purchase card information', filterable: true, sortable: false, exportable: false},
      {name: 'purchasingStatusDTO.accountingClassificationReferenceNumber', label: 'Contract Accounting Classification Reference Number (ACRN)', filterable: true, sortable: false, exportable: false},
      {name: 'purchasingStatusDTO.contractLineItemNumber', label: 'Contract Line Item Number (CLIN)', filterable: true, sortable: false, exportable: false},
      {name: 'purchasingStatusDTO.contractNumber', label: 'Contract Modification Number', filterable: true, sortable: false, exportable: false},
      {name: 'commercialAndGovernmentEntityCode', label: 'Commercial and Government Entity (CAGE) Code', filterable: true, sortable: false, exportable: false},
      {name: 'dataUniversalNumberingSystemNumber', label: 'Data Universal Numbering System number (DUNS)', filterable: true, sortable: false, exportable: false},
      {name: 'purchasingStatusDTO.shipmentMode', label: 'Mode of Shipment', filterable: true, sortable: false, exportable: false},
      {name: 'purchasingStatusDTO.suffixCode', label: 'Suffix Code', filterable: true, sortable: false, exportable: false},
      {name: 'user', label: 'User', filterable: true, sortable: false, exportable: false}
    ],
    showRefresh: false,
    headerButtons: [],
    sortSettings: {
      sortDirection: '-',
      defaultSortField: 'purchasingStatusDTO.createdDate'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    isCollapsible: true
  };

  constructor(public viewOrderService: ViewOrdersService,
              private cartService: CartService,
              private stateNavigationService: StateNavigationService,
              private notificationService: NotificationService,
              private transition: Transition,
              private utilService: UtilService,
              private permissionService: PermissionService) {
    this.canManageItems = this.permissionService.checkElements(OrderElementConstants.ORDER_HISTORY_MANAGE_ITEMS);
  }

  public ngOnInit() {
    window.scrollTo(0, 0);
    this.getOrderDetail();
    if (this.transition.params()) {
      this.backToPage = this.transition.params().backToPage;
    }
    this.viewOrderService.isOrderInformationFormEnabled = false;
    this.viewOrderService.isOrderItemDetailFormEnabled = false;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cancelItem(item, itemIndex){
    this.completingAction = true;
    // This is canceling the item so we use the same call as changing the quantity, just cancel all the remainingQuantity
    this.viewOrderService.updateItemRemainingQuantity(this.order, item.id, 0)
      .pipe(finalize(() => {
          this.completingAction = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
        this.isUpdatingDueIn = false;
        this.getOrderDetail();
        this.completeAction(itemIndex);
        if (result.exceptions && result.exceptions.length > 0){
          this.notificationService.errorMsg('There was problem with updating the fund', 'Item Update Error');
        } else {
          this.notificationService.successMsg('Item has been cancelled', 'Order Update');
        }
    });
  }

  public cancelOrder() {
    // this.cancellingOrder = true;
    // this.viewOrderService.cancelOrder(this.order)
    //   .pipe(finalize(() => {
    //     this.cancellingOrder = false;
    //   }),
    //   takeUntil(this.destroy$))
    //   .subscribe((result) => {
    //   if (result) {
    //     this.order = result;
    //     this.orderDetailWrapperComponent.populateDataList(this.order.orderItems);
    //     if (this.order.exceptions && this.order.exceptions.length > 0){
    //       this.notificationService.errorMsg('There was problem with updating the fund', 'Order Cancel Error');
    //     }
    //   }
    // });
  }

  public completeAction(index){
    this.completingAction = false;
    this.itemAction = null;
    this.isUpdatingDueIn = false;
  }

  public goBack(): void {
    this.stateNavigationService.back();
    // if (this.backToPage === 'orderHistory') {
    //   this.stateNavigationService.navigateTo(RouteConstants.ORDER_VIEW);
    // } else {
    //   this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.RECEIVE_DUEIN, {rerunSearch: 'true'}, false);
    // }
  }

  public getOrderDetail() {
    this.orderItem = this.viewOrderService.selectedOrderItem;
    if (!this.utilService.isNullOrUndefined(this.orderItem) && this.utilService.isNullOrUndefined(this.orderItem.histories)) {
      this.orderItem.histories = [];
    }
    if (!this.utilService.isNullOrUndefined(this.orderItem) && !this.utilService.isNullOrUndefined(this.orderItem.orderInformationRef)) {
      this.viewOrderService.getOrderDetails(this.orderItem.orderInformationRef.id)
        .pipe(finalize(() => {
          }),
          takeUntil(this.destroy$))
        .subscribe((result) => {
          this.order = new OrderInformation(result);
          this.setShippingInformation();
          this.setFundingNodeInformation();
          this.setSellerInformation();
          if (!this.utilService.isNullOrUndefined(this.order.notes)) {
            this.notesCount = this.order.notes.length;
          }
          this.getTotalItemsCost();
          this.getUserSellerAccountNumber();
          this.getShipmentMode();
        });
      this.purchasingStatusWrapper.populateDataList(this.orderItem.purchasingStatuses);
    }
   // this.setCollapseFlags();
  //  this.setItemActionFlags();
    this.getTotalOrderCost();
  }

  // private initSortingData() {
  //   this.sortOrder = new Order(this.order);
  //   this.sortOrder.orderItems = [];
  //   for (let i = 0; i < this.order.orderItems.length; i++) {
  //     this.sortOrder.orderItems.push(new OrderItem(this.order.orderItems[i]));
  //   }
  // }

  public getTotalItemsCost(){
    this.totalItemsCost = 0;
    this.totalItemsCost = this.orderItem.requestedQuantity * this.orderItem.price;
    if (!this.utilService.isNullOrUndefined(this.orderItem.increasedQuantity)) {
      const increasedItemPrice = this.orderItem.increasedQuantity * this.orderItem.price;
      this.totalItemsCost = this.totalItemsCost + increasedItemPrice;
    }
    if (!this.utilService.isNullOrUndefined(this.orderItem.cancelledQuantity)) {
      const cancelledItemPrice = this.orderItem.cancelledQuantity * this.orderItem.price;
      this.totalItemsCost = this.totalItemsCost - cancelledItemPrice;
    }
  }

  public getUserSellerAccountNumber() {
    this.cartService.getUserSellerAccountNumber(this.order.seller.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.userSellerAccount = result;
      });
  }

  public getTotalOrderCost(){
    if (this.orderItem && this.orderItem?.orderInformationRef) {
      this.totalOrderCost = this.orderItem.orderInformationRef.totalPrice;
    }
  }

  public iconChange(){
    this.collapseItemStatusFlags = !this.collapseItemStatusFlags;
  }

  public isActiveItem(item){
    let active = false;
    if (item.remainingQuantity > 0 && (this.utilService.isStringNullOrEmpty(item.orderReviewStatus) || item.orderReviewStatus == OrderReviewStatus.SUBMITTED)){
      active = true;
    }
    return active;
  }

  public isActiveOrder(){
    // let active = false;
    // if (this.order && this.order.orderItems) {
    //   if (!this.canCancelOrEditHoldingOrder()) {
    //     active  = false;
    //   } else {
    //     for (const item of this.order.orderItems) {
    //       if (item.remainingQuantity > 0) {
    //         active = true;
    //       }
    //     }
    //   }
    // }
    // return active;
  }

  public requestNewItemQuantity(item, index){
    this.itemAction = OrderItemAction.ITEM_REQUEST_NEW_QUANTITY;
    this.newItemQuantity = item.remainingQuantity;
    this.isUpdatingDueIn = true;
  }

  public requestItemPrice(item, index){
    this.itemAction = OrderItemAction.ITEM_REQUEST_NEW_PRICE;
    this.isUpdatingDueIn = true;
  }

  public setNewItemQuantity(item, index){
    if (this.newItemQuantity === item.remainingQuantity){
      this.completeAction(index);
      this.notificationService.infoMsg('The quantity entered was the same as the existing quantity. No Update Required.');
    } else{
      this.completingAction = true;
      this.checkForLinkedDueOuts();
      this.viewOrderService.updateItemRemainingQuantity(this.order, item.id, this.newItemQuantity)
        .pipe(finalize(() => {
            this.completingAction = false;
          }),
          takeUntil(this.destroy$))
        .subscribe((result) => {
          this.isUpdatingDueIn = false;
          this.getOrderDetail();
          const orderItem = result;
          this.completeAction(index);
          this.checkForLinkedDueOuts();
          if (orderItem.exceptions && orderItem.exceptions.length > 0){
            this.notificationService.errorMsg('There was problem with updating the fund', 'Item Update Error');
          } else {
            if (orderItem.remainingQuantity === this.newItemQuantity){
              this.notificationService.successMsg('Quantity has been updated', 'Order Update');
            }
          }
      });
    }
  }

  public showCancelAction(i){
    let show = false;
    if (this.isUpdatingDueIn){
      show = true;
    }
    return show;
  }

  public showItemCancelQuantityButton(item){
    let show = false;
    if (this.isActiveItem(item) && !this.isUpdatingDueIn && this.canCancelOrEditHoldingOrder()){
      show = true;
    }
    return show;
  }

  public showItemRequestQuantityButton(item){
    let show = false;
    if (this.isActiveItem(item) && !this.isUpdatingDueIn && this.canCancelOrEditHoldingOrder()){
      show = true;
    }
    return show;
  }

  public showItemChangePriceButton(item) {
    return this.isActiveItem(item) && !this.isUpdatingDueIn && this.canChangePrice();
  }

  public showEditDueinDetails(item) {
    return this.canManageItems && this.isActiveItem(item) && !this.isUpdatingDueIn && !this.viewOrderService.isOrderInformationFormEnabled && !this.isStartingOrderDetailsUpdate;
  }

  public showSetItemRequestQuantityButton(index){
    let show = false;
    if (this.isUpdatingDueIn &&
      this.itemAction === OrderItemAction.ITEM_REQUEST_NEW_QUANTITY){
      show = true;
    }
    return show;
  }

  public showSetItemRequestPriceButton(index){
    let show = false;
    if (this.isUpdatingDueIn &&
      this.itemAction === OrderItemAction.ITEM_REQUEST_NEW_PRICE){
      show = true;
    }
    return show;
  }


  public showOrderCancelButton(){
    // let show = false;
    // show = this.isActiveOrder();
    // return show;
  }

  public showItemCancelQuantityConfirmationButton(index){
    let show = false;
    if (this.isUpdatingDueIn &&
      this.itemAction === OrderItemAction.ITEM_REQUEST_CANCEL){
      show = true;
    }
    return show;
  }

  public showItemActionsButton(item){
    let show = false;

    if (this.showItemRequestQuantityButton(item) || this.showItemCancelQuantityButton(item) || this.showSetItemRequestPriceButton(item) || this.showEditDueinDetails(item)) {
      if (this.canManageItems) {
        show = true;
      }
    }
    return show;
  }

  public startItemCancel(index){
    this.itemAction = OrderItemAction.ITEM_REQUEST_CANCEL;
    this.isUpdatingDueIn = true;
  }

  private setFundingNodeInformation(){
    if (this.order && this.order.fundingNodeRef) {
      this.fundName = this.order.fundingNodeRef.name;
      this.fundDescription = this.order.fundingNodeRef.description;
    }
  }

  private setSellerInformation() {
    if (this.order && this.order.seller) {
      this.sellerName = this.order.seller.sellerName;
    }
  }

  private setShippingInformation() {
    if (!this.utilService.isNullOrUndefined(this.order) && !this.utilService.isNullOrUndefined(this.order.shippingAddress)) {
      this.shippingAddressTitle =  this.order.shippingAddress.title;
      this.shippingAddressLine1 = this.order.shippingAddress.line1;
      this.shippingAddressLine2 = this.order.shippingAddress.line2;
      this.city = this.order.shippingAddress.city;
      this.state = this.order.shippingAddress.state;
      this.zipCode = this.order.shippingAddress.zip;
      this.country = this.order.shippingAddress.country;
    }
  }

  public canCancelOrEditHoldingOrder(){
    let cancelEditHoldingOrder = true;
    if (this.order && this.order.isHoldingOrder && this.order.createdDate) {
      const currentDate = new Date();
      const months = this.getMonthDiff(new Date(this.order.createdDate), currentDate);
      if (months <= 6) {
        cancelEditHoldingOrder = false;
      }
    }

    if (this.order && this.order.sellerTypeOrderConfiguration && !this.order.sellerTypeOrderConfiguration.allowDueinQuantityChange) {
      cancelEditHoldingOrder = false;
    }

    return cancelEditHoldingOrder;
  }

  public canChangePrice() {
    return this.order && this.order.sellerTypeOrderConfiguration && this.order.sellerTypeOrderConfiguration.allowDueinPriceChange;
  }

  public getMonthDiff(date1, date2){
    let numberOfMonths = 0;
    numberOfMonths = (date2.getFullYear() - date1.getFullYear()) * 12;
    numberOfMonths -= date1.getMonth() + 1;
    numberOfMonths += date2.getMonth();
    if (date1.getDate() <= date2.getDate()) {
      numberOfMonths += 1;
    }
    return numberOfMonths;
  }

  public addNotes(){
    this.messageBoxNotes.showDialog();
  }

  public addNoteToOrder(note: Note){
    this.viewOrderService.addNoteToOrder(this.order.id, note)
      .pipe()
      .subscribe((result) => {
        this.order.notes = result.notes;
        this.notesCount = this.order.notes.length;
      });
  }

  public removeNoteFromOrder(note: Note){
    this.viewOrderService.removeNoteFromOrder(this.order.id, note.noteId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.order.notes = result.notes;
        this.notesCount = this.order.notes.length;
      });
  }

  public printOrderDetails() {
    this.viewOrderService.getOrderById(this.order.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        const order: OrderDTO = result;
        this.viewOrderService.setCompleteOrderDetail(order);
        this.stateNavigationService.navigateTo(RouteConstants.ORDER_VIEW_DETAIL_FORM_GENERATION);
      });
  }

  public goToInformationEditMode() {
    if (this.viewOrderService.isOrderItemDetailFormEnabled) {
      this.notificationService.warningMsg('Another section is being edited.  Only one section may be edited at a time');
    } else {
        this.isStartingOrderInfoUpdate = true;
        this.viewOrderService.isOrderInformationFormEnabled = true;
        this.originalOrderInformation = new OrderInformation(this.order);
    }
  }

  public editVendorReferenceNumber(vendorReferenceNumber){
    vendorReferenceNumber = vendorReferenceNumber.trimEnd();
    const vendorReferenceNumberValid = this.validateVendorReferenceNumer(vendorReferenceNumber);
    if (vendorReferenceNumberValid) {
      this.updateOrderInformation();
    } else {
      this.notificationService.errorMsg('Vendor Reference Number is invalid. Only Alphanumeric Characters are allowed');
      return;
    }
  }

  public updateOrderInformation(){
    this.isUpdatingOrderInfo = true;
    this.viewOrderService.updateOrderInformation(this.order)
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        this.viewOrderService.isOrderInformationFormEnabled = false;
        this.isStartingOrderInfoUpdate = false;
        this.isUpdatingOrderInfo = false;
        this.order = response;
        this.notificationService.successMsg('Order Information has been successfully updated', 'Order Update');
      });
  }

  public cancelOrderInformationEdit(){
    this.viewOrderService.isOrderInformationFormEnabled = false;
    this.isStartingOrderInfoUpdate = false;
    this.order = this.originalOrderInformation;
  }

  public goToOrderDetailsEditMode(){
    if (this.viewOrderService.isOrderInformationFormEnabled) {
      this.notificationService.warningMsg('Another section is being edited.  Only one section may be edited at a time');
    } else {
      this.isStartingOrderDetailsUpdate = true;
      this.viewOrderService.isOrderItemDetailFormEnabled = true;
      this.originalOrderItem = new OrderItem(this.orderItem);
    }
  }

  public updateItemPrice(){
    this.orderItem.price = this.orderItem.changedPrice;
    this.completingAction = true;
    this.viewOrderService.updateItemPrice(this.order, this.orderItem.id, this.orderItem.price)
      .pipe(finalize(() => {
          this.completeAction(0);
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.isUpdatingDueIn = false;
        this.getOrderDetail();
        this.orderItem = result;
        this.completeAction(0);
        if (this.orderItem.exceptions && this.orderItem.exceptions.length > 0){
          this.notificationService.errorMsg('There was problem with updating the fund', 'Item Update Error');
        } else {
          this.notificationService.successMsg('Price has been updated', 'Order Update');
        }
      });
  }

  public async updateOrderDetails(){
    if (this.orderDetailsForm.valid) {
      this.isUpdatingOrderDetails = true;
      this.viewOrderService.updateOrderItemDetails(this.orderItem)
        .pipe(takeUntil(this.destroy$))
        .subscribe((response) => {
          this.viewOrderService.isOrderItemDetailFormEnabled = false;
          this.isStartingOrderDetailsUpdate = false;
          this.isUpdatingOrderDetails = false;
          this.orderItem = response;
          this.notificationService.successMsg('Due-In has been successfully updated', 'Due-In Update');
        });
    } else{
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.orderDetailsForm));
    }
  }

  public updateLinkedDueOuts(buttonType: ButtonTypeEnum) {
    switch (buttonType) {
      case ButtonTypeEnum.OK :
        let total = 0;
        total = this.linkedDueOuts.reduce((prev, dueOut) => prev + dueOut.changeDueOutQuantity, 0);
        if (total !== this.newItemQuantity - this.orderItem.remainingQuantity) {
          //TODO: need better wording
          this.notificationService.warningMsg('Your total change must match the Due-In change amount?');
        }
        console.log(this.linkedDueOuts);
      /*  this.viewOrderService.updateLinkedDueOuts(this.linkedDueOuts)
          .pipe(takeUntil(this.destroy$))
          .subscribe((response) => {

          });*/
        break;
      case ButtonTypeEnum.Yes :
        this.messageBoxDueOuts.hideDialog();
        this.linkedDueOuts.forEach(dueOut => dueOut.changeDueOutQuantity = 0);
        // Not showing this until the logic is in place.
     //   this.messageBoxDueOutsQuantityChange.showDialog();
        break;
      default :
        this.messageBoxDueOuts.hideDialog();
    }
  }

  public cancelOrderDetailsEdit(){
    this.viewOrderService.isOrderItemDetailFormEnabled = false;
    this.isStartingOrderDetailsUpdate = false;
    this.orderItem = this.originalOrderItem;
  }

  public dueInHistoryDataDisplayUpdated(data: any): void {
    this.orderItem.histories = data.length ? data : [];
  }

  public purchasingStatusDataDisplayUpdated(data: any): void {
    this.orderItem.purchasingStatuses = data.length ? data : [];
  }

  public updateDueOutQuantity(dueOut: DueOutRef) {
    if (this.newItemQuantity - this.orderItem.remainingQuantity > 0) {
      dueOut.dueOutQuantity + dueOut.changeDueOutQuantity;
    } else {
      dueOut.dueOutQuantity - dueOut.changeDueOutQuantity;
    }
  }

  private validateVendorReferenceNumer(vendorReferenceNumber: string){
    const alphaNumericRegex = /^[A-Za-z0-9]+$/;
    let vendorReferenceNumberValid: boolean;
    if (alphaNumericRegex.test(vendorReferenceNumber)) {
      vendorReferenceNumberValid = true;
    } else {
      vendorReferenceNumberValid = false;
    }
    return vendorReferenceNumberValid;
  }

  private checkForLinkedDueOuts() {
    this.completingAction = false;
    this.linkedDueOuts = [];
    for (const repRecord of this.viewOrderService.selectedOrderItem.replenishmentRecords) {
      if (repRecord.dueOutRefs.length > 0) {
        this.linkedDueOuts = this.linkedDueOuts.concat(repRecord.dueOutRefs);
      }
    }
    if (this.linkedDueOuts.length > 0) {
      this.messageBoxDueOuts.showDialog();
    }
  }

  private getShipmentMode(){
    if (!this.utilService.isNullOrUndefined(this.orderItem) && this.orderItem?.purchasingStatuses && this.orderItem?.purchasingStatuses?.length > 0) {
      let shipmentModes = [];
      this.orderItem.purchasingStatuses.forEach(function (status) {
        if (!this.utilService.isNullOrEmpty(status.purchasingStatusDTO.shipmentMode)) {
          shipmentModes.push(status.purchasingStatusDTO.shipmentMode);
        }
        if (!this.utilService.isNullOrEmpty(status.purchasingStatusDTO.shipmentModeCode)) {
          shipmentModes.push(status.purchasingStatusDTO.shipmentModeCode);
        }
      });
      shipmentModes = shipmentModes.filter(sd => sd != null);
      this.shipmentMode = shipmentModes[0];
    }
  }
}
