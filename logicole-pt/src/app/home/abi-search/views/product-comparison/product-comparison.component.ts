import {Component, OnDestroy, OnInit} from '@angular/core';
import {CarouselConfig} from 'ngx-bootstrap/carousel';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {DomSanitizer} from '@angular/platform-browser';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {FileManagerService} from '../../../../services/file-manager.service';
import {AbiProductComparison} from '../../models/abi-product-comparison';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-product-comparison',
  templateUrl: './product-comparison.component.html',
  providers: [{provide: CarouselConfig, useValue: {interval: 0, noPause: true, showIndicators: true}}]
})
export class ProductComparisonComponent implements OnInit, OnDestroy {

  private conversions: { dbValue: string, uiValue: string }[] = [
    {'dbValue': 'longItemDescription', 'uiValue': 'Item Description'},
    {'dbValue': 'enterpriseProductIdentifier', 'uiValue': 'Enterprise Product Identifier'},
    {'dbValue': 'manufacturer', 'uiValue': 'Manufacturer'},
    {'dbValue': 'manufacturerCatalogNumber', 'uiValue': 'Catalog Number'},
    {'dbValue': 'ndc', 'uiValue': 'NDC'},
    {'dbValue': 'commonModel', 'uiValue': 'Common Model'},
    {'dbValue': 'packagingDescription', 'uiValue': 'Packaging Description'},
    {'dbValue': 'productNoun', 'uiValue': 'Product'},
    {'dbValue': 'productType', 'uiValue': 'Product Type'},
    {'dbValue': 'deviceClassText', 'uiValue': 'Device Class'},
    {'dbValue': 'deviceText', 'uiValue': 'Device'},
    {'dbValue': 'productComposition', 'uiValue': 'Product Composition'},
    {'dbValue': 'trademarkBrandnames', 'uiValue': 'Trademark/Brand Names'},
    {'dbValue': 'brandGeneric', 'uiValue': 'Brand Type'},
    {'dbValue': 'deaCode', 'uiValue': 'DEA Code'},
    {'dbValue': 'drugCategory', 'uiValue': 'Label Type'},
    {'dbValue': 'storageType', 'uiValue': 'Storage Type'},
    {'dbValue': 'sizeShape', 'uiValue': 'Size/Shape'},
    {'dbValue': 'productProperties', 'uiValue': 'Properties'},
    {'dbValue': 'locations', 'uiValue': 'Locations'},
    {'dbValue': 'miscellaneous', 'uiValue': 'Additional Information'},
    {'dbValue': 'age', 'uiValue': 'Age'},
    {'dbValue': 'gender', 'uiValue': 'Gender'},
    {'dbValue': 'color', 'uiValue': 'Color'},
    {'dbValue': 'flavor', 'uiValue': 'Flavor'},
    {'dbValue': 'fragrance', 'uiValue': 'Fragrance'},
    {'dbValue': 'disposableReusable', 'uiValue': 'Disposable'},
    {'dbValue': 'diameter', 'uiValue': 'Diameter'},
    {'dbValue': 'volume', 'uiValue': 'Volume'},
    {'dbValue': 'weight', 'uiValue': 'Weight'},
    {'dbValue': 'lengthWidthHeight', 'uiValue': 'Dimensions'},
    {'dbValue': 'lengthWidthHeight2', 'uiValue': 'Secondary Dimensions'},
    {'dbValue': 'sterileNonsterile', 'uiValue': 'Sterility'},
    {'dbValue': 'hazardCode', 'uiValue': 'Hazard'},
    {'dbValue': 'latexCode', 'uiValue': 'Latex'}
  ];
  public productList = [];
  public keysToShow: Array<any> = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private abiProductSelectionService: AbiProductSelectionService, private domSanitizer: DomSanitizer,
              private fileManagerService: FileManagerService, private logger: LoggerService,
              private stateNavService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.productList = this.abiProductSelectionService.products.map(product => new AbiProductComparison(product));
    this.productList.forEach(product => this.setProductImages(product));
    this.prepareFieldKeys();
  }

  public prepareFieldKeys(): void {
    this.keysToShow = [];
    for (const key in this.productList[0]) {
      if (this.productList[0].hasOwnProperty(key) && key !== 'productImages' && key !== 'imageList') {
        if (this.productList.length === 2) {
          const product1Value = this.productList[0][key];
          const product2Value = this.productList[1][key];
          if (product1Value || product2Value) {
            this.keysToShow.push(key);
          }
        } else if (this.productList.length === 3) {
          const product1Value = this.productList[0][key];
          const product2Value = this.productList[1][key];
          const product3Value = this.productList[2][key];
          if (product1Value || product2Value || product3Value) {
            this.keysToShow.push(key);
          }
        }
      }
    }
  }

  public convertKeyToLabel(key: string): string {
    let returnString = '';
    for (let i = 0; i < this.conversions.length; i++) {
      if (key === this.conversions[i].dbValue) {
        returnString = this.conversions[i].uiValue;
        break;
      }
    }
    return returnString;
  }

  public beautifyValue(value: any): any {
    let returnString: any = '';
    if (typeof value === 'string') {
      returnString = value;
    } else if (typeof value === 'number') {
      returnString = value;
    } else if (value instanceof Array) {
      // we only deal with arrays of string
      returnString = value.toString();
    }
    return returnString;
  }

  public setProductImages(imageObj: any): void {
    imageObj.imageList = [];
    if (imageObj.productImages !== null && imageObj.productImages.length > 0 ) {
      for (let i = 0; i < imageObj.productImages.length; i++) {
        if (imageObj.productImages[i] && imageObj.productImages[i] !== '/assets/images/imageNotAvailable.jpg') {
          const fileId: string = this.fileManagerService.retrieveFileId(imageObj.productImages[i]);
          this.fileManagerService.download(fileId).pipe(takeUntil(this.destroy$)).subscribe(data => {
              const file = new Blob([data], {type: 'application/pdf'});
              const fileURL = URL.createObjectURL(file);
              imageObj.imageList.push(this.domSanitizer.bypassSecurityTrustResourceUrl(fileURL));
            },
            error => {
              this.logger.debug(`Error retrieving product images: ${error}`);
              imageObj.imageList.push('/assets/images/imageNotAvailable.jpg');
            });
        } else {
          imageObj.imageList.push('/assets/images/imageNotAvailable.jpg');
        }
      }
    } else {
      imageObj.imageList.push('/assets/images/imageNotAvailable.jpg');
     }
  }

  public goToPreviousState(): void {
    this.stateNavService.back();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}

