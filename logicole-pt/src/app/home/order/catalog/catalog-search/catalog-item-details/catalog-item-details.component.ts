import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {DomSanitizer} from '@angular/platform-browser';
import {BuyerService} from '../../../../organization/organization-role-services-management/buyer/services/buyer.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';
import {RouteConstants} from '@lc-constants/*';
import {LcAddNewListMessageBoxComponent} from 'app/home/order/components/lc-add-new-list-message-box.component';
import {CatalogSearchService} from '../services/catalog-search.service';
import {ListService} from 'app/home/order/lists/services/list.service';
import {CartService} from 'app/home/order/cart/services/cart.service';
import {Item} from 'app/home/catalog/models/item.model';
import {ItemService} from 'app/home/catalog/item-management/services/item.service';
import {CatalogPurchase} from '../../../models/catalog-purchase.model';


@Component({
  selector: 'lc-catalog-item-details',
  templateUrl: './catalog-item-details.component.html'
})
export class CatalogItemDetailsComponent implements OnInit, OnDestroy {

  @Input() public application: string = '';
  @Input() public display: boolean;
  public productImagePath: string = '/assets/images/imageNotAvailable.jpg';
  public addingItemToCart: boolean = false;
  public images: Array<any> = [];
  public loadingImages: boolean = false;
  public itemDetail: Item = new Item();
  public minOrderQuantity: number = 1;
  public maxOrderQuantity: number = 99999;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcAddNewListMessageBoxComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
              private buyerService: BuyerService,
              private notificationService: NotificationService,
              private domSanitizer: DomSanitizer,
              public catalogSearchService: CatalogSearchService,
              private fileManagerService: FileManagerService,
              private logger: LoggerService,
              public listService: ListService,
              public itemService: ItemService,
              public cartService: CartService,
              private utilService: UtilService) {
    window.scroll(0, 0);
  }

  public ngOnInit() {
    this.loadImages();
    this.getWishLists();
    this.itemDetail = this.catalogSearchService.selectedCatalogItem;
  }


  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public createList() {
    this.messageBox.messageBoxOpen();
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }


  public addToCart() {
    this.addingItemToCart = true;
    if ( this.application !== 'AM') {
      this.cartService.addNewItemToCart(this.catalogSearchService.selectedSourcing.catalog, this.catalogSearchService.selectedSourcing.orderQuantity)
        .pipe(
          finalize(() => {
            this.addingItemToCart = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.notificationService.successMsg(this.catalogSearchService.selectedCatalogItem.shortItemDescription +
            ' has been added to the cart', 'Cart Update');
        });
    } else {
      this.cartService.addNewItemToCartForAssemblage(this.catalogSearchService.selectedSourcing.catalog, this.catalogSearchService.selectedSourcing.assemblageRef.id, this.catalogSearchService.selectedSourcing.orderQuantity)
        .pipe(finalize(() => {
            this.addingItemToCart = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          if (result) {
            this.notificationService.successMsg(this.catalogSearchService.selectedCatalogItem.shortItemDescription +
              ' has been added to the Assemblage Management cart', 'Assemblage Management Cart Update');
          }
        });
    }
  }


  private getWishLists() {
    this.listService.getWishLists().subscribe();
  }

  public loadImages() {
    if (this.itemDetail.productImages !== undefined && this.itemDetail.productImages !== null &&
        this.itemDetail.productImages.length > 0) {
      this.images = [];
      this.loadingImages = true;
      for (let i = 0; i < this.itemDetail.productImages.length; i++) {
        if (this.itemDetail.productImages[i] &&
          this.itemDetail.productImages[i] !== '/assets/images/imageNotAvailable.jpg') {
          const fileId = this.itemDetail.productImages[i];
          this.fileManagerService.download(fileId)
            .pipe(takeUntil(this.destroy$))
            .subscribe(data => {
            const file = new Blob([data], {type: 'image/jpeg'});
            const fileURL = URL.createObjectURL(file);
            this.images.push(this.domSanitizer.bypassSecurityTrustUrl(fileURL));
            },
            error => this.logger.debug(`Error retrieving catalog item images: ${error}`)
          );
        } else if (this.itemDetail.productImages[i]) {
          this.images.push('/assets/images/imageNotAvailable.jpg');
        }
      }
      this.loadingImages = false;

    } else {
      this.images.push('/assets/images/imageNotAvailable.jpg');
    }
  }

  public pickCatalogRecord(selection: CatalogPurchase) {
    if (!this.utilService.isNullOrUndefined(selection)) {
      this.catalogSearchService.selectedSourcing = selection;
    }else {
      this.catalogSearchService.selectedSourcing = new CatalogPurchase();
    }
  }

  public productLinkOptionsClicked(data: any) {
  }

  public addItemToCustomerCatalog() {
    this.stateNavigationService.navigateTo(RouteConstants.ADD_ITEM_TO_CUSTOMER_CATALOG);
  }
}
