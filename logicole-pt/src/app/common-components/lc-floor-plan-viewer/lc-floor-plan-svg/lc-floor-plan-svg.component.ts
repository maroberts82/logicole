import {
  Component,
  ElementRef, EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  ViewChild
} from '@angular/core';
import {ApiConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {LcSvgViewerControlComponent} from '../../lc-svg-viewer-control/lc-svg-viewer-control.component';
import {PermissionService} from '../../../services/permission.service';
import {RoomMetadata} from '../../../models/floor-plan/room-metadata.model';
import {FloorPlanLayer} from '../../../models/floor-plan/floor-plan-layer.model';
import {FloorPlanLegendEntry} from '../../../models/floor-plan/floor-plan-legend-entry.model';
import {RoomRelatedRecordCounts} from '../../../models/floor-plan/room-related-record-counts.model';
import {AppConfigService} from '../../../services/app-config.service';
import {HttpClient, HttpHeaders} from '@angular/common/http';
import {LoaderService} from '../../../services/loader.service';
import Options = SvgPanZoom.Options;

@Component({
  selector: 'lc-floor-plan-svg',
  templateUrl: './lc-floor-plan-svg.component.html',
  styleUrls: ['lc-floor-plan-svg.component.scss']
})
export class LcFloorPlanSvgComponent implements OnInit, OnDestroy, OnChanges {

  public readonly DEFAULT_SPACE_FILL: string = '#35363A';

  private readonly ROOM_AREA_ATTRIBUTE_NAME: string = 'data-logicole-area';
  private readonly ROOM_AREA_UNIT_ATTRIBUTE_NAME: string = 'data-logicole-area-unit';
  private readonly ROOM_PERIMETER_ATTRIBUTE_NAME: string = 'data-logicole-perimeter';
  private readonly ROOM_PERIMETER_UNIT_ATTRIBUTE_NAME: string = 'data-logicole-perimeter-unit';
  private readonly ROOM_NUMBER_ATTRIBUTE_NAME: string = 'data-logicole-room-number';
  private readonly ROOM_NAME_ATTRIBUTE_NAME: string = 'data-logicole-room-name';

  @ViewChild('drawingControl') public drawingControl: LcSvgViewerControlComponent;
  @ViewChild('svgContainer') public svgContainer: ElementRef;
  @ViewChild('svgViewer') public svgViewer: ElementRef;
  @ViewChild('svgLegend') public svgLegend: ElementRef;

  @Input() public facilityId: string;
  @Input() public floorId: string;
  @Input() public roomNumbers: Array<string>;
  @Input() public svgContents: string;
  @Input() public legendApi: string;
  @Input() public floorPlanLayerApi: string;
  @Input() public relatedRecordsApi: string;
  @Input() public roomMetadataApi: string;

  @Output() public isFullScreen: EventEmitter<boolean> = new EventEmitter<boolean>();

  public svgViewerHeight: string = '400px';
  public svgViewerWidth: string = '700px';

  public selectedRoomArea: number;
  public selectedRoomPerimeter: number;
  public roomAreaUnit: string;
  public roomPerimeterUnit: string;

  public svgViewerOptions: Options = {
    zoomEnabled: true,
    controlIconsEnabled: true,
    fit: true,
    center: true,
    maxZoom: 100,
    minZoom: 0.01,
    zoomScaleSensitivity: 0.3
  };

  public isFullScreenMode: boolean = false;
  public isLoading: boolean = false;
  public searchRoomNumber: string = '';

  public floorPlanLayers: Array<FloorPlanLayer> = [];
  public layers: Map<string, boolean>;
  public layerCategories: Array<FloorPlanLayer> = [];

  public floorPlanLegend: Array<FloorPlanLegendEntry> = [];
  public distinctFloorPlanLegend: Array<FloorPlanLegendEntry> = [];
  public legendFilter: string = '';
  public selectedLegendType: string = 'Department';

  public legendCollapsed: boolean = false;
  public roomMetadataCollapsed: boolean = false;
  public roomAttributesCollapsed: boolean = false;

  public roomMetadataMessage: string = 'No room selected. Left click a room to view its data.';
  public selectedRoomMetadata: RoomMetadata = null;

  public contextMenuItems: Array<string> = [];

  public printStyle: HTMLElement;
  public printArea: HTMLElement;

  private isLegendLoading: boolean = false;
  private isSvgLoading: boolean = false;
  private relatedRecordCounts: RoomRelatedRecordCounts = null;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(
    private http: HttpClient,
    private loaderService: LoaderService,
    private notificationService: NotificationService,
    private permissionService: PermissionService,
    private stateNavigationService: StateNavigationService) {

  }

  public ngOnInit() {
    this.isLoading = true;
    this.isSvgLoading = true;
    this.initializeLayerInformation();
    this.initializeDefaultLegendInformation();
    this.initializePrintStyle();
  }

  public ngOnDestroy() {
    // Make sure to close the full screen mode when the user uses the browser back button
    if (this.isFullScreenMode) {
      this.toggleFullscreen();
    }

    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnChanges() {
    this.onSvgLoaded();
  }

  public keyboardEvent(roomNumber: string, keyboardEvent: KeyboardEvent) {
    if (this.isFullScreenMode) {
      if (keyboardEvent.key === 'Enter' || keyboardEvent.key === 'Spacebar' || keyboardEvent.key === ' ') {
        if (roomNumber) {
          this.showRoomMetadata(roomNumber);
        }
      }
    }
  }

  public clickEvent(roomNumber: string) {
    if (this.isFullScreenMode) {
      if (roomNumber) {
        this.showRoomMetadata(roomNumber);
      }
    }
  }

  public onSvgLoaded(): void {
    this.isSvgLoading = false;
    if (this.roomNumbers) {
      this.zoomToSelectedRooms(this.roomNumbers);
    }

    this.initializeMeasurementUnits();
    this.initializePathElements();
    this.createDistinctLegend(this.floorPlanLegend, false);
    this.colorizeRooms(false);
  }

  public onLayerGroupChanged(layerCategory: FloorPlanLayer): void {
    for (let i: number = 0; i < this.floorPlanLayers.length; i++) {
      const floorPlanLayer: FloorPlanLayer = this.floorPlanLayers[i];

      if (floorPlanLayer.category === layerCategory.category && floorPlanLayer.category !== 'All') {
        this.layers.set(floorPlanLayer.name, layerCategory.checked);
      }
    }

    this.onLayerChanged();
  }

  public onLayerChanged(): void {
    const selectedLayers: Array<string> = [];
    const logicoleLayers: Array<string> = [];
    for (const layer of this.layers.entries()) {
      logicoleLayers.push(layer[0]);
      if (layer[1]) {
        selectedLayers.push(layer[0]);
      }
    }

    let allLayersAreVisible: boolean = false;
    for (let i: number = 0; i < this.floorPlanLayers.length; i++) {
      const floorPlanLayer: FloorPlanLayer = this.floorPlanLayers[i];
      if (floorPlanLayer.category === 'All') {
        allLayersAreVisible = floorPlanLayer.checked;
        break;
      }
    }

    if (allLayersAreVisible) {
      const svgLayers: Array<string> = this.drawingControl.getSvgLayerNames();
      svgLayers.forEach((svgLayer) => {
        if (logicoleLayers.indexOf(svgLayer) < 0) {
          selectedLayers.push(svgLayer);
        }
      });
    }
    this.drawingControl.showLayers(selectedLayers);
  }

  public onLegendChanged(legendType: string): void {
    this.selectedLegendType = legendType;
    this.clearLegendFilter();
    this.initializeLegendInformation(this.selectedLegendType);
  }

  public onLegendColorChanged(): void {
    this.createDistinctLegend(this.floorPlanLegend, false);
    this.colorizeRooms(false);
  }

  public clearLegendFilter(): void {
    this.legendFilter = '';
    this.createDistinctLegend(this.floorPlanLegend, false);
    this.colorizeRooms(false);
    this.drawingControl.reset();
  }

  public applyLegendFilter(): void {
    this.createDistinctLegend(this.floorPlanLegend, false);
    this.colorizeRooms(false);

    const zoomRoomNumbers: Array<string> = [];
    for (let i: number = 0; i < this.floorPlanLegend.length; i++) {
      const occupantLegendEntry: FloorPlanLegendEntry = this.floorPlanLegend[i];

      if (this.isColorable(occupantLegendEntry)) {
        zoomRoomNumbers.push(occupantLegendEntry.roomNumber);
      }
    }

    this.zoomToSelectedRooms(zoomRoomNumbers);
  }

  public toggleAllLayers(shown: boolean): void {
    for (let i: number = 0; i < this.floorPlanLayers.length; i++) {
      const layer: FloorPlanLayer = this.floorPlanLayers[i];
      if (layer.name !== 'All') {
        layer.checked = shown;
        this.onLayerGroupChanged(layer);
      }
    }
  }

  public toggleFullscreen(): void {
    if (!this.isFullScreenMode) {
      // Show all layers
      this.toggleAllLayers(true);

      const mainSvgElement = this.drawingControl.mainSvgContainer.nativeElement;
      const originalWidth: number = mainSvgElement.clientWidth;
      const originalHeight: number = mainSvgElement.clientHeight;

      this.isFullScreenMode = true;
      this.isFullScreen.emit(this.isFullScreenMode);

      const svgContainerElement = this.svgContainer.nativeElement;
      svgContainerElement.style.width = '100%';
      svgContainerElement.style.height = '100%';
      svgContainerElement.classList.add('fullscreen-svg');

      document.head.appendChild(this.printStyle);

      setTimeout(() => {
        const mainSvgElement = this.drawingControl.mainSvgContainer.nativeElement;
        const newWidth: number = mainSvgElement.clientWidth;
        const newHeight: number = mainSvgElement.clientHeight;

        const widthRatio: number = newWidth / originalWidth;
        const heightRatio: number = newHeight / originalHeight;
        const ratio: number = Math.min(widthRatio, heightRatio);

        const svgElement: HTMLElement = mainSvgElement.getElementsByTagName('svg')[0];
        svgElement.setAttribute('width', String(originalWidth * ratio));
        svgElement.setAttribute('height', String(originalHeight * ratio));

        // Move the svg container to the body so it is not limited by it's parent z-index
        document.body.appendChild(this.svgContainer.nativeElement);

        this.drawingControl.onSizeChanged();
      });
    } else {
      // Show all layers
      this.toggleAllLayers(true);

      this.isFullScreenMode = false;
      this.isFullScreen.emit(this.isFullScreenMode);

      // Change height and width back to original values
      const svgContainerElement = this.svgContainer.nativeElement;
      svgContainerElement.style.width = 'auto';
      svgContainerElement.style.height = 'auto';
      svgContainerElement.classList.remove('fullscreen-svg');

      const svgElement: Element = this.drawingControl.mainSvgContainer.nativeElement.getElementsByTagName('svg')[0];
      svgElement.setAttribute('width', this.drawingControl.width);
      svgElement.setAttribute('height', this.drawingControl.height);

      // Move the svg container back to its original position
      this.svgViewer.nativeElement.appendChild(this.svgContainer.nativeElement);

      this.printStyle.remove();

      setTimeout(() => {
        this.drawingControl.onSizeChanged();
      });
    }
  }

  public onContextMenu(event): void {
    if (this.isFullScreenMode) {
      const roomNumber: string = event.target.getAttribute(this.ROOM_NUMBER_ATTRIBUTE_NAME);
      if (roomNumber) {
        this.contextMenuItems = ['Loading ...'];

        this.http.get(AppConfigService.settings.baseApiUrl + this.relatedRecordsApi + '?facilityId=' + this.facilityId + '&identifier=' + roomNumber)
          .pipe(
            finalize(() => {
              this.loaderService.hide();
            }),
            takeUntil(this.destroy$)
          ).subscribe(result => {
            if ((<RoomRelatedRecordCounts> result).spaceCount > 0) {
              this.relatedRecordCounts = <RoomRelatedRecordCounts>result;
              this.initializeContextMenuOptions();
            } else {
              this.notificationService.errorMsg('Room not found.');
              this.contextMenuItems = null;
            }

        }, () => {
          this.contextMenuItems = null;
        });
      } else {
        this.contextMenuItems = null;
      }
    }
  }

  public onMenuItemSelected(selectedItem: any): void {
    if (selectedItem.contextMenuValue.startsWith('Equipment Details') && this.relatedRecordCounts.assetCount > 0) {
      this.goToEquipmentDetails(selectedItem.contextMenuEvent.target.getAttribute(this.ROOM_NUMBER_ATTRIBUTE_NAME));
    } else if (selectedItem.contextMenuValue.startsWith('Facility Details') && this.relatedRecordCounts.facilityCount > 0) {
      this.goToFacilityDetails();
    } else if (selectedItem.contextMenuValue.startsWith('Floor Details') && this.relatedRecordCounts.floorCount > 0) {
      this.goToFloorDetails();
    } else if (selectedItem.contextMenuValue.startsWith('Project Details') && this.relatedRecordCounts.projectCount > 0) {
      this.goToProjectDetails(selectedItem.contextMenuEvent.target.getAttribute(this.ROOM_NUMBER_ATTRIBUTE_NAME));
    } else if (selectedItem.contextMenuValue.startsWith('Requirement Details') && this.relatedRecordCounts.requirementCount > 0) {
      this.goToRequirementDetails(selectedItem.contextMenuEvent.target.getAttribute(this.ROOM_NUMBER_ATTRIBUTE_NAME));
    } else if (selectedItem.contextMenuValue.startsWith('Space Details') && this.relatedRecordCounts.spaceCount > 0) {
      this.goToSpaceDetails(selectedItem.contextMenuEvent.target.getAttribute(this.ROOM_NUMBER_ATTRIBUTE_NAME));
    } else if (selectedItem.contextMenuValue.startsWith('Work Order Details') && this.relatedRecordCounts.workOrderCount > 0) {
      this.goToWorkOrderDetails(selectedItem.contextMenuEvent.target.getAttribute(this.ROOM_NUMBER_ATTRIBUTE_NAME));
    }
  }

  public zoomToSelectedRooms(roomNumbers: Array<string>): void {
    if (this.drawingControl) {
      this.drawingControl.reset();
    }

    this.selectedRoomArea = 0;
    this.selectedRoomPerimeter = 0;

    let minX: number = null;
    let maxX: number = null;
    let minY: number = null;
    let maxY: number = null;

    for (let i: number = 0; i < roomNumbers.length; i++) {
      const roomNumber: string = roomNumbers[i];
      const pathElement: SVGGraphicsElement = document.querySelector('[data-logicole-room-number="' + roomNumber + '" i]');

      if (pathElement) {
        this.selectedRoomArea += Number(pathElement.getAttribute(this.ROOM_AREA_ATTRIBUTE_NAME));
        this.selectedRoomPerimeter += Number(pathElement.getAttribute(this.ROOM_PERIMETER_ATTRIBUTE_NAME));

        const bBox: DOMRect = pathElement.getBBox();

        if (!minX) {
          minX = bBox.x;
          maxX = bBox.x + bBox.width;
          minY = bBox.y;
          maxY = bBox.y + bBox.height;
        } else {
          minX = Math.min(minX, bBox.x);
          maxX = Math.max(maxX, bBox.x + bBox.width);
          minY = Math.min(minY, bBox.y);
          maxY = Math.max(maxY, bBox.y + bBox.height);
        }
      }
    }

    if (minX) {
      const viewBox: DOMRect = new DOMRect();
      viewBox.x = minX;
      viewBox.y = minY;
      viewBox.width = maxX - minX;
      viewBox.height = maxY - minY;
      this.drawingControl.zoomToViewBox(viewBox);
    }

    if (roomNumbers.length === 1) {
      this.showRoomMetadata(roomNumbers[0]);
    }
  }

  public zoomByScale(scale: number): void {
    this.drawingControl.reset();
    this.drawingControl.zoomBy(scale);
  }

  public clearRoomSearch(): void {
    this.searchRoomNumber = '';
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  private initializeContextMenuOptions(): void {
    this.contextMenuItems = [];
    if (this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT)) {
      if (this.relatedRecordCounts) {
        this.contextMenuItems.push('Equipment Details (' + this.relatedRecordCounts.assetCount + ')');
      } else {
        this.contextMenuItems.push('Equipment Details');
      }
    }

    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_VIEW)) {
      if (this.relatedRecordCounts) {
        this.contextMenuItems.push('Facility Details (' + this.relatedRecordCounts.spaceCount + ')');
      } else {
        this.contextMenuItems.push('Facility Details');
      }
    }

    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_VIEW)) {
      if (this.relatedRecordCounts) {
        this.contextMenuItems.push('Floor Details (' + this.relatedRecordCounts.spaceCount + ')');
      } else {
        this.contextMenuItems.push('Floor Details');
      }
    }

    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_MANAGEMENT)) {
      if (this.relatedRecordCounts) {
        this.contextMenuItems.push('Project Details (' + this.relatedRecordCounts.projectCount + ')');
      } else {
        this.contextMenuItems.push('Project Details');
      }
    }

    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT)) {
      if (this.relatedRecordCounts) {
        this.contextMenuItems.push('Requirement Details (' + this.relatedRecordCounts.requirementCount + ')');
      } else {
        this.contextMenuItems.push('Requirement Details');
      }
    }

    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_VIEW)) {
      if (this.relatedRecordCounts) {
        this.contextMenuItems.push('Space Details (' + this.relatedRecordCounts.spaceCount + ')');
      } else {
        this.contextMenuItems.push('Space Details');
      }
    }

    if (this.permissionService.checkElements(ElementConstants.WORK_ORDERS)) {
      if (this.relatedRecordCounts) {
        this.contextMenuItems.push('Work Order Details (' + this.relatedRecordCounts.workOrderCount + ')');
      } else {
        this.contextMenuItems.push('Work Order Details');
      }
    }
  }

  private initializeLayerInformation(): void {
    let headers: HttpHeaders = new HttpHeaders();
    headers = headers.append(ApiConstants.LC_CALLER_HANDLES_ERR, ApiConstants.LC_CALLER_HANDLES_ERR);
    const options = {headers: headers};

    this.http.get(AppConfigService.settings.baseApiUrl + this.floorPlanLayerApi, options)
      .pipe(
        finalize(() => {
          this.loaderService.hide();
        }),
        takeUntil(this.destroy$)
      ).subscribe(result => {
      this.floorPlanLayers = <FloorPlanLayer[]>result;
      this.sortLayerInformation();

      this.layerCategories = [];
      this.layers = new Map();

      for (let i: number = 0; i < this.floorPlanLayers.length; i++) {
        const floorPlanLayer: FloorPlanLayer = this.floorPlanLayers[i];

        let newCategory: boolean = true;
        for (let j: number = 0; j < this.layerCategories.length; j++) {
          if (this.layerCategories[j].category.indexOf(floorPlanLayer.category) > -1) {
            newCategory = false;
          }
        }

        if (newCategory) {
          this.layerCategories.push(floorPlanLayer);
        }

        this.layers.set(floorPlanLayer.name, true);
      }
    });
  }

  private initializeDefaultLegendInformation(): void {
    this.isLegendLoading = true;
    const headers: HttpHeaders = new HttpHeaders();
    const options = {headers: headers};

    this.http.get(AppConfigService.settings.baseApiUrl + this.legendApi + '?floorId=' + this.floorId + '&legendType=' + this.selectedLegendType, options)
      .pipe(
        finalize(() => {
          this.loaderService.hide();
        }),
        takeUntil(this.destroy$)
      ).subscribe(result => {
      this.isLegendLoading = false;
      this.floorPlanLegend = <FloorPlanLegendEntry[]>result;
      this.createDistinctLegend(this.floorPlanLegend, false);
      this.colorizeRooms(false);
    });
  }

  private initializeLegendInformation(legendType: string): void {
    this.isLegendLoading = true;
    const headers: HttpHeaders = new HttpHeaders();
    const options = {headers: headers};

    this.http.get(AppConfigService.settings.baseApiUrl + this.legendApi + '?floorId=' + this.floorId + '&legendType=' + legendType, options)
      .pipe(
        finalize(() => {
          this.loaderService.hide();
        }),
        takeUntil(this.destroy$)
      ).subscribe(result => {
      this.isLegendLoading = false;
      this.floorPlanLegend = <FloorPlanLegendEntry[]>result;
      this.createDistinctLegend(this.floorPlanLegend, true);
      this.colorizeRooms(true);
    });
  }

  private initializeMeasurementUnits(): void {
    const descElement: Element = document.getElementsByTagName('desc')[0];
    if (descElement) {
      this.roomAreaUnit = descElement.getAttribute(this.ROOM_AREA_UNIT_ATTRIBUTE_NAME);
      this.roomPerimeterUnit = descElement.getAttribute(this.ROOM_PERIMETER_UNIT_ATTRIBUTE_NAME);
    }
  }

  private initializePathElements(): void {
    const pathElements = document.getElementsByTagName('path');

    for (let i: number = 0; i < pathElements.length; i++) {
      const pathElement = pathElements[i];
      const area = pathElement.getAttribute(this.ROOM_AREA_ATTRIBUTE_NAME);
      const perimeter = pathElement.getAttribute(this.ROOM_PERIMETER_ATTRIBUTE_NAME);

      if (area || perimeter) {
        pathElement.setAttribute('role', 'button');

        const roomNumber = pathElement.getAttribute(this.ROOM_NUMBER_ATTRIBUTE_NAME);
        pathElement.addEventListener('click', this.clickEvent.bind(this, roomNumber));
        pathElement.addEventListener('keydown', this.keyboardEvent.bind(this, roomNumber));
      }
    }
  }

  private setPathTitle(pathElement: Element, legendEntry?: FloorPlanLegendEntry) {
    const roomNumber = pathElement.getAttribute(this.ROOM_NUMBER_ATTRIBUTE_NAME);
    const roomName = pathElement.getAttribute(this.ROOM_NAME_ATTRIBUTE_NAME);
    const area = pathElement.getAttribute(this.ROOM_AREA_ATTRIBUTE_NAME);
    const perimeter = pathElement.getAttribute(this.ROOM_PERIMETER_ATTRIBUTE_NAME);

    const title = document.createElementNS('http://www.w3.org/2000/svg', 'title');
    let textString = 'Room Name: ' + roomName + '\nRoom Number: ' + roomNumber + '\nArea: ' + area + ' ' + this.roomAreaUnit + '\nPerimeter: ' + perimeter + ' ' + this.roomPerimeterUnit;

    if (legendEntry) {
      textString += '\n' + this.selectedLegendType + ': ' +  legendEntry.key;
    }

    const textNode = document.createTextNode(textString);

    title.appendChild(textNode);

    const existingTitles: HTMLCollectionOf<SVGElement> = pathElement.getElementsByTagNameNS('http://www.w3.org/2000/svg', 'title');
    if (existingTitles.length > 0) {
      pathElement.replaceChild(title, existingTitles[0]);
    } else {
      pathElement.appendChild(title);
    }
  }

  private initializePrintStyle(): void {
    this.printStyle = document.createElement('style');
    this.printStyle.append('@media print { @page { size: A4 landscape; } }');
  }

  private sortLayerInformation(): void {
    this.floorPlanLayers.sort(function (layer1: FloorPlanLayer, layer2: FloorPlanLayer) {
      if (layer1.category !== layer2.category) {
        return layer1.category.localeCompare(layer2.category);
      } else {
        return layer1.name.localeCompare(layer2.name);
      }
    });
  }

  private createDistinctLegend(legend: Array<FloorPlanLegendEntry>, includeAll: boolean): void {
    this.distinctFloorPlanLegend = [];

    for (let i: number = 0; i < legend.length; i++) {
      const occupantLegendEntry: FloorPlanLegendEntry = legend[i];

      if (includeAll || this.isColorable(occupantLegendEntry)) {
        let area: number = 0;
        const pathElement: SVGGraphicsElement = document.querySelector('[data-logicole-room-number="' + occupantLegendEntry.roomNumber + '" i]');
        if (pathElement) {
          area = Number(pathElement.getAttribute(this.ROOM_AREA_ATTRIBUTE_NAME));
        }

        let newOccupant: boolean = true;

        for (let j: number = 0; j < this.distinctFloorPlanLegend.length; j++) {
          if (this.distinctFloorPlanLegend[j].key === occupantLegendEntry.key) {
            newOccupant = false;
            this.distinctFloorPlanLegend[j].area += area;
            break;
          }
        }

        if (newOccupant) {
          occupantLegendEntry.area = area;
          this.distinctFloorPlanLegend.push(occupantLegendEntry);
        }
      }
    }

    this.distinctFloorPlanLegend.sort(function (legendEntry1, legendEntry2) {
      return legendEntry1.key.localeCompare(legendEntry2.key);
    });
  }

  private colorizeRooms(includeAll: boolean): void {
    if (!this.isLegendLoading && !this.isSvgLoading) {
      const groups: NodeListOf<SVGGElement> = document.querySelectorAll('g');

      if (groups.length > 0) {
        for (let i: number = 0; i < groups.length; i++) {
          const group: any = groups[i];
          const groupAttributes = group.attributes;

          for (let j: number = 0; j < groupAttributes.length; j++) {
            const attribute = groupAttributes[j];

            if (attribute.name.endsWith('label') && attribute.value === 'A-AREA-LINE') {
              for (let j: number = 0; j < group.children.length; j++) {
                if (group.children[j].tagName === 'path') {
                  const pathElement: Element = group.children[j];
                  const roomNumber: string = pathElement.getAttribute(this.ROOM_NUMBER_ATTRIBUTE_NAME);
                  const legendEntry: FloorPlanLegendEntry = this.getLegendEntry(roomNumber);

                  this.setPathTitle(pathElement, legendEntry);

                  if (legendEntry && (includeAll || this.isColorable(legendEntry))) {
                    pathElement.setAttribute('tabindex', '0');
                    let patternId: string;
                    for (let i: number = 0; i < this.distinctFloorPlanLegend.length; i++) {
                      if (this.distinctFloorPlanLegend[i].key === legendEntry.key) {
                        patternId = this.distinctFloorPlanLegend[i].color;
                        if (this.distinctFloorPlanLegend[i].pattern) {
                          patternId += '-' + this.distinctFloorPlanLegend[i].pattern;
                        }
                        break;
                      }
                    }

                    group.children[j].style.fill = 'url(#' + patternId + ')';
                  } else {
                    pathElement.removeAttribute('tabindex');
                    group.children[j].style.fill = this.DEFAULT_SPACE_FILL;
                  }
                }
              }

              // Move colored layer to the first element so everything else is on top
              const groupParent = group.parentElement;
              groupParent.insertBefore(group, groupParent.firstChild);
            }
          }
        }

        this.isLoading = false;
      }
    }
  }

  private isColorable(legendEntry: FloorPlanLegendEntry): boolean {
    return legendEntry &&
      ((!this.roomNumbers || this.roomNumbers.indexOf(legendEntry.roomNumber) > -1) &&
        (!this.legendFilter || legendEntry.key.toUpperCase().indexOf(this.legendFilter.toUpperCase()) > -1));
  }

  private goToEquipmentDetails(roomNumber: string): void {
    if (roomNumber) {
      let headers: HttpHeaders = new HttpHeaders();
      headers = headers.append(ApiConstants.LC_CALLER_HANDLES_ERR, ApiConstants.LC_CALLER_HANDLES_ERR);
      const options = {headers: headers};

      this.http.get(AppConfigService.settings.baseApiUrl + this.roomMetadataApi + '?facilityId=' + this.facilityId + '&identifier=' + roomNumber, options)
        .pipe(
          finalize(() => {
            this.loaderService.hide();
          }),
          takeUntil(this.destroy$)
        ).subscribe(result => {
        if (result) {
          const roomMetadata: RoomMetadata = <RoomMetadata>result;
          this.stateNavigationService.navigateToStateWithDataParameters(
            RouteConstants.EQUIPMENT_RECORDS,
            {searchRoomId: roomMetadata.roomId, searchRoomNumber: roomMetadata.roomNumber},
            true);
        }
      }, () => {
        this.notificationService.errorMsg('Room not found.');
      });
    } else {
      this.notificationService.errorMsg('Room not found.');
    }
  }

  private goToFacilityDetails(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(
      RouteConstants.REAL_PROPERTY_FACILITY_VIEW,
      {searchFacilityId: this.facilityId},
      true);
  }

  private goToFloorDetails(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(
      RouteConstants.REAL_PROPERTY_FACILITY_VIEW,
      {searchFacilityId: this.facilityId, searchFloorId: this.floorId, searchShowFloorTab: true},
      true);
  }

  private goToProjectDetails(roomNumber: string): void {
    if (roomNumber) {
      let headers: HttpHeaders = new HttpHeaders();
      headers = headers.append(ApiConstants.LC_CALLER_HANDLES_ERR, ApiConstants.LC_CALLER_HANDLES_ERR);
      const options = {headers: headers};

      this.http.get(AppConfigService.settings.baseApiUrl + this.roomMetadataApi + '?facilityId=' + this.facilityId + '&identifier=' + roomNumber, options)
        .pipe(
          finalize(() => {
            this.loaderService.hide();
          }),
          takeUntil(this.destroy$)
        ).subscribe(result => {
        if (result) {
          const roomMetadata: RoomMetadata = <RoomMetadata>result;
          this.stateNavigationService.navigateToStateWithDataParameters(
            RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT,
            {searchRoomId: roomMetadata.roomId, searchRoomNumber: roomMetadata.roomNumber},
            true);
        }
      }, () => {
        this.notificationService.errorMsg('Room not found.');
      });
    } else {
      this.notificationService.errorMsg('Room not found.');
    }
  }

  private goToRequirementDetails(roomNumber: string): void {
    if (roomNumber) {
      let headers: HttpHeaders = new HttpHeaders();
      headers = headers.append(ApiConstants.LC_CALLER_HANDLES_ERR, ApiConstants.LC_CALLER_HANDLES_ERR);
      const options = {headers: headers};

      this.http.get(AppConfigService.settings.baseApiUrl + this.roomMetadataApi + '?facilityId=' + this.facilityId + '&identifier=' + roomNumber, options)
        .pipe(
          finalize(() => {
            this.loaderService.hide();
          }),
          takeUntil(this.destroy$)
        ).subscribe(result => {
        if (result) {
          const roomMetadata: RoomMetadata = <RoomMetadata>result;
          this.stateNavigationService.navigateToStateWithDataParameters(
            RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT,
            {searchRoomId: roomMetadata.roomId, searchRoomNumber: roomMetadata.roomNumber},
            true);
        }
      }, () => {
        this.notificationService.errorMsg('Room not found.');
      });
    } else {
      this.notificationService.errorMsg('Room not found.');
    }
  }

  private goToSpaceDetails(roomNumber: string): void {
    if (roomNumber) {
      let headers: HttpHeaders = new HttpHeaders();
      headers = headers.append(ApiConstants.LC_CALLER_HANDLES_ERR, ApiConstants.LC_CALLER_HANDLES_ERR);
      const options = {headers: headers};

      this.http.get(AppConfigService.settings.baseApiUrl + this.roomMetadataApi + '?facilityId=' + this.facilityId + '&identifier=' + roomNumber, options)
        .pipe(
          finalize(() => {
            this.loaderService.hide();
          }),
          takeUntil(this.destroy$)
        ).subscribe(result => {
        if (result) {
          const roomMetadata: RoomMetadata = <RoomMetadata>result;
          this.stateNavigationService.navigateToStateWithDataParameters(
            RouteConstants.REAL_PROPERTY_SPACE_VIEW,
            {searchRoomId: roomMetadata.roomId},
            true);
        }
      }, () => {
        this.notificationService.errorMsg('Room not found.');
      });
    } else {
      this.notificationService.errorMsg('Room not found.');
    }
  }

  private goToWorkOrderDetails(roomNumber: string): void {
    if (roomNumber) {
      let headers: HttpHeaders = new HttpHeaders();
      headers = headers.append(ApiConstants.LC_CALLER_HANDLES_ERR, ApiConstants.LC_CALLER_HANDLES_ERR);
      const options = {headers: headers};

      this.http.get(AppConfigService.settings.baseApiUrl + this.roomMetadataApi + '?facilityId=' + this.facilityId + '&identifier=' + roomNumber, options)
        .pipe(
          finalize(() => {
            this.loaderService.hide();
          }),
          takeUntil(this.destroy$)
        ).subscribe(result => {
        if (result) {
          const roomMetadata: RoomMetadata = <RoomMetadata>result;
          this.stateNavigationService.navigateToStateWithDataParameters(
            RouteConstants.WORK_ORDER_SEARCH,
            {searchRoomId: roomMetadata.roomId, searchRoomNumber: roomMetadata.roomNumber, filterScheduled: true},
            true);
        }
      }, () => {
        this.notificationService.errorMsg('Room not found.');
      });
    } else {
      this.notificationService.errorMsg('Room not found.');
    }
  }

  private getLegendEntry(roomNumber: string): FloorPlanLegendEntry {
    for (let i: number = 0; i < this.floorPlanLegend.length; i++) {
      const legendEntry: FloorPlanLegendEntry = this.floorPlanLegend[i];

      if (legendEntry.roomNumber === roomNumber) {
        return legendEntry;
      }
    }

    return null;
  }

  private showRoomMetadata(roomNumber: string): void {
    let headers: HttpHeaders = new HttpHeaders();
    headers = headers.append(ApiConstants.LC_CALLER_HANDLES_ERR, ApiConstants.LC_CALLER_HANDLES_ERR);
    const options = {headers: headers};

    this.http.get(AppConfigService.settings.baseApiUrl + this.roomMetadataApi + '?facilityId=' + this.facilityId + '&identifier=' + roomNumber, options)
      .pipe(
        finalize(() => {
          this.loaderService.hide();
        }),
        takeUntil(this.destroy$)
      ).subscribe(result => {
      if ((<RoomMetadata> result).roomNumber) {
        this.selectedRoomMetadata = <RoomMetadata> result;
      } else {
        this.selectedRoomMetadata = null;
        this.roomMetadataMessage = 'Room data not found.';
      }
    }, () => {
      this.selectedRoomMetadata = null;
      this.roomMetadataMessage = 'Room data not found.';
    });
  }

  private initializePrintView(): void {
    if (this.isFullScreenMode) {
      this.printArea = document.createElement('div');
      this.printArea.style.display = 'none';
      this.printArea.classList.add('print-area');

      const printSvg: HTMLElement = document.createElement('div');
      printSvg.classList.add('h-100');
      printSvg.classList.add('w-100');
      printSvg.innerHTML = this.drawingControl.mainSvgContainer.nativeElement.innerHTML;

      const viewBox: any = this.drawingControl.mainSvg.getSizes().viewBox;
      const realZoom: number = this.drawingControl.mainSvg.getSizes().realZoom;
      let widthScale: number = (viewBox.width * realZoom) / this.drawingControl.mainSvg.getSizes().width;
      let heightScale: number = (viewBox.height * realZoom) / this.drawingControl.mainSvg.getSizes().height;
      let x: number = this.drawingControl.mainSvg.getPan().x / realZoom * widthScale + viewBox.x;
      let y: number = this.drawingControl.mainSvg.getPan().y / realZoom * heightScale + viewBox.y;

      if (viewBox.width < this.drawingControl.mainSvg.getSizes().width) {
        widthScale = (this.drawingControl.mainSvg.getSizes().width * realZoom) / viewBox.width;
        x = viewBox.x / realZoom * widthScale + this.drawingControl.mainSvg.getPan().x;
      }

      if (viewBox.height < this.drawingControl.mainSvg.getSizes().height) {
        heightScale = (this.drawingControl.mainSvg.getSizes().height * realZoom) / viewBox.height;
        y = viewBox.y / realZoom * heightScale + this.drawingControl.mainSvg.getPan().y;
      }

      const transformMatrix: string = 'matrix(' + widthScale + ' 0 0 ' + heightScale + ' ' + x + ' ' + y + ')';

      printSvg.getElementsByTagName('svg')[0].setAttribute('viewBox', viewBox.x + ' ' + viewBox.y + ' ' + viewBox.width + ' ' + viewBox.height);
      printSvg.getElementsByTagName('svg')[0].setAttribute('height', '100%');
      printSvg.getElementsByTagName('svg')[0].setAttribute('width', '100%');
      printSvg.getElementsByClassName('svg-pan-zoom_viewport')[0].setAttribute('transform', transformMatrix);
      printSvg.getElementsByClassName('svg-pan-zoom_viewport')[0].removeAttribute('style');

      const printLegend: HTMLElement = document.createElement('div');
      printLegend.classList.add('h-100');
      printLegend.classList.add('w-100');
      printLegend.classList.add('bg-white');
      printLegend.innerHTML = this.svgLegend.nativeElement.innerHTML;

      this.printArea.appendChild(printSvg);
      this.printArea.appendChild(printLegend);
      document.body.appendChild(this.printArea);
    }
  }

  private destroyPrintView(): void {
    if (this.isFullScreenMode) {
      this.printArea.remove();
    }
  }
}
