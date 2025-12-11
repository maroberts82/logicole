import {AfterViewInit, Component, ElementRef, Input, OnDestroy, ViewChild} from '@angular/core';
import {BpmnElement} from '../models/bpmn-element.model';
import {WorkflowService} from '../workflow.service';
import {BpmnBehaviorData} from '../models/bpmn-behavior-data.model';
import {Zoom} from '../../../zoom-control/zoom.model';
import {fromEvent, Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import LogiColeBpmn from 'assets/js/lc-bpmn.bundled.js';
import {takeUntil} from 'rxjs/operators';
import {DisplayMode} from '../../../models/display-mode.enum';
import {IBpmnDiagram} from '../models/i-bpmn-diagram';
import {StyleSet} from '../models/style-set.model';

@Component({
  selector: 'lc-bpmn',
  templateUrl: './bpmn.component.html',
  styleUrls: ['./bpmn.component.scss']
})
export class BpmnComponent implements IBpmnDiagram, OnDestroy, AfterViewInit {
  public static events = [
    'element.hover',
    'element.out',
    'element.click',
    'element.dblclick',
    'element.mousedown',
    'element.mouseup'
  ];

  public static nextID = 1;

  public id: number = BpmnComponent.nextID++;
  public viewer: any;
  public bpmnXMLStr: string;
  public bpmnBehaviorData: BpmnBehaviorData;
  public _diagramAreaHt: number;
  public _diagramAreaW: number;
  public diagramHt: number;
  public diagramW: number;
  public maxX: number = 0;
  public maxY: number = 0;
  public baseW: number = 0;
  public baseHt: number = 0;
  public minScale: number = .1;
  public maxScale: number = 2;
  public isDataLoaded: boolean = false;
  public isDiagramLoaded: boolean = false;
  public compCount: number = 0;
  public currentScale: number;
  public fitScale: number;
  public isFit: boolean;
  public isThumbnail: boolean;
  public behaviorDataChanged: boolean = false;
  public zoomModel: Zoom = new Zoom();
  public selectedElem: BpmnElement;
  public editMode: DisplayMode;
  public bpmnElemHash: { [key: string]: BpmnElement } = {};
  public eventHandlers: { [key: string]: any } = {};
  public cursor: string = 'inherit';

  private dragging: boolean;
  private prevX: number;
  private prevY: number;
  private canvas: any;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('bpmnCanvas') private canvasElem: ElementRef;

  constructor(public logger: LoggerService,
              private workflowService: WorkflowService) {

    workflowService.styleChange$.pipe(takeUntil(this.destroy$)).subscribe(
      data => {
        this.redraw(data);
      }
    );
  }

  public ngAfterViewInit() {
    this.createViewer();
  }

  public ngOnDestroy() {
    this.detachListeners();
    this.viewer.destroy();
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set thumbnail(val: boolean) {
    this.isThumbnail = val;
  }

  @Input()
  set displayMode(m: DisplayMode) {
// NOTE: editMode is no longer supported.
    if ((this.editMode !== m) && this.viewer) {
      // Need to recreate the viewer with the correct modules.
      this.reset();
      this.viewer.destroy();
      this.createViewer();
    }
    this.editMode = m;
  }

  @Input()
  set diagramAreaHt(ht: number) {
    const oldHt = this._diagramAreaHt;
    this._diagramAreaHt = ht;
    if (this._diagramAreaHt !== oldHt) {
      this.containerResized(this._diagramAreaHt < oldHt);
    }
  }

  @Input()
  set diagramAreaW(w: number) {
    const oldW = this._diagramAreaW;
    this._diagramAreaW = w;
    if (this._diagramAreaW !== oldW) {
      this.containerResized(this._diagramAreaW < oldW);
    }
  }

  @Input()
  set bpmnXML(xmlStr: string) {
    if (this.bpmnXMLStr) {
      // Setting a new XML model when one is already set.
      // Call reset() to clear out old data and listeners.
      this.logger.debug('Setting new BPMN XML, reset all properties . . . ');
      this.reset();
    }
    this.bpmnXMLStr = xmlStr;
    if (this.bpmnXMLStr) {
      this._init();
    }
  }

  @Input()
  set behaviorData(behaviorData: BpmnBehaviorData) {
    if (this.bpmnBehaviorData) {
      // Setting a new behavior model when one is already set.
      // Call reset() to clear out old data and listeners.
      this.logger.debug('Setting new BPMN JSON, reset all properties . . . ');
      this.reset();
    }
    this.bpmnBehaviorData = (behaviorData) ? behaviorData : BpmnBehaviorData.getBlankBehavior();
    for (const key in this.bpmnBehaviorData.bpmnElemData) {
      if (this.bpmnBehaviorData.bpmnElemData.hasOwnProperty(key)) {
        this.bpmnBehaviorData.bpmnElemData[key] = this.getBpmnElement(key, this.bpmnBehaviorData.bpmnElemData[key], this);
      }
    }
    this.applyBehaviorData();
  }

  @Input()
  set zoom(val: number) {
    if (this.viewer) {
      const scale = this.zoomModel.getScale(val);
      this.currentScale = this.viewer.get('canvas').zoom(scale, {x: 0, y: 0});
      this.checkFit();
    }
  }

  private _init() {
    if (!this.bpmnXMLStr || !this.isDataLoaded || !this.viewer) {
      return;
    }
    this.importXML();
  }

  private createViewer() {
    const options = {
      container: this.canvasElem.nativeElement,
      thumbnail: this.isThumbnail,
      editMode: false,
      logiColeBpmnRenderer: {
        defaultStrokeColor: 'black',
        defaultFillColor: 'white',
        defaultTextColor: 'black'
      },
      textRenderer: {
        defaultStyle: {
          fontFamily: 'Arial, sans-serif',
          fontSize: 8,
          fontWeight: 'normal',
          lineHeight: 1.2
        }
      }
    };

    this.viewer = new LogiColeBpmn(options);
    this.dragging = false;
    this.canvas = this.viewer.get('canvas');

    fromEvent(document, 'mousemove').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      if (this.dragging) {
        this.drag(val as MouseEvent);
      }
    });
    fromEvent(document, 'mouseup').pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.stopDrag();
    });
    fromEvent(this.canvasElem.nativeElement, 'mousedown').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.startDrag(val as MouseEvent);
    });
    fromEvent(this.canvasElem.nativeElement, 'mousewheel').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.mouseWheel(val as MouseEvent);
    });
    fromEvent(this.canvasElem.nativeElement, 'DOMMouseScroll').pipe(takeUntil(this.destroy$)).subscribe((val) => {
      this.mouseWheel(val as MouseEvent);
    });

    this._init();
  }


  private reset() {
    this.detachListeners();
    this.bpmnElemHash = {};
    this.eventHandlers = {};
    this.isDataLoaded = false;
    this.isDiagramLoaded = false;
    this.compCount = 0;
    this.maxX = 0;
    this.maxY = 0;
    this.baseW = 0;
    this.baseHt = 0;
    this.selectedElem = null;
  }

  private importXML() {
    if (this.viewer) {
      this.viewer.openDiagram(this.bpmnBehaviorData, this.bpmnXMLStr, (err) => {
        if (err) {
          return this.log('failed to load diagram', err);
        }
        this.diagramLoaded();
      });
    } else {
      this.logger.warn('Executing importXML() but no viewer.');
    }
  }

  private applyBehaviorData() {
    for (const key in this.bpmnBehaviorData.bpmnElemData) {
      if (this.bpmnBehaviorData.bpmnElemData.hasOwnProperty(key)) {
        this.bpmnElemHash[key] = this.bpmnBehaviorData.bpmnElemData[key];
      }
    }
    this.isDataLoaded = true;
    this._init();
  }

  private diagramLoaded() {
    this.linkElements();
    this.detachListeners();
    this.attachListeners();
    this.zoomToFit();
  }

  private linkElements() {
    const elementRegistry = this.viewer.get('elementRegistry');
    const thisObj = this;

    for (const id in this.bpmnElemHash) {
      if (this.bpmnElemHash.hasOwnProperty(id)) {
        const bpmnElem = thisObj.bpmnElemHash[id];
        const _e = elementRegistry._elements[id];
        bpmnElem.setElement(_e);
      }
    }
  }

  // Added for thumbnail support
  public attachListener(forEvent, fn) {
    const eventBus = this.viewer.get('eventBus');
    eventBus.on(forEvent, fn);
  }

  // Added for thumbnail support
  public getScaledSize() {
    return {width: this.currentScale * this.diagramW, height: this.currentScale * this.diagramHt};
  }

  // Added for thumbnail support
  public restoreDefaultBehavior(id: string) {
    const bpmnElem = this.bpmnElemHash[id];
    if (bpmnElem) {
      bpmnElem.restoreDefaultBehavior();
    }
  }

  // Added for thumbnail support
  public overrideBehavior(id: string, newBehavior: any) {
    let bpmnElem = this.bpmnElemHash[id];
    if (!bpmnElem) {
      const elementRegistry = this.viewer.get('elementRegistry');
      const _e = elementRegistry._elements[id];
      bpmnElem = new BpmnElement(id, this, null);
      this.bpmnElemHash[id] = bpmnElem;
      bpmnElem.setElement(_e);
    }
    bpmnElem.overrideBehavior(newBehavior);
  }


  private attachListeners() {
    const eventBus = this.viewer.get('eventBus');
    BpmnComponent.events.forEach((event) => {
      // Define a handle for each event.
      this.eventHandlers[event] = (e) => {
        this.handleEvent(event, e);
      };

      // Register the event handler.
      eventBus.on(event, this.eventHandlers[event]);
    });
  }

  private detachListeners() {
    if (this.viewer) {
      const eventBus = this.viewer.get('eventBus');
      BpmnComponent.events.forEach((event) => {
        eventBus.off(event, this.eventHandlers[event]);
      });
    }
  }

  private containerResized(smaller) {
    // When the container is resized, zoom the diagram to fit the area *unless*
    // the user has zoomed in on a portion of the diagram.
    if (!smaller) {
      this.checkFit();
      this.computeMinScale();
    }
    if (this.isFit) {
      this.zoomToFit();
    }
  }

  private computeMinScale() {
    const minScaleW = this._diagramAreaW / this.diagramW;
    const minScaleHt = this._diagramAreaHt / this.diagramHt;
    this.minScale = (minScaleW < minScaleHt) ? minScaleW : minScaleHt;
    this.zoomModel.setMinMaxScale(this.minScale, this.maxScale);
    const percentZoom = this.zoomModel.getScalePercent(this.currentScale);
    this.workflowService.setZoom(percentZoom);
  }

  private checkFit() {
    this.isFit = (((this.currentScale * this.diagramW) <= this._diagramAreaW) && ((this.currentScale * this.diagramHt) <= this._diagramAreaHt));
  }

  public zoomToFit() {
    if (this.viewer) {
      const obj = this.viewer.zoomToFit();

      this.fitScale = obj.fitScale;
      this.diagramW = obj.viewbox.inner.width;
      this.diagramHt = obj.viewbox.inner.height;
      this.currentScale = this.fitScale;
      this.minScale = this.fitScale;
      this.isFit = true;
      // We have defined 0 on the slider to correspond to the size
      // that causes the diagram to fit in available space.
      this.zoomModel.setMinMaxScale(this.minScale, this.maxScale);
      this.workflowService.setZoom(0);
    }
  }

  public handleEvent(event, e) {
    // e.element = the model element
    // e.gfx = the graphical element
    // this.logger.debug(event + ' --> ' + e.element.id);

    const bpmnElem = this.bpmnElemHash[e.element.id];
    if (bpmnElem) {
      bpmnElem.handleEvent(event, e);
    }
  }

  public getBpmnElement(key: string, data: any, model: any) {
    return new BpmnElement(key, this, data);
  }

  public componentClicked(id) {
    if (this.selectedElem && (this.selectedElem.id === id)) {
      this.selectedElem.setSelected(false);
      this.selectedElem = null;
      this.workflowService.publishEvent(null, 'elementSelected', this.selectedElem);
    } else {
      this.selectComponentByID(id);
    }
  }

  public fireUpdateEvent(gfx: any, element: any, elemStyle: StyleSet) {
// TODO event is deprecated, but null seems to work. Need to watch this.
//    this.viewer.fireUpdateEvent(event, this.gfx, this.element, null);
    this.viewer.fireUpdateEvent(null, gfx, element, elemStyle);
  }

  public selectComponentByID(id) {
    if (this.selectedElem) {
// TODO Revisit.  Comparing obj to string with === ?
//    if (this.selectedElem === id) {
      if (this.selectedElem.id === id) {
        this.logger.debug('BpmnComponent.selectComponentByID() -> already selected !!!!!!!!!!!!');
        // Already selected
        return;
      } else {
        this.selectedElem.setSelected(false);
        this.selectedElem = null;
      }
    }

    const bpmnElem = this.bpmnElemHash[id];
    if (bpmnElem) {
      bpmnElem.setSelected(true);
      this.selectedElem = bpmnElem;
    } else {
      this.logger.debug('No BPMN component found for "' + id + '"');
    }

    this.workflowService.publishEvent(null, 'elementSelected', this.selectedElem);
  }

  public addOverlay(id, overlayData) {
    const overlays = this.viewer.get('overlays');
    return overlays.add(id, overlayData);
  }

  public removeOverlay(id) {
    const overlays = this.viewer.get('overlays');
    overlays.remove(id);
  }

  // TODO Rename updateStylesAndRedraw
  public redraw(data: any) {
    const discrepancy = this.bpmnBehaviorData.update(data);
    if (discrepancy) {
      this.logger.warn(discrepancy);
    }
    const elementRegistry = this.viewer.get('elementRegistry');
    for (const id in elementRegistry._elements) {
      if (elementRegistry._elements.hasOwnProperty(id)) {
        const _e = elementRegistry._elements[id];
        const bpmnElem = this.bpmnElemHash[id];

        if (bpmnElem) {
          if (data.changeType === 'dfltBehavior') {
            // TODO Need to update default behaviors.
            this.logger.debug('Need to update default behaviors . . . ');
            bpmnElem.updateDfltBehavior(data);
          }
          bpmnElem.reapplyCurrentState();
        } else {
          this.viewer.fireUpdateEvent(data, _e.gfx, _e.element, null);
        }
      }
    }
    this.behaviorDataChanged = true;
  }

  private log(arg1, arg2) {
    const msg = Array.prototype.slice.call(arguments).map(function (e) {
      return String(e);
    }).join(' ');
    this.logger.debug(msg);
  }

  //
  // Drag and resize methods
  //

  private startDrag(e: MouseEvent) {
    this.dragging = true;
    this.cursor = 'move';
    this.prevX = e.clientX;
    this.prevY = e.clientY;
  }

  private stopDrag() {
    this.dragging = false;
    this.cursor = 'inherit';
  }

  private drag(e: MouseEvent) {
    const deltaX = e.clientX - this.prevX;
    const deltaY = e.clientY - this.prevY;

    this.prevX = e.clientX;
    this.prevY = e.clientY;

    const box = this.canvas.viewbox();
    this.canvas.viewbox({
      x: box.x - deltaX / box.scale,
      y: box.y - deltaY / box.scale,
      width: box.width,
      height: box.height
    });
  }

  private mouseWheel(e: any) {
    e.preventDefault();
    const incr = 5;
    const oldSliderPercent = this.zoomModel.getScalePercent(this.currentScale);
    const delta = (e.wheelDelta) ? e.wheelDelta : -e.detail;
    let newSliderPercent = oldSliderPercent + ((delta < 0) ? -incr : incr);
    newSliderPercent = (newSliderPercent < 0) ? 0 : newSliderPercent;
    newSliderPercent = (newSliderPercent > 100) ? 100 : newSliderPercent;
    this.workflowService.setZoom(newSliderPercent);
    this.zoom = newSliderPercent;
  }

}


