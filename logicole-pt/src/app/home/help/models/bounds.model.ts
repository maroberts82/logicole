import {fromEvent, Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {takeUntil} from 'rxjs/operators';
import {BoundsParameters} from './bounds-parameters';

export class Bounds {

  public static RESIZE_LEFT: number = 1;
  public static RESIZE_RIGHT: number = 2;
  public static RESIZE_TOP: number = 3;
  public static RESIZE_BOTTOM: number = 4;
  public static RESIZE_LEFT_TOP: number = 5;
  public static RESIZE_LEFT_BOTTOM: number = 6;
  public static RESIZE_RIGHT_TOP: number = 7;
  public static RESIZE_RIGHT_BOTTOM: number = 8;
  public static MOVE: number = 9;
  public static ADJUST_DIVIDER: number = 10;
  public static NONE: number = 0;

  public static DEFAULT_X: number = 100;
  public static DEFAULT_Y: number = 50;
  public static DEFAULT_W: number = 1000;
  public static DEFAULT_HT: number = 550;
  public static DEFAULT_NAV_W: number = 250;
  public static DEFAULT_MIN_W: number = 200;
  public static DEFAULT_MIN_HT: number = 200;
  public static MIN_CONTENT_W: number = 25;

  public static STATE_NORMAL: number = 1;
  public static STATE_HIDDEN: number = 2;
// TODO Consider adding support for minimized state:  static STATE_MINIMIZED: number = 3;
  public static STATE_MAXIMIZED: number = 4;

  public static handleCursorMap: { [key: string]: string } = Bounds.initHandleCursorMap();

  public stateChangeSource: Subject<number> = new Subject<number>();
  public stateChange$ = this.stateChangeSource.asObservable();

  public x: number;
  public y: number;
  public w: number;
  public navW: number;
  public contentW: number;
  public ht: number;
  public minW: number;
  public minHt: number;

  public titlebarHt: number = 27;
  public stdFooterHt: number = 60;
  public lhsHeaderHt: number = 50;
  public contentToolbarHt: number = 35;
  public borderBuffer: number = 6;

  public footerHt: number = 0;
  public fouoFooterHt: number = 20;

  public bodyHt: number;
  public lhsUsableHt: number;
  public contentUsableHt: number;

  public cursor: string;
  public offsetX: number;
  public offsetY: number;
  public tolerance: number = 10;
  public dragHandle: number = Bounds.NONE;
  public state: number = Bounds.STATE_HIDDEN;
  public hidden: boolean = true;
  public dragging: boolean = false;
  public resizing: boolean = false;
  public adjDivider: boolean = false;
  public lastNormalParams: BoundsParameters;
  public lastVisibleParams: BoundsParameters;
  public logger: LoggerService;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(logger: LoggerService, maximized: boolean) {
    this.logger = logger;
    if (maximized) {
      this.setState(Bounds.STATE_MAXIMIZED);
    }
  }

  public static initHandleCursorMap() {
    const map = {};
    map[Bounds.RESIZE_LEFT_TOP] = 'nwse-resize';
    map[Bounds.RESIZE_LEFT_BOTTOM] = 'nesw-resize';
    map[Bounds.RESIZE_LEFT] = 'e-resize';
    map[Bounds.RESIZE_RIGHT_TOP] = 'nesw-resize';
    map[Bounds.RESIZE_RIGHT_BOTTOM] = 'nwse-resize';
    map[Bounds.RESIZE_RIGHT] = 'w-resize';
    map[Bounds.RESIZE_TOP] = 'n-resize';
    map[Bounds.RESIZE_BOTTOM] = 's-resize';
    map[Bounds.MOVE] = 'move';
    map[Bounds.ADJUST_DIVIDER] = 'col-resize';
    map[Bounds.NONE] = 'inherit';
    return map;
  }

  public init() {
    this.x = Bounds.DEFAULT_X;
    this.y = Bounds.DEFAULT_Y;
    this.w = Bounds.DEFAULT_W;
    this.ht = Bounds.DEFAULT_HT;
    this.navW = Bounds.DEFAULT_NAV_W;
    this.minW = Bounds.DEFAULT_MIN_W;
    this.minHt = Bounds.DEFAULT_MIN_HT;
    this.setContentW();

    this.setBounds(Bounds.DEFAULT_X, Bounds.DEFAULT_Y, Bounds.DEFAULT_W, Bounds.DEFAULT_HT, true);

    fromEvent(document, 'mousemove').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.mouseMoved(val as MouseEvent);
    });
    fromEvent(document, 'mousedown').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.mouseDown(val as MouseEvent);
    });
    fromEvent(document, 'mouseup').pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.mouseUp();
    });
    fromEvent(window, 'resize').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.windowResized();
    });
  }

  public destroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public windowResized() {
    this.setBounds(this.x, this.y, this.w, this.ht, true);
  }

  public mouseMoved(val: MouseEvent) {
    if (this.dragging) {
      val.preventDefault();
      this.setBounds(val.clientX - this.offsetX, val.clientY - this.offsetY, this.w, this.ht, false);

    } else if (this.adjDivider) {
      val.preventDefault();
      this.adjustDivider(val.clientX);

    } else if (this.resizing) {
      val.preventDefault();
      this.resize(val.clientX, val.clientY);

    } else {
      this.setDragHandle(val.clientX, val.clientY);
    }
  }

  public mouseDown(val: MouseEvent) {
    if (this.dragHandle === Bounds.MOVE) {
      this.dragging = true;
      this.offsetX = val.clientX - this.x;
      this.offsetY = val.clientY - this.y;
    } else if (this.dragHandle === Bounds.ADJUST_DIVIDER) {
      this.offsetX = val.clientX - this.x - this.navW;
      this.adjDivider = true;
    } else if (this.dragHandle !== Bounds.NONE) {
      val.preventDefault();
      this.resizing = true;
    }
  }

  public mouseUp() {
    this.dragging = false;
    this.resizing = false;
    this.adjDivider = false;
  }

  public moveDivider(px: number) {
    this.navW += px;
    this.setContentW();
  }

  private adjustDivider(clientX: number) {
    let newNavW = clientX - this.x - this.offsetX;

    if (newNavW < 0) {
      newNavW = 0;
    } else if (newNavW > this.w) {
      newNavW = this.w;
    }
    this.navW = newNavW;
    this.setContentW();
  }

  private setContentW() {
    this.contentW = this.w - this.navW - 1;
  }

  public shiftHorizontal(pixels: number) {
    this.setBounds(this.x + pixels, this.y, this.w, this.ht, false);
  }
  public shiftVertical(pixels: number) {
    this.setBounds(this.x, this.y + pixels, this.w, this.ht, false);
  }
  public adjustHeight(pixels: number) {
    this.setBounds(this.x, this.y, this.w, this.ht + pixels, false);
  }
  public adjustWidth(pixels: number) {
    this.setBounds(this.x, this.y, this.w + pixels, this.ht, false);
  }

  private resize(clientX: number, clientY: number) {
    if (this.state === Bounds.STATE_MAXIMIZED) {
      this.setBounds(0, 0, window.innerWidth, window.innerHeight, true);
      return;
    }
    let x = this.x;
    let y = this.y;
    let w = this.w;
    let ht = this.ht;
    const adjW = ((this.dragHandle !== Bounds.RESIZE_TOP) && (this.dragHandle !== Bounds.RESIZE_BOTTOM) && (this.dragHandle !== Bounds.NONE));
    const adjHt = ((this.dragHandle !== Bounds.RESIZE_LEFT) && (this.dragHandle !== Bounds.RESIZE_RIGHT) && (this.dragHandle !== Bounds.NONE));

    if ((this.dragHandle === Bounds.RESIZE_LEFT) || (this.dragHandle === Bounds.RESIZE_LEFT_TOP) || (this.dragHandle === Bounds.RESIZE_LEFT_BOTTOM)) {
      w = this.x + this.w - clientX;
      if (w < this.minW) {
        w = this.minW;
        x = this.x + this.w - this.minW;
      } else {
        x = clientX;
      }
    } else if (adjW) {
      w = clientX - this.x;
    }

    if ((this.dragHandle === Bounds.RESIZE_TOP) || (this.dragHandle === Bounds.RESIZE_LEFT_TOP) || (this.dragHandle === Bounds.RESIZE_RIGHT_TOP)) {
      ht = this.y + this.ht - clientY;
      if (ht < this.minHt) {
        ht = this.minHt;
        y = this.y + this.ht - this.minHt;
      } else {
        y = clientY;
      }
    } else if (adjHt) {
      ht = clientY - this.y;
    }

    this.setBounds(x, y, w, ht, true);
  }

  private setBounds(x: number, y: number, w: number, ht: number, resize: boolean) {
    if (this.state === Bounds.STATE_MAXIMIZED) {
      this.x = 0;
    } else if (x < 0) {
      this.x = 0;
      this.offsetX = x + this.offsetX;
    } else {
      this.x = x;
    }

    if (this.state === Bounds.STATE_MAXIMIZED) {
      this.y = 0;
    } else if (y < 0) {
      this.y = 0;
      this.offsetY = y + this.offsetY;
    } else {
      this.y = y;
    }

    if (w > window.innerWidth - x) {
      if (resize) {
        this.w = window.innerWidth - x;
      } else {
        this.x = window.innerWidth - w;
        this.offsetX = x - this.x + this.offsetX;
      }
    } else {
      if (this.state === Bounds.STATE_MAXIMIZED) {
        // Allow for screen resizing when maximized.
        // e.g. console resizing changes useable window dimensions.
        this.w = window.innerWidth;
      } else {
        this.w = w;
      }
    }

    if (ht > window.innerHeight - y) {
      if (resize) {
        this.ht = window.innerHeight - y;
      } else {
        this.y = window.innerHeight - ht;
        this.offsetY = y - this.y + this.offsetY;
      }
    } else {
      if (this.state === Bounds.STATE_MAXIMIZED) {
        // Allow for screen resizing when maximized.
        // e.g. console resizing changes useable window dimensions.
        this.ht = window.innerHeight;
      } else {
        this.ht = ht;
      }
    }

    const fouoAdj = (this.state === Bounds.STATE_MAXIMIZED) ? this.fouoFooterHt : 0;
    this.w = (this.w < this.minW) ? this.minW : this.w;
    this.ht = ((this.ht < this.minHt) ? this.minHt : this.ht) - fouoAdj;
    this.bodyHt = this.ht - this.titlebarHt - this.footerHt;
    this.lhsUsableHt = this.bodyHt - this.lhsHeaderHt - this.borderBuffer;
    this.contentUsableHt = this.bodyHt - this.contentToolbarHt - this.borderBuffer;

    if ((this.navW + Bounds.MIN_CONTENT_W) >= this.w) {
      this.navW = this.w - Bounds.MIN_CONTENT_W - 1;
    }
    this.setContentW();
  }

  private setDragHandle(x: number, y: number) {
    if (this.state === Bounds.STATE_HIDDEN) {
      this.dragHandle = Bounds.NONE;
      this.cursor = Bounds.handleCursorMap[this.dragHandle];
      return;
    }

    const overLeftEdge = (Math.abs(x - this.x) <= this.tolerance);
    const overTopEdge = (Math.abs(y - this.y) <= this.tolerance);
    const overRightEdge = (Math.abs(x - (this.x + this.w)) <= this.tolerance);
    const overBottomEdge = (Math.abs(y - (this.y + this.ht)) <= this.tolerance);
    const overDivider = (Math.abs(x - (this.x + this.navW)) <= this.tolerance);
    const overTitleBar = ((x > this.x) && (x < (this.x + this.w)) && (y > this.y) && (y < (this.y + this.titlebarHt)));

    if (overLeftEdge && overTopEdge) {
      this.dragHandle = Bounds.RESIZE_LEFT_TOP;
    } else if (overLeftEdge && overBottomEdge) {
      this.dragHandle = Bounds.RESIZE_LEFT_BOTTOM;
    } else if (overLeftEdge) {
      this.dragHandle = Bounds.RESIZE_LEFT;
    } else if (overRightEdge && overTopEdge) {
      this.dragHandle = Bounds.RESIZE_RIGHT_TOP;
    } else if (overRightEdge && overBottomEdge) {
      this.dragHandle = Bounds.RESIZE_RIGHT_BOTTOM;
    } else if (overRightEdge) {
      this.dragHandle = Bounds.RESIZE_RIGHT;
    } else if (overTopEdge) {
      this.dragHandle = Bounds.RESIZE_TOP;
    } else if (overBottomEdge) {
      this.dragHandle = Bounds.RESIZE_BOTTOM;
    } else if (overTitleBar) {
      this.dragHandle = Bounds.MOVE;
    } else if (overDivider) {
      this.dragHandle = Bounds.ADJUST_DIVIDER;
    } else {
      this.dragHandle = Bounds.NONE;
    }

    if ((this.state === Bounds.STATE_MAXIMIZED) && (this.dragHandle !== Bounds.ADJUST_DIVIDER)) {
      this.dragHandle = Bounds.NONE;
      this.cursor = Bounds.handleCursorMap[this.dragHandle];
      return;
    }
    this.cursor = Bounds.handleCursorMap[this.dragHandle];

  }

  public hide() {
    this.setState(Bounds.STATE_HIDDEN);
  }

  public show(state?: number) {
    if (state) {
      this.setState(state);
    } else if (this.lastVisibleParams) {
      this.setState(this.lastVisibleParams.state);
    } else {
      this.setState(Bounds.STATE_NORMAL);
    }
  }

  public toggleMaxNormal() {
    this.setState((this.state === Bounds.STATE_MAXIMIZED) ? Bounds.STATE_NORMAL : Bounds.STATE_MAXIMIZED);
  }

  public setState(st: number) {
    const prevState = this.state;
    const newState = st;
    const prevParams = this.getParams();
    this.hidden = (newState === Bounds.STATE_HIDDEN);
    this.state = st;
    this.stateChangeSource.next(this.state);

    if (prevState === Bounds.STATE_NORMAL) {
      this.lastNormalParams = prevParams;
    }

    if (newState === Bounds.STATE_HIDDEN) {
      this.lastVisibleParams = prevParams;
    } else if (newState === Bounds.STATE_NORMAL) {
      if (this.lastNormalParams) {
        this.setBounds(this.lastNormalParams.x, this.lastNormalParams.y, this.lastNormalParams.w, this.lastNormalParams.ht, true);
      }
    } else if (newState === Bounds.STATE_MAXIMIZED) {
      this.resize(0, 0);
    }
  }

  public setShowFooter(val: boolean) {
    this.footerHt = (val) ? this.stdFooterHt : 0;
    this.bodyHt = this.ht - this.titlebarHt - this.footerHt;
    this.lhsUsableHt = this.bodyHt - this.lhsHeaderHt - this.borderBuffer;
    this.contentUsableHt = this.bodyHt - this.contentToolbarHt - this.borderBuffer;
  }

  private getParams(): BoundsParameters {
    return {
      x: this.x,
      y: this.y,
      w: this.w,
      navW: this.navW,
      contentW: this.contentW,
      ht: this.ht,
      footerHt: this.footerHt,
      state: this.state
    };
  }
}
