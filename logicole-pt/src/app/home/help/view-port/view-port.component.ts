import {AfterViewInit, Component, ComponentFactoryResolver, ElementRef, Input, OnDestroy, ViewChild} from '@angular/core';
import {fromEvent, Subject} from 'rxjs';
import {Zoom} from '../zoom-control/zoom.model';
import {VpContentDirective} from './vp-content.directive';
import {ViewPortContent} from './view-port-content';
import {LoggerService} from '@lc-logger-service';
import {takeUntil} from 'rxjs/operators';
import {DragData} from './drag-data';
import {IViewPort} from './iview-port';

@Component({
  selector: 'lc-view-port',
  templateUrl: './view-port.component.html',
  styleUrls: ['./view-port.component.scss']
})
export class ViewPortComponent implements IViewPort, AfterViewInit, OnDestroy {

  public viewPortHt: number;
  public viewPortW: number;
  public viewPortContent: ViewPortContent;
  public _margin: number;

  private contentW: number;
  private contentHt: number;
  private contentTop: number;
  private contentLeft: number;
  private contentScale: number;
  private minScale: number;
  private _maxScale: number = 3;
  private fitScale: number;
  private isFit: boolean;
  private dimensionsInitialized: boolean = false;
  private dragData: DragData;
  private zoomModel: Zoom = new Zoom();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild(VpContentDirective, {static: true})
  private contentDir: VpContentDirective;

  @ViewChild('viewPortHitArea', {static: true})
  private viewPortHitArea: ElementRef;

  constructor(private logger: LoggerService,
              private componentFactoryResolver: ComponentFactoryResolver) {
  }

