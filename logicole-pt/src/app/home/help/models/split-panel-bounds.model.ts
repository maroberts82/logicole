import {fromEvent, Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {takeUntil} from 'rxjs/operators';
import {Directive, ElementRef, Input} from '@angular/core';

@Directive()
export class SplitPanelBounds  {
  public static ADJUST_DIVIDER: number = 10;
  public static NONE: number = 0;

  public static handleCursorMap: { [key: string]: string } = SplitPanelBounds.initHandleCursorMap();

  public _maxDimension: number = 500;
  private dividerHeight: number = 10;
  private usableHeight: number = 490;
  public panel1Height: number = 150;
  public panel2Height: number = 150;
  public cursor: string;

  private offset: number;
  private tolerance: number = 10;
  private adjDivider: boolean = false;
  private _splitPercent: number = 0.5;

  private logger: LoggerService;
  private panel: ElementRef;
  private childPanel1: ElementRef;
  private childPanel2: ElementRef;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(logger: LoggerService, panel: ElementRef, panel1: ElementRef, panel2: ElementRef) {
    this.logger = logger;
    this.panel = panel;
    this.childPanel1 = panel1;
    this.childPanel2 = panel2;

    fromEvent(this.panel.nativeElement, 'mousemove').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.mouseMoved(val as MouseEvent);
    });
    fromEvent(this.panel.nativeElement, 'mousedown').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.mouseDown(val as MouseEvent);
    });
    fromEvent(this.panel.nativeElement, 'mouseup').pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.mouseUp();
    });
  }

  public static initHandleCursorMap() {
    const map = {};
    map[SplitPanelBounds.ADJUST_DIVIDER] = 'row-resize';
    map[SplitPanelBounds.NONE] = 'inherit';
    return map;
  }

  public destroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set maxDimension(d: number) {
    this._maxDimension = d;
    this.setHeight();
  }

  @Input()
  set dividerHt(ht: number) {
    this.dividerHeight = ht;
    this.setHeight();
  }

  private setHeight() {
    this.usableHeight = this._maxDimension - this.dividerHeight
    this.panel1Height = this.usableHeight * this._splitPercent;
    this.panel2Height = this.usableHeight * (1 - this._splitPercent);
  }

  public mouseMoved(e: MouseEvent) {
    if (this.adjDivider) {
      e.preventDefault();
      this.adjustDivider(e);
    } else {
      this.setDragHandle(e);
    }
  }

  public mouseDown(val: MouseEvent) {
    if (this.cursor === 'row-resize') {
      this.offset =  val.clientY - this.panel1Height;
      this.adjDivider = true;
    }
  }

  public mouseUp() {
    this.adjDivider = false;
  }

  public shiftDivider(delta: number) {
    this._adjustDivider(this.panel1Height - delta);

  }
  private adjustDivider(e: MouseEvent) {
    this._adjustDivider(e.clientY - this.offset);
  }

  private _adjustDivider(newHt: number) {
    if (newHt < 0) {
      newHt = 0;
    } else if (newHt > this.usableHeight) {
      newHt = this.usableHeight;
    }
    this.panel1Height = newHt;
    this.panel2Height = this.usableHeight - newHt;
    this._splitPercent = this.panel1Height / this.usableHeight;
  }

  private setDragHandle(e: MouseEvent) {
    const rect = this.childPanel1.nativeElement.getBoundingClientRect();
    const overDivider = (Math.abs(e.clientY - (rect.top + rect.height)) <= this.tolerance);

    this.cursor = (overDivider) ? 'row-resize' : 'inherit';
  }

}
