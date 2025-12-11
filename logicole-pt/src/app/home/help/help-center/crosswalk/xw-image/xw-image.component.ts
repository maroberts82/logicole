import {Component, ElementRef, Input, OnDestroy, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ViewPortComponent} from '../../../view-port/view-port.component';
import {ViewPortContent} from '../../../view-port/view-port-content';
import {XwImage} from '../models/xw-image.model';
import {CrosswalkService} from '../crosswalk.service';

@Component({
  selector: 'lc-xw-image',
  templateUrl: './xw-image.component.html',
  styleUrls: ['./xw-image.component.scss']
})
export class XwImageComponent implements ViewPortContent, OnDestroy {
  public percentZoom: number;
  public xwImage: XwImage;
  public use1: boolean = false;

  public imageURI1: string;
  public altText1: string;
  public ht1: number;
  public top1: number;
  public left1: number;

  public imageURI2: string;
  public altText2: string;
  public ht2: number;
  public top2: number;
  public left2: number;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('img1') private img1Elem: ElementRef;
  @ViewChild('img2') private img2Elem: ElementRef;

  public viewPort: ViewPortComponent;

  constructor(private crosswalkService: CrosswalkService) {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set left(left: number) {
    if (this.use1) {
      this.left1 = left;
    } else {
      this.left2 = left;
    }
  }

  @Input()
  set top(top: number) {
    if (this.use1) {
      this.top1 = top;
    } else {
      this.top2 = top;
    }
  }

  @Input()
  set ht(ht: number) {
    if (this.use1) {
      this.ht1 = ht;
    } else {
      this.ht2 = ht;
    }
  }

  @Input()
  set currentXwImage(xwImage: XwImage) {
    this.xwImage = xwImage;
    this.use1 = !this.use1;

    if (this.xwImage && this.xwImage.imageBase64 && (this.xwImage.imageBase64.length > 1)) {
      this.setImgSrc(xwImage, this.use1);
    }
  }

  private setImgSrc(xwImage: XwImage, myUse1: boolean) {
    if (myUse1) {
      this.imageURI1 = (xwImage) ? this.xwImage.imageBase64 : '';
      this.altText1 = (xwImage) ? this.xwImage.imageAltTxt : 'NO ALT TEXT';
      this.crosswalkService.hideZoomControl = (!this.imageURI1 || (this.imageURI1.length <= 'data:image/png;base64,'.length));
    } else {
      this.imageURI2 = (xwImage) ? this.xwImage.imageBase64 : '';
      this.altText2 = (xwImage) ? this.xwImage.imageAltTxt : 'NO ALT TEXT';
      this.crosswalkService.hideZoomControl = (!this.imageURI2 || (this.imageURI2.length <= 'data:image/png;base64,'.length));
    }

    if (xwImage) {
      if (!xwImage.imageW || !xwImage.imageHt) {
        this.crosswalkService.captureImageDimensions(xwImage);
      } else {
        this.viewPort.setContentWH(xwImage.imageW, xwImage.imageHt);
      }
    }
  }

  public registerViewPort(vp: ViewPortComponent) {
    this.viewPort = vp;
  }

  public setViewPortParams(data) {
    this.left = data.left;
    this.top = data.top;
    this.ht = data.ht;

    if (this.percentZoom !== data.percentZoom) {
      this.percentZoom = data.percentZoom;
      this.crosswalkService.setZoom(this.percentZoom);
    }
  }

}
