import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {CartService} from '../cart/services/cart.service';
import {ViewOrdersService} from '../view-orders/services/vieworders.service';
import {BuyerOrderItems} from '../cart/models/buyer-order-items.model';
import {LcExpandCollapseComponent} from '../../../common-components/lc-expand-collapse/lc-expand-collapse.component';
import {CatalogPurchase} from '../models/catalog-purchase.model';
import {RouteConstants} from '@lc-constants/*';
import {CatalogSummary} from '../../catalog/catalog-management/models/catalog-summary.model';
import {ItemService} from '../../catalog/item-management/services/item.service';
import {CatalogService} from '../../catalog/catalog-management/services/catalog.service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {UtilService} from '../../../services/util.service';
import {CatalogSearchService} from '../catalog/catalog-search/services/catalog-search.service';
import {FilterField} from '../../../common-components/lc-data-wrapper/model/filter-field';
import {OrderItem} from '../view-orders/models/order-item.model';
import {NotificationService} from '@lc-services/*';
import {BuyerService} from '../../organization/organization-role-services-management/buyer/services/buyer.service';
import {Seller} from '@lc-seller-models';
import {OrderElementConstants} from '../constants/element.constants';
import {PermissionService} from '../../../services/permission.service';

@Component({
  selector: 'lc-distribution-review',
  templateUrl: './distribution-review.component.html',
  styleUrls: ['./distribution-review.component.scss']
})
export class DistributionReviewComponent implements OnInit, OnDestroy {
  @Input() public application: string = '';
  public loadingReviewList: boolean = false;
  public buyerOrderItems: Array<BuyerOrderItems> = [];
  public selectedCatalogSummary: CatalogSummary = new CatalogSummary();
  public filterFields: string[] = [];
  public searchText: string;
  public sortOrder: string;
  public minItemQuantity: number = 1;
  public maxItemQuantity: number = 99999;
  public isUpdatingItem: boolean = false;
  public isApprovingOrder: boolean = false;
  public authorizedSupplier: Array<Seller> = [];
  public canApproveOrder: boolean = false;
  public canRemoveItem: boolean = false;
  public canUpdateSupplier: boolean = false;
  public canUpdateQuantity: boolean = false;

  @ViewChild('buyerSection')
  public buyerSection: LcExpandCollapseComponent;

  @ViewChild('reviewListComponentWrapper', {static: true})
  public reviewListComponentWrapper: LcDataWrapperComponent;
  public distributionReviewComponentWrapperSettings: LcDataWrapperSettings = {
    id: 'reviewListComponentWrapper',
    title: 'Distribution Review',
    totalCountLabel: 'Total Customers',
    dataFields: [
      {name: 'buyerName', label: 'Customer', filterable: false, sortable: true, exportable: false},
      {name: 'catalogPurchase.catalog.sellerRef.sellerName', label: 'Supplier', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.catalog.itemRef.enterpriseProductIdentifier', label: 'Enterprise Product Identifier', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.catalog.shortDescription', label: 'Item', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.catalog.itemRef.manufacturer', label: 'Manufacturer', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.catalog.itemPackaging.packageUnitDescription', label: 'Packaging', filterable: true, sortable: false, exportable: false},
      {name: 'price', label: 'Item Price', filterable: true, sortable: false, exportable: false},
    ],
    showRefresh: true,
    headerButtons: [],
    sortSettings: {
      defaultSortField: 'buyerName'
    },
    paginationSettings: {
      itemsPerPage: 5
    },
    showHeading: true
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public viewOrderService: ViewOrdersService,
              public itemService: ItemService,
              public catalogService: CatalogService,
              public buyerService: BuyerService,
              private navigationService: StateNavigationService,
              private catalogSearchService: CatalogSearchService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService) {
    this.canApproveOrder = this.permissionService.checkElements(OrderElementConstants.DISTRIBUTION_REVIEW_APPROVE_ORDER);
    this.canUpdateSupplier = this.permissionService.checkElements(OrderElementConstants.DISTRIBUTION_REVIEW_SUPPLIER_UPDATE);
    this.canRemoveItem = this.permissionService.checkElements(OrderElementConstants.DISTRIBUTION_REVIEW_REMOVE_ITEM);
    this.canUpdateQuantity = this.permissionService.checkElements(OrderElementConstants.DISTRIBUTION_REVIEW_QUANTITY_UPDATE);
  }

