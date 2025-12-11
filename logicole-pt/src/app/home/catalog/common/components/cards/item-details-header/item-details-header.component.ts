import {AfterContentChecked, AfterViewChecked, Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {ItemService} from '../../../../item-management/services/item.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Item} from '../../../../models/item.model';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {ItemSecondaryAbiSearchService} from '../../../../catalog-management/services/item-secondary-abi-search.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {FileManagerService} from '../../../../../../services/file-manager.service';
import {LoggerService} from '@lc-logger-service';
import {DomSanitizer} from '@angular/platform-browser';
import {Observable, Subject} from 'rxjs';
import {PermissionService} from '../../../../../../services/permission.service';
import {ItemSummary} from '../../../../item-management/models/item-summary.model';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-item-details-header',
  templateUrl: './item-details-header.component.html',
  styles: []
})
export class ItemDetailsHeaderComponent implements OnInit, OnDestroy, OnChanges, AfterContentChecked {
  @Input() public item: Item;
  @Input() public inputId: string;
  @Input() public isReadOnly: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public loadingImages: boolean = false;
  public images: Array<any> = [];
  public showFullUnspscHierarchy: boolean = false;
  public itemCopy: Item = new Item();
  public noImagePath: string = '/assets/images/imageNotAvailable.jpg';
  public labels: any = {};
  public defaultImages: Array<string> = [];
  public source: string;
  public ABI: string = 'ABI';
  public MMC: string = 'MMC';
  public ITEM: string = 'ITEM';
  public CATALOG: string = 'CATALOG';
  public isLoadImage: boolean = true;
  public headerTitle:string = "Item Summary"

  constructor(public itemService: ItemService,
              public utilService: UtilService,
              private itemSecondaryAbiSearchService: ItemSecondaryAbiSearchService,
              private navigationService: StateNavigationService,
              private fileManagerService: FileManagerService,
              private notificationService: NotificationService,
              private logger: LoggerService,
              private domSanitizer: DomSanitizer,
              private permissionService: PermissionService) {

    this.labels = {
    enterpriseProductIdentifier: 'Enterprise Product Identifier',
    enterpriseProductIdentifierType: 'Enterprise Product Identifier Type',
    productStatus: 'Product Status',
    manufacturer: 'Manufacturer',
    manufacturerCatalogNumber: 'Manufacturer Catalog Number',
    ndc: 'National Drug Code (NDC)',
    secondaryProductIdentifiers: 'Secondary Product Identifiers',
    productImages: 'Product Images',
    productUrl: 'Product Uniform Resource Locator (URL)',
    productNoun: 'Product Noun',
    unspscCode: 'UNSPSC',
    criticalItemCategory: 'Critical Item Category',
    commonModel: 'Common Model',
    deviceCode: 'Device Code',
    shortItemDescription: 'Short Item Description',
    longItemDescription: 'Long Item Description'
    };

    this.defaultImages = [
      this.noImagePath
    ];
  }

  public ngOnInit() {
    this.images = [];
    this.pushNoImage();
    window.scrollTo(0, 0);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes['item']) {
      const change = changes['item'];
      if (change) {
        this.itemCopy = this.utilService.deepCopy(this.item);
        this.loadSource();
        this.loadImages();
      }
    }
    this.headerTitle = "Item Summary - " + this.itemCopy.enterpriseProductIdentifier;
  }

  public ngAfterContentChecked(): void {

    if (!this.utilService.isNullOrUndefined(this.item.id) && this.itemCopy?.id !== this.item?.id) {
      this.itemCopy = this.utilService.deepCopy(this.item);
      this.loadSource();
      this.loadImages();
    }
  }

  public loadImages() {
   if (!this.loadingImages) {
     this.loadingImages = true;
     this.images = [];
     if (!this.utilService.isArrayNullOrEmpty(this.itemCopy.productImages)) {
       for (let i = 0; i < this.itemCopy.productImages.length; i++) {
         if (this.itemCopy.productImages[i] && !this.defaultImages.includes(this.itemCopy.productImages[i])) {
           const fileId: string = this.itemCopy.productImages[i];
           this.isLoadImage = false;
           this.fileManagerService.download(fileId).pipe(takeUntil(this.destroy$)).subscribe(data => {
               const file = new Blob([data], {type: 'image/jpeg'});
               const fileURL = URL.createObjectURL(file);
               this.images.push(this.domSanitizer.bypassSecurityTrustUrl(fileURL));
             },
             error => {
               this.logger.debug(`Error retrieving offer images: ${error}`);
               this.pushImage();
             }
           );
         } else if (this.itemCopy.productImages[i]) {
           this.pushImage();
         }
       }
     } else {
       this.pushNoImage();
     }
     this.loadingImages = false;
   }
    return this.images;
  }

  public pushImage(){
    this.images.push(this.noImagePath);
  }

  public pushNoImage(){
    this.images = [this.noImagePath];
  }

  public itemLinkOptionsClicked(option: any) {
    this.itemService.allItemSearchSummaries = [];
    this.getResults(option).pipe(
      finalize(() => {
        this.itemService.isSearchFromNavigation = true;
        this.navigationService.navigateTo(RouteConstants.ENTERPRISE_ITEM_SEARCH);
      }),
      takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        },
        error => {
          this.notificationService.warningMsg('Search Error');
        }
      );
  }

  public getResults(option: any): Observable<Array<any>>{
    if (option === 'unspscCommodity') {
      this.itemService.searchInput = this.itemCopy.unspscCommodity;
      return this.itemService.getItemCommodityResults(this.itemCopy.unspscCommodity);
    } else if (option === 'productGroup') {
      this.itemService.searchInput = this.itemCopy.productGroup;
      return this.itemService.getItemProductGroupResults(this.itemCopy.productGroup);
    } else if (option === 'productSubstituteGroup') {
      this.itemService.searchInput = this.itemCopy.productSubstituteGroup;
      return this.itemService.getItemProductSubstituteGroupResults(this.itemCopy.productSubstituteGroup);
    }

  }

  private processSearchResponse(response) {
    const itemSummaries = response;
    this.itemService.allItemSearchSummaries = [];
    for (let i = 0; i < itemSummaries.length; i++) {
      this.itemService.allItemSearchSummaries[i] = new ItemSummary(itemSummaries[i]);
    }
  }

  private loadSource(){
    if (this.itemCopy.catalogSource === this.ABI) {
      this.source = 'ABi';
    } else if (this.itemCopy.catalogSource === this.MMC){
      this.source = 'Medical Master Catalog';
    } else if (this.itemCopy.catalogSource === this.ITEM){
      this.source = 'Enterprise Item';
    } else if (this.itemCopy.catalogSource === this.CATALOG){
      this.source = 'Local Catalog';
    } else {
      this.source = null;
    }
  }

}
