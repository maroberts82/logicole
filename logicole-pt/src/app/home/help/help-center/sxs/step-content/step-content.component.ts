import {Component, ElementRef, Input, OnDestroy, ViewChild} from '@angular/core';
import {SxsService} from '../sxs.service';
import {Step} from '../models/step.model';
import {ViewPortContent} from '../../../view-port/view-port-content';
import {ViewPortComponent} from '../../../view-port/view-port.component';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-step-content',
  templateUrl: './step-content.component.html',
  styleUrls: ['./step-content.component.scss']
})
export class StepContentComponent implements ViewPortContent, OnDestroy {

  public percentZoom: number;
  public step: Step;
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

  constructor(private sxsService: SxsService) {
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
  set currentStep(step: Step) {
    this.step = step;
    this.use1 = !this.use1;

    if (this.step && this.step.imageBase64 && (this.step.imageBase64.length > 1)) {
      this.setImgSrc(step, this.use1);
    }
  }

  private setImgSrc(step: Step, myUse1: boolean) {
    if (myUse1) {
      this.imageURI1 = (step) ? this.step.imageBase64 : '';
      this.altText1 = (step) ? this.step.imageAltTxt : 'NO ALT TEXT';
      this.sxsService.hideZoomControl = (!this.imageURI1 || (this.imageURI1.length <= 'data:image/png;base64,'.length));
    } else {
      this.imageURI2 = (step) ? this.step.imageBase64 : '';
      this.altText2 = (step) ? this.step.imageAltTxt : 'NO ALT TEXT';
      this.sxsService.hideZoomControl = (!this.imageURI2 || (this.imageURI2.length <= 'data:image/png;base64,'.length));
    }

    if (step) {
      if (!step.imageW || !step.imageHt) {
        this.sxsService.captureImageDimensions(step);
      } else {
        this.viewPort.setContentWH(step.imageW, step.imageHt);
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
      this.sxsService.setZoom(this.percentZoom);
    }
  }

}
