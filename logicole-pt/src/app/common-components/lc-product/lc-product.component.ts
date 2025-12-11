import {Component, OnInit, Input, Output, EventEmitter, OnDestroy} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {FileManagerService} from '../../services/file-manager.service';
import {DomSanitizer} from '@angular/platform-browser';
import {ProductDocument, ProductIdentifier} from '@lc-app-models';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {UtilService} from '../../services/util.service';
import {Item} from '../../home/catalog/models/item.model';

@Component({
  selector: 'lc-product',
  templateUrl: './lc-product.component.html'
})
export class LcProductComponent implements OnInit, OnDestroy {
  @Input() public product: Item;
  @Input() public isShowingLinks: boolean;
  @Output() public productLinkClicked: EventEmitter<string> = new EventEmitter<string>();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public productImagePath: string = '/assets/images/imageNotAvailable.jpg';
  public images: Array<any> = [];
  public loadingImages: boolean = false;
  public showFullDeviceHierarchy: boolean = false;
  public showFullUnspscHierarchy: boolean = false;

  constructor(private logger: LoggerService, private fileManagerService: FileManagerService,
              private domSanitizer: DomSanitizer, private utilService: UtilService) { }

  public ngOnInit() {
    this.loadImages();
  }

  public loadImages() {
    if (this.product.productImages !== undefined &&
        this.product.productImages !== null &&
        this.product.productImages.length > 0) {
      this.images = [];
      this.loadingImages = true;
      for (let i = 0; i < this.product.productImages.length; i++) {
        if (this.product.productImages[i] && this.product.productImages[i] !== '/assets/images/imageNotAvailable.jpg') {
          const fileId = this.product.productImages[i];
          this.fileManagerService.download(fileId)
            .pipe(takeUntil(this.destroy$))
            .subscribe(data => {
                const file = new Blob([data], {type: 'image/jpeg'});
                const fileURL = URL.createObjectURL(file);
                this.images.push(this.domSanitizer.bypassSecurityTrustUrl(fileURL));
              },
              error => this.logger.debug(`Error retrieving offer images: ${error}`)
            );
        } else if (this.product.productImages[i]) {
          this.images.push('/assets/images/imageNotAvailable.jpg');
        }
      }
      this.loadingImages = false;

    } else {
      this.images.push('/assets/images/imageNotAvailable.jpg');
    }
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

  public linkClicked(area: string): void {
    this.productLinkClicked.emit(area);
  }

  public trackByString(index: number, value: string): string {
    return value;
  }

  public trackByProductIdentifier(index: number, identifier: ProductIdentifier): string {
    return identifier.identifier;
  }

  public trackByProductDocument(index: number, document: ProductDocument): string {
    return document.fileName;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