  public ngAfterViewInit() {
    fromEvent(this.viewPortHitArea.nativeElement, 'mousemove').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.mouseMoved(val as MouseEvent);
    });
    fromEvent(this.viewPortHitArea.nativeElement, 'mousedown').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.mouseDown(val as MouseEvent);
    });
    fromEvent(this.viewPortHitArea.nativeElement, 'mouseup').pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.mouseUp();
    });
    fromEvent(this.viewPortHitArea.nativeElement, 'mousewheel').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.mouseWheel(val);
    });
    fromEvent(this.viewPortHitArea.nativeElement, 'mouseleave').pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.mouseLeave();
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();  }

  @Input()
  set margin(m: number) {
    this._margin = m;
    this.initDimensions();
  }

  @Input()
  set height(ht: number) {
    if (!this.dimensionsInitialized) {
      this.viewPortHt = ht;
      this.initDimensions();
    } else {
      ht -= 2 * this._margin;
      const oldHt = this.viewPortHt;
      this.viewPortHt = ht;
      if (this.viewPortHt !== oldHt) {
        this.viewPortResized(!!(this.viewPortHt < oldHt));
      }
    }
  }

  @Input()
  set width(w: number) {
    if (!this.dimensionsInitialized) {
      this.viewPortW = w;
      this.initDimensions();
    } else {
      w -= 2 * this._margin;
      const oldW = this.viewPortW;
      this.viewPortW = w;
      if (this.viewPortW !== oldW) {
        this.viewPortResized(!!(this.viewPortW < oldW));
      }
    }
  }

  private initDimensions() {
    if (this.viewPortHt && this.viewPortW && this._margin) {
      this.viewPortHt -= 2 * this._margin;
      this.viewPortW -= 2 * this._margin;
      this.dimensionsInitialized = true;
    }
  }

  @Input()
  set maxScale(s: number) {
    this._maxScale = s;
  }

  @Input()
  set zoom(z: number) {
    if (!isNaN(z)) {
      this.setZoomPercent(z);
    }
  }

  public setZoomPercent(val: number) {
    const scale = this.zoomModel.getScale(val);
    this.calculateBounds(scale, this.viewPortW / 2, this.viewPortHt / 2);
  }

  public loadComponent(comp) {
    const componentFactory = this.componentFactoryResolver.resolveComponentFactory(comp);
    const viewContainerRef = this.contentDir.viewContainerRef;

    viewContainerRef.clear();

    const componentRef = viewContainerRef.createComponent(componentFactory);
    this.viewPortContent = <ViewPortContent>componentRef.instance;
    this.viewPortContent.registerViewPort(this);
  }

  public setContentWH(w: number, ht: number) {
    this.contentW = w;
    this.contentHt = ht;
    this.zoomToFit();
  }

  private mouseMoved(e: MouseEvent) {
    if (this.dragData) {
      const deltaX = e.clientX - this.dragData.fromX;
      const deltaY = e.clientY - this.dragData.fromY;
      this.dragData.fromX = e.clientX;
      this.dragData.fromY = e.clientY;
      this.shiftImage(deltaX, deltaY);
    }
  }

  private mouseUp() {
    if (this.dragData) {
      this.dragData = null;
    }
  }

  private mouseDown(e: MouseEvent) {
    e.preventDefault();
    this.dragData = ({fromX: e.clientX, fromY: e.clientY});
  }

  private mouseWheel(e) {
    e.preventDefault();
    const val = this.zoomModel.getScalePercent(this.contentScale);
    const newVal = val + ((e.wheelDelta < 0) ? -5 : 5);
    const newScale = this.zoomModel.getScale(newVal);

    this.calculateBounds(newScale, e.offsetX, e.offsetY);
  }

  private mouseLeave() {
    // TODO Consider placing mouseup listener on the document body instead.
    this.dragData = null;
  }

  private viewPortResized(smaller: boolean) {
    // When the container is resized, zoom the diagram to fit the area *unless*
    // the user has zoomed in on a portion of the diagram.
    if (this.isFit) {
      this.zoomToFit();
    } else if (!smaller) {
      this.checkFit();
      this.computeMinScale();
    } else {
      this.computeMinScale();
    }
  }

  private computeMinScale() {
    const minScaleW = this.viewPortW / this.contentW;
    const minScaleHt = this.viewPortHt / this.contentHt;
    this.minScale = (minScaleW < minScaleHt) ? minScaleW : minScaleHt;
    this.zoomModel.setMinMaxScale(this.minScale, this._maxScale);
    this.checkAndSetBounds();
  }

  private checkFit() {
    this.isFit = (((this.contentScale * this.contentW) <= this.viewPortW) && ((this.contentScale * this.contentHt) <= this.viewPortHt));
  }

  private zoomToFit() {
    const wScale = this.viewPortW / this.contentW;
    const htScale = this.viewPortHt / this.contentHt;
    this.fitScale = (wScale < htScale) ? wScale : htScale;
    this.minScale = this.fitScale;
    this.isFit = true;

    // We have defined 0 on the slider to correspond to the size
    // that causes the diagram to fit in available space.
    this.zoomModel.setMinMaxScale(this.minScale, this._maxScale);
    this.contentScale = this.fitScale;

    this.calculateBounds(this.fitScale, 0, 0);
  }

  private calculateBounds(newScale: number, offsetX: number, offsetY: number) {
    newScale = (newScale > this._maxScale) ? this._maxScale : newScale;
    newScale = (newScale < this.minScale) ? this.minScale : newScale;

    const sc1 = this.contentScale;
    const sc2 = newScale;

    this.contentLeft = (sc2 / sc1) * (this.contentLeft + offsetX * (sc1 / sc2 - 1));
    this.contentTop = (sc2 / sc1) * (this.contentTop + offsetY * (sc1 / sc2 - 1));
    this.contentScale = newScale;
    if (this.contentScale > this.minScale) {
      this.isFit = false;
    }
    this.checkAndSetBounds();
  }

  private shiftImage(deltaX: number, deltaY: number) {
    this.contentLeft += deltaX;
    this.contentTop += deltaY;
    this.checkAndSetBounds();
  }

  private checkAndSetBounds() {
    this.checkBounds();
    this.setBounds();
  }

  private checkBounds() {
    const bottom = this.contentTop + this.contentScale * this.contentHt;
    const right = this.contentLeft + this.contentScale * this.contentW;

    if (this.contentScale * this.contentHt > this.viewPortHt) {
      if (bottom < this.viewPortHt) {
        // adjust top so that bottom is flush.
        this.contentTop = this.viewPortHt - this.contentScale * this.contentHt;
      }
      if (this.contentTop > 0) {
        // adjust top so that it is flush.
        this.contentTop = 0;
      }
    } else {
      // TODO For usability we might not want to automatically center the content.
      this.contentTop = (this.viewPortHt - this.contentScale * this.contentHt) / 2;
    }

    if (this.contentScale * this.contentW > this.viewPortW) {
      if (right < this.viewPortW) {
        // adjust left so that right is flush.
        this.contentLeft = this.viewPortW - this.contentScale * this.contentW;
      }
      if (this.contentLeft > 0) {
        // adjust left so that it is flush.
        this.contentLeft = 0;
      }
    } else {
      // TODO For usability we might not want to automatically center the content.
      this.contentLeft = (this.viewPortW - this.contentScale * this.contentW) / 2;
    }
  }

  private setBounds() {
    const percentZoom = this.zoomModel.getScalePercent(this.contentScale);
    if (this.viewPortContent) {
      this.viewPortContent.setViewPortParams({scale: this.contentScale, percentZoom: percentZoom, ht: this.contentScale * this.contentHt, top: this.contentTop, left: this.contentLeft});
    }
  }

}
