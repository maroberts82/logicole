import {AfterViewChecked, ChangeDetectorRef, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from "rxjs";
import {StateNavigationService} from "../../../../services/state-navigation.service";
import {LoggerService, NotificationService} from "@lc-services/*";
import {DomSanitizer} from "@angular/platform-browser";
import {CatalogSearchService} from "../../catalog/catalog-search/services/catalog-search.service";
import {ListService} from "../../lists/services/list.service";
import {ItemService} from "../../../catalog/item-management/services/item.service";
import {CartService} from "../services/cart.service";
import {UtilService} from "../../../../services/util.service";
import {NgForm} from "@angular/forms";
import {OrderElementConstants} from "../../constants/element.constants";
import {PermissionService} from "../../../../services/permission.service";
import {finalize, takeUntil} from 'rxjs/operators';
import {AdviceCode} from "../models/advice-code.model";
import {DemandCode} from "../models/demand-code.model";
import {SignalCode} from "../models/signal-code.model";
import {MediaStatusCode} from "../models/media-status-code.model";
import {PriorityCode} from "../models/priority-code.model";
import {CartItem} from '../models/cart-item.model';
import {Catalog} from '../../../catalog/models/catalog.model';
import {CatalogService} from '../../../catalog/catalog-management/services/catalog.service';
import {AdviceCodeRef} from '../models/advice-code-ref.model';
import {DemandCodeRef} from '../models/demand-code-ref.model';
import {PriorityCodeRef} from '../models/priority-code-ref.model';
import {MediaStatusCodeRef} from '../models/media-status-code-ref.model';
import {SignalCodeRef} from '../models/signal-code-ref.model';
import {DistributionCode} from '../models/distribution-code.model';
import {DistributionCodeRef} from '../models/distribution-code-ref.model';
import {ViewOrdersService} from "../../view-orders/services/vieworders.service";
import {FundingNodeRef} from "../../../finance/models/funding-node-ref.model";

@Component({
  selector: 'lc-cart-item-details',
  templateUrl: './cart-item-details.component.html'
})
export class CartItemDetailsComponent implements OnInit, OnDestroy, AfterViewChecked {
  public canUpdatePrice: boolean = false;
  public canUpdateFunding: boolean = false;
  public canUpdateQuantity: boolean = false;
  public canUpdateRemoveItem: boolean = false;
  public canAddNonSubmitToCart: boolean = false;
  public canUpdateItemAsFreeBuy: boolean = false;
  public minItemQuantity: number = 1;
  public maxItemQuantity: number = 99999;
  public adviceCodes: Array<AdviceCode> = [];
  public demandCodes: Array<DemandCode> = [];
  public fundingOptions: FundingNodeRef[];
  public signalCodes: Array<SignalCode> = [];
  public mediaStatusCodes: Array<MediaStatusCode> = [];
  public priorityCodes: Array<PriorityCode> = [];
  public distributionCodes: Array<DistributionCode> = [];
  public cartItemCopy: CartItem;
  public updatingCartItem: boolean = false;
  public updateCatalogItemPrice: boolean = false;
  public catalog: Catalog = new Catalog();
  public isLoadingFunds: boolean = false;

  @ViewChild('cartItemForm') public cartItemForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private domSanitizer: DomSanitizer,
              public catalogSearchService: CatalogSearchService,
              private logger: LoggerService,
              public listService: ListService,
              public itemService: ItemService,
              public cartService: CartService,
              public customerItemSourcingService: CatalogService,
              private utilService: UtilService,
              private cdr: ChangeDetectorRef,
              private orderService: ViewOrdersService) {
    this.canUpdatePrice = this.permissionService.checkElements(OrderElementConstants.CART_PRICE_UPDATE);
    this.canUpdateFunding = this.permissionService.checkElements(OrderElementConstants.CART_FUNDING_UPDATE);
    this.canUpdateQuantity = this.permissionService.checkElements(OrderElementConstants.CART_QUANTITY_UPDATE);
    this.canUpdateRemoveItem = this.permissionService.checkElements(OrderElementConstants.CART_REMOVE_ITEM_UPDATE);
    this.canAddNonSubmitToCart = this.permissionService.checkElements(OrderElementConstants.CART_IS_NON_SUBMIT);
    this.canUpdateItemAsFreeBuy = this.permissionService.checkElements(OrderElementConstants.CART_FREE_BUY_UPDATE);

  }

  public ngOnInit() {
    this.cartItemCopy = this.utilService.deepCopy(this.cartService.selectedItem);
    this.getDropDownData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngAfterViewChecked() {
    this.cdr.detectChanges();
  }

  public dataPagerChanged(data) {
    this.cartService.selectedItem = data;
    // TODO: if the finance call is updated to get nodes based on item data we'll need to get this if the item changes
    // right now it's the same list
    this.getFunding();
    this.cartItemCopy = this.utilService.deepCopy(this.cartService.selectedItem);
  }

  private getDropDownData() {
    this.getAdviceCodes();
    this.getDemandCodes();
    this.getPriorityCodes();
    this.getMediaStatusCodes();
    this.getSignalCodes();
    this.getDistributionCodes();
    this.getFunding();
  }

  private getAdviceCodes() {
    this.cartService.getAdviceCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.adviceCodes = result;
        this.adviceCodes.forEach(adviceCode => {
          adviceCode.displayText = adviceCode.code + ' - ' + adviceCode.description;
        });
        this.utilService.sortResults(this.adviceCodes, 'displayText', true);
      });
  }

  private getDemandCodes() {
    this.cartService.getDemandCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.demandCodes = result;
        this.demandCodes.forEach(demandCode => {
          demandCode.displayText = demandCode.code + ' - ' + demandCode.description;
        });
        this.utilService.sortResults(this.demandCodes, 'displayText', true);
      });
  }

  private getFunding() {
    this.isLoadingFunds = true;
    this.cartService.getFundingNodes()
      .pipe(
        finalize(() => {
          this.isLoadingFunds = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
        this.fundingOptions = this.utilService.sortResults(result, 'name', true);
      });
  }

  private getPriorityCodes() {
    // TODO:hardcoding the designator value for now, revisit later
    const designator = 'III';
    this.cartService.getPriorityCodesByDesignator(designator)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.priorityCodes = result;
        this.priorityCodes.forEach(priorityCode => {
          priorityCode.displayText = priorityCode.code + ' - ' + priorityCode.description;
        });
        this.priorityCodes.sort(function (a, b) {
          const codeA = parseInt(a.code);
          const codeB = parseInt(b.code);
          return (codeA < codeB) ? -1 : (codeA > codeB) ? 1 : 0;
        });
      });
  }

  private getMediaStatusCodes() {
    this.cartService.getMediaStatusCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.mediaStatusCodes = result;
        this.mediaStatusCodes.forEach(mediaStatusCode => {
          mediaStatusCode.displayText = mediaStatusCode.code + ' - ' + mediaStatusCode.description;
        });
        this.utilService.sortResults(this.mediaStatusCodes, 'displayText', true);
      });
  }

  private getSignalCodes() {
    this.cartService.getSignalCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.signalCodes = result;
        this.signalCodes.forEach(signalCode => {
          signalCode.displayText = signalCode.code + ' - ' + signalCode.description;
        });
        this.utilService.sortResults(this.signalCodes, 'displayText', true);
      });
  }

  private getDistributionCodes() {
    this.cartService.getDistributionCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.distributionCodes = result;
        this.distributionCodes.forEach(distributionCode => {
          distributionCode.displayText = distributionCode.code + ' - ' + distributionCode.description;
        });
        this.distributionCodes.sort(function (a, b) {
          const codeA = parseInt(a.code);
          const codeB = parseInt(b.code);
          return (codeA < codeB) ? -1 : (codeA > codeB) ? 1 : 0;
        });
      });
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public saveCartItem(){
    if (this.cartItemForm.invalid){
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.cartItemForm));
      return;
    }
    this.updateCatalogItemPrice = false;
    this.updatingCartItem = true;
    if (this.cartItemCopy.changedPrice && this.cartItemCopy.changedPrice != this.cartItemCopy.cartPrice) {
      this.cartItemCopy.cartPrice = this.cartItemCopy.changedPrice;
      this.cartService.selectedItem.catalogPurchase.catalog.price = this.cartItemCopy.cartPrice;
      this.catalog = this.utilService.deepCopy(this.cartService.selectedItem.catalogPurchase.catalog);
      this.updateCatalogItemPrice = true;
    }

    this.cartService.updateCartItem(this.cartItemCopy)
      .pipe( finalize(() => {
          this.updatingCartItem = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.cartService.selectedItem = result;
        this.cartService.selectedItem.itemSelected = this.cartItemCopy.itemSelected;
        let index = this.cartService.selectedGroup.items.findIndex(item => item.id === result.id);
        this.cartService.selectedGroup.items[index] = this.cartService.selectedItem;
        this.validateCartItems(this.cartService.selectedGroup);
        if (this.updateCatalogItemPrice) {
          this.updateCatalogItemPurchasePrice();
        }
        this.updateSelectedGroupItemsMap(index);
        this.notificationService.successMsg('The Cart Item Information has been successfully updated', 'Item Update');
      });
  }

  public setFund(fundingNodeId){
    if (!this.utilService.isNullOrUndefined(fundingNodeId)) {
      this.cartItemCopy.fundingNodeId = fundingNodeId.id;
    }
  }

  public updateAdviceCode(adviceCode: AdviceCode) {
    if (!this.utilService.isNullOrUndefined(adviceCode)) {
      this.cartItemCopy.adviceCodeRef = new AdviceCodeRef(adviceCode);
    } else{
      this.cartItemCopy.adviceCodeRef = new AdviceCodeRef();
    }
  }

  public updateDemandCode(demandCode: DemandCode) {
    if (!this.utilService.isNullOrUndefined(demandCode)) {
      this.cartItemCopy.demandCodeRef = new DemandCodeRef(demandCode);
    } else{
      this.cartItemCopy.demandCodeRef = new DemandCodeRef();
    }
  }

  public updatePriorityCode(priorityCode: PriorityCode) {
    if (!this.utilService.isNullOrUndefined(priorityCode)) {
      this.cartItemCopy.priorityCodeRef = new PriorityCodeRef(priorityCode);
    } else{
      this.cartItemCopy.priorityCodeRef = new PriorityCodeRef();
    }
  }

  public updateMediaStatusCode(mediaStatusCode: MediaStatusCode) {
    if (!this.utilService.isNullOrUndefined(mediaStatusCode)) {
      this.cartItemCopy.mediaStatusCodeRef = new MediaStatusCodeRef(mediaStatusCode);
    } else{
      this.cartItemCopy.mediaStatusCodeRef = new MediaStatusCodeRef();
    }
  }

  public updateSignalCode(signalCode: SignalCode){
    if (!this.utilService.isNullOrUndefined(signalCode)) {
      this.cartItemCopy.signalCodeRef = new SignalCodeRef(signalCode);
    } else{
      this.cartItemCopy.signalCodeRef = new SignalCodeRef();
    }
  }

  public updateDistributionCode(distributionCode: DistributionCode) {
    if (!this.utilService.isNullOrUndefined(distributionCode)) {
      this.cartItemCopy.distributionCodeRef = new DistributionCodeRef(distributionCode);
    } else{
      this.cartItemCopy.distributionCodeRef = new DistributionCodeRef();
    }
  }

  public validateCartItems(sellerGroup){
    this.updatingCartItem = true;
    return this.cartService.validateCartItems(sellerGroup)
      .pipe( finalize(() => {
          this.updatingCartItem = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
        for (let i = 0; i < this.cartService.cart.sellerGroups.length; i++) {
          if (sellerGroup.sellerId === this.cartService.cart.sellerGroups[i].sellerId) {
            this.cartService.cart.sellerGroups[i] = result;
            this.cartService.cart.sellerGroups[i].assignedSellerGroupCartUser =  this.cartService.cart.sellerGroups[i].items[0].assignedUserRef;
            this.setGroupTotalPrice(this.cartService.cart.sellerGroups[i]);
          }
        }
        return;
      });
  }

  public updateCatalogItemPurchasePrice(){
    if (!this.utilService.isNullOrEmpty(this.catalog.id)) {
      this.customerItemSourcingService.updateCatalogRecord(this.catalog).subscribe();
    }
  }

  public isSupplementalAddressRequired(cartItem: CartItem): boolean{
    let required: boolean = false;
    if (!this.utilService.isNullOrUndefined(cartItem.signalCodeRef)) {
      if (cartItem.signalCodeRef.code === 'B' || cartItem.signalCodeRef.code === 'J' || cartItem.signalCodeRef.code === 'K'
        || cartItem.signalCodeRef.code === 'L' || cartItem.signalCodeRef.code === 'M') {
        required = true;
      } else {
        this.cartItemCopy.supplementalAddress = '';
      }
    }
    return required;
  }

  private updateSelectedGroupItemsMap(index: number) {
    const key = index + 1;
    if (this.cartService.selectedGroupItemsMap.has(key)) {
      this.cartService.selectedGroupItemsMap.set(key, this.cartService.selectedItem);
    }
  }

  private setGroupTotalPrice(group){
    let totalPrice = 0;
    for (let i = 0; i < group.items.length; i++) {
      totalPrice = group.items[i].cartPrice * group.items[i].quantity + totalPrice;
    }
    group.totalPrice = totalPrice;
  }

}