  ngOnInit(): void {
    this.getOrdersForReviewBySite();
    this.sortOrder = 'catalogPurchase.catalog.sellerRef.sellerName';
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public approveOrder(buyerGroup){
    for (const item of buyerGroup.items) {
      if (this.utilService.isNullOrUndefined(item.catalogPurchase.catalog.sellerRef)){
        this.notificationService.errorMsg('Need to select a supplier for: ' + item.catalogPurchase.catalog.itemRef.shortItemDescription);
        return;
      }
      if (this.utilService.isNullOrUndefined(item.requestedQuantity)) {
        this.notificationService.errorMsg('Need to have quantity for: ' + item.catalogPurchase.catalog.itemRef.shortItemDescription);
        return;
      }
    }

    this.isApprovingOrder = true;
    this.viewOrderService.approveOrder(buyerGroup)
      .pipe(
        finalize(() => {
          this.isApprovingOrder = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        let exceptions: string = '';
        for(let buyerGroup of result){
          for(let exception of buyerGroup.exceptions){
            exceptions = exceptions.concat(' '+exception);
          }
        }
        if (!this.utilService.isStringNullOrEmpty(exceptions)) {
            this.notificationService.errorMsgWithHtml(exceptions);
        } else {
          this.buyerOrderItems = result;
          this.reviewListComponentWrapper.populateDataList(this.buyerOrderItems);
          this.notificationService.successMsg('Order has been successfully approved');
          this.resetCollapseFlags();
        }
      });
  }

  public orderSearchDataDisplayUpdated(data: any): void {
    this.buyerOrderItems = data.length ? data : [];
  }

  public goToDetails(catalogPurchase: CatalogPurchase){
    this.catalogSearchService.selectedSourcing = catalogPurchase;
    this.catalogService.selectedCatalogSummary = this.selectedCatalogSummary = this.utilService.deepCopy(catalogPurchase.catalog);
    this.itemService.getItemDetails(catalogPurchase.item.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.catalogSearchService.setSelectedItem(result);
        this.navigationService.navigateTo(RouteConstants.ORDER_REVIEW_ITEM_DETAILS);
      });
  }

  public trackByBuyerGroup(index: number, group: BuyerOrderItems): string {
    return group.buyerId;
  }

  public updateFilterFields(dataWrapperFields: FilterField[]){
    this.filterFields = [];
    for (const field of dataWrapperFields){
      if (field.selected) {
        this.filterFields.push(field.name);
      }
    }
  }

  public rejectOrderItem(item: OrderItem){
    this.isUpdatingItem = true;
    this.viewOrderService.rejectOrderItemRemainingQuantity(item.id)
      .pipe(
        finalize(() => {
          this.isUpdatingItem = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.buyerOrderItems = result;
        this.reviewListComponentWrapper.populateDataList(this.buyerOrderItems);
        this.notificationService.successMsg('Item successfully removed', 'Distribution List Update');
        this.resetCollapseFlags();
      });
  }

  public getOrdersForReviewBySite(){
    this.loadingReviewList = true;
    this.viewOrderService.getOrdersForReviewBySite()
      .pipe( finalize(() => {
          this.loadingReviewList = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.buyerOrderItems = result;
        this.reviewListComponentWrapper.populateDataList(this.buyerOrderItems);
        this.resetCollapseFlags();
      });
  }

  private resetCollapseFlags() {
    for (let i = 0; i < this.buyerOrderItems.length; i++) {
      this.buyerOrderItems[i].collapsed = true;
    }
  }

}
