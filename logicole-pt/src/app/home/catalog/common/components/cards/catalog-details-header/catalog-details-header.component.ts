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
import {LoginService, NotificationService} from '@lc-services/*';
import {Catalog} from '../../../../models/catalog.model';
import {CatalogService} from '../../../../catalog-management/services/catalog.service';
import {CatalogItem} from '../../../../models/catalog-item.model';
import {CurrentUserProfile} from '@lc-app-models';
import {CatalogSummary} from '../../../../catalog-management/models/catalog-summary.model';

@Component({
  selector: 'lc-catalog-details-header',
  templateUrl: './catalog-details-header.component.html',
  styles: []
})
export class CatalogDetailsHeaderComponent implements OnInit, OnDestroy, OnChanges, AfterContentChecked {
  @Input() public catalogItemRecord: CatalogItem;
  @Input() public isReadOnly: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public loadingImages: boolean = false;
  public images: Array<any> = [];
  public showFullUnspscHierarchy: boolean = false;
  public catalogItemCopy: CatalogItem = new CatalogItem();
  public noImagePath: string = '/assets/images/imageNotAvailable.jpg';
  public labels: any = {};
  public defaultImages: Array<string> = [];
  public source: string;
  public ABI: string = 'ABI';
  public MMC: string = 'MMC';
  public ITEM: string = 'ITEM';
  public CATALOG: string = 'CATALOG';
  public isLoadImage: boolean = true;
  public headerTitle:string ="Catalog Summary";

  constructor(public catalogService: CatalogService,
              public itemService: ItemService,
              public utilService: UtilService,
              private itemSecondaryAbiSearchService: ItemSecondaryAbiSearchService,
              private navigationService: StateNavigationService,
              private fileManagerService: FileManagerService,
              private notificationService: NotificationService,
              private logger: LoggerService,
              private domSanitizer: DomSanitizer) {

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
    longItemDescription: 'Long Item Description',
    additionalCatalogItemIdentifiers: 'Previous Catalog Item Identifiers',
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
    if (changes['catalogItemRecord']) {
      const change = changes['catalogItemRecord'];
      if (change) {
        this.catalogItemCopy = this.utilService.deepCopy(this.catalogItemRecord);
        this.loadSource();
        this.loadImages();
      }
    }
    this.headerTitle = "Catalog Summary - " + this.catalogItemCopy.catalogItemIdentifier
  }

  public ngAfterContentChecked(): void {

    if (!this.utilService.isNullOrUndefined(this.catalogItemRecord) && this.catalogItemCopy?.item?.id !== this.catalogItemRecord?.item?.id) {
      this.catalogItemCopy = this.utilService.deepCopy(this.catalogItemRecord);
      this.loadSource();
      this.loadImages();
    }
  }

  public loadImages() {
   if (!this.loadingImages) {
     this.loadingImages = true;
     this.images = [];
     if (!this.utilService.isArrayNullOrEmpty(this.catalogItemCopy.item.productImages)) {
       for (let i = 0; i < this.catalogItemCopy.item.productImages.length; i++) {
         if (this.catalogItemCopy.item.productImages[i] && !this.defaultImages.includes(this.catalogItemCopy.item.productImages[i])) {
           const fileId: string = this.catalogItemCopy.item.productImages[i];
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
         } else if (this.catalogItemCopy.item.productImages[i]) {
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
    this.catalogService.allCatalogSearchSummaries = [];
    this.getResults(option).pipe(
      finalize(() => {
        this.catalogService.isSearchFromNavigation = true;
        this.navigationService.navigateTo(RouteConstants.CUSTOMER_ITEM_SOURCING_SEARCH);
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
      this.catalogService.searchInput = this.catalogItemCopy.item.unspscCommodity;
      return this.catalogService.getCatalogCommodityResults(this.catalogItemCopy.item.unspscCommodity);
    } else if (option === 'productGroup') {
      this.catalogService.searchInput = this.catalogItemCopy.item.productGroup;
      return this.catalogService.getCatalogProductGroupResults(this.catalogItemCopy.item.productGroup);
    } else if (option === 'productSubstituteGroup') {
      this.catalogService.searchInput = this.catalogItemCopy.item.productSubstituteGroup;
      return this.catalogService.getCatalogProductSubstituteGroupResults(this.catalogItemCopy.item.productSubstituteGroup);
    }

  }

  private processSearchResponse(response) {
    const catalogSummaries = response;
    this.catalogService.allCatalogSearchSummaries = [];
    for (let i = 0; i < catalogSummaries.length; i++) {
        this.catalogService.allCatalogSearchSummaries[i] = new CatalogSummary(catalogSummaries[i]);
    }
  }

  private loadSource(){
    if (this.catalogItemCopy.item.catalogSource === this.ABI) {
      this.source = 'ABi';
    } else if (this.catalogItemCopy.item.catalogSource === this.MMC){
      this.source = 'Medical Master Catalog';
    } else if (this.catalogItemCopy.item.catalogSource === this.ITEM){
      this.source = 'Enterprise Item';
    } else if (this.catalogItemCopy.item.catalogSource === this.CATALOG){
      this.source = 'Local Catalog';
    } else {
      this.source = null;
    }
  }

}
