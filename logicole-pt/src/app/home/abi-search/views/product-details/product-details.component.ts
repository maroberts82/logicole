import {Component, OnDestroy, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {PageChangedEvent} from 'ngx-bootstrap/pagination';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {AbiSecondarySearchService} from '../../services/abi-secondary-search.service';
import {FileManagerService} from '../../../../services/file-manager.service';
import {DomSanitizer} from '@angular/platform-browser';
import {Product} from '@lc-app-models';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-product-details',
  templateUrl: './product-details.component.html'
})
export class ProductDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public aggregations: any;
  public abiProductDetail: Product = new Product();
  public noImagePath: string = '/assets/images/imageNotAvailable.jpg';
  public images: Array<any> = [];
  public loadingImages: boolean = false;
  public abiProductList = [];
  public paginationProducts = [];
  public page: number;
  public currentPage: number;
  public showFullUnspscHierarchy: boolean = false;
  public showFullDeviceHierarchy: boolean = false;
  public searchInput: string = '';
  public showBackToAbiSearchButton: boolean;

  constructor(private abiProductSelectionService: AbiProductSelectionService,
              private abiSecondarySearchService: AbiSecondarySearchService, private fileManagerService: FileManagerService,
              private logger: LoggerService, private navigationService: StateNavigationService,
              private domSanitizer: DomSanitizer) {
  }

  public ngOnInit() {
    this.abiProductList = this.abiProductSelectionService.products;
    this.paginationProducts = this.abiProductSelectionService.paginationProducts;
    this.currentPage = this.abiProductSelectionService.pageNumber;
    this.abiProductDetail = this.abiProductList[0];
    this.showBackToAbiSearchButton = !this.navigationService.isPreviousState(RouteConstants.ABI_SEARCH.name);
    this.loadImages();
  }

  public loadImages() {
    if (this.abiProductDetail.productImages !== undefined &&
      this.abiProductDetail.productImages !== null &&
      this.abiProductDetail.productImages.length > 0) {
      this.images = [];
      this.loadingImages = true;
      for (let i = 0; i < this.abiProductDetail.productImages.length; i++) {
        if (this.abiProductDetail.productImages[i] && this.abiProductDetail.productImages[i] !== this.noImagePath) {
          const fileId: string = this.abiProductDetail.productImages[i];
          this.fileManagerService.download(fileId).pipe(takeUntil(this.destroy$)).subscribe(data => {
              const file = new Blob([data], {type: 'image/jpeg'});
              const fileURL = URL.createObjectURL(file);
              this.images.push(this.domSanitizer.bypassSecurityTrustUrl(fileURL));
            },
            error => {
              this.logger.debug(`Error retrieving offer images: ${error}`);
              this.images.push(this.noImagePath);
            }
          );
        } else if (this.abiProductDetail.productImages[i]) {
          this.images.push(this.noImagePath);
        }
      }
      this.loadingImages = false;
    } else {
      this.images.push(this.noImagePath);
    }
  }

  public getSecondaryAbiSearchSResults(fields: Array<string>, abiProduct: Product): void {
    this.abiSecondarySearchService.abiProduct = abiProduct;
    this.abiSecondarySearchService.fields = fields;
    this.navigationService.navigateToState(RouteConstants.ABI_SEARCH);
  }

  public getAbiRelatedProducts(abiProduct): void {
    this.abiProductSelectionService.products = [abiProduct];
    this.abiProductSelectionService.pageNumber = this.page;
    this.navigationService.navigateToState(RouteConstants.ABI_RELATED_PRODUCTS);
  }

  public getAbiEquivlentProducts(abiProduct): void {
    this.abiProductSelectionService.products = [abiProduct];
    this.abiProductSelectionService.pageNumber = this.page;
    this.navigationService.navigateToState(RouteConstants.ABI_EQUIVALENT_PRODUCTS);
  }

  public getAbiRelatedSiteRecords(abiProduct): void {
    this.abiProductSelectionService.products = [abiProduct];
    this.abiProductSelectionService.pageNumber = this.page;
    this.navigationService.navigateToState(RouteConstants.ABI_RELATED_SITE_RECORDS);
  }

  public getAbiSiteEquipmentRecords(abiProduct): void {
    this.abiProductSelectionService.products = [abiProduct];
    this.abiProductSelectionService.pageNumber = this.page;
    this.navigationService.navigateToState(RouteConstants.ABI_SITE_EQUIPMENT);
  }

  public getAbiPreferredProduct(abiProduct): void {
    this.abiProductSelectionService.products = [abiProduct];
    this.navigationService.navigateToState(RouteConstants.ABI_PREFERRED_PRODUCT);
  }

  public downloadAndDisplayPdfInNewTab(documentURL: any): void {
    if (documentURL) {
      const fileId = this.fileManagerService.retrieveFileId(documentURL);

      this.fileManagerService.download(fileId)
        .pipe(takeUntil(this.destroy$))
        .subscribe((data) => {
          const file = new Blob([data], {type: 'application/pdf'});
          const fileURL = URL.createObjectURL(file);

          window.open((fileURL));

        }, error => this.logger.debug(`Error retrieving product images: ${error}`));
    }
  }

  public pageChanged(event: PageChangedEvent): void {
    this.abiProductDetail = this.paginationProducts[event.page - 1];
    this.page = event.page;
    this.loadImages();
  }

  public goToPreviousState(): void {
    this.navigationService.back();
  }

  public goToAbiSearch(): void {
    this.navigationService.navigateToState(RouteConstants.ABI_SEARCH);
  }

  public productLinkOptionsClicked(option: any) {
    if (option === 'productGroup') {
      this.getAbiRelatedProducts(this.abiProductDetail);
    } else if (option === 'productSubstituteGroup') {
      this.getAbiEquivlentProducts(this.abiProductDetail);
    } else if (option === 'mmcPreferredProductIdentifier') {
      this.getAbiPreferredProduct(this.abiProductDetail);
    } else if (option === 'mmcProductIdentifiers') {
      this.getAbiRelatedSiteRecords(this.abiProductDetail);
    } else if (option === 'equipmentCount') {
      this.getAbiSiteEquipmentRecords(this.abiProductDetail);
    } else if (option === 'productNoun') {
      this.getSecondaryAbiSearchSResults(['productNoun', 'productType'], this.abiProductDetail);
    } else if (option === 'deviceText') {
      this.getSecondaryAbiSearchSResults(['deviceClassText', 'deviceText'], this.abiProductDetail);
    } else if (option === 'unspscCommodity') {
      this.getSecondaryAbiSearchSResults(['unspscSegment', 'unspscFamily', 'unspscClass', 'unspscCommodity'], this.abiProductDetail);
    }
  }
  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
