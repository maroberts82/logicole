import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {FloorService} from '../../../../../services/floor.service';
import {LcHeaderButton} from '@lc-common-components';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SpaceService} from '../../../../../services/space.service';
import {StateNavigationService} from '../../../../../../../services/state-navigation.service';
import {LoggerService} from '@lc-logger-service';
import {RoomDiscrepancy} from '../../../../models/room-discrepancy.model';
import {DrawingService} from '../../../../../services/drawing.service';
import {Room} from '../../../../models/space.model';
import {UtilService} from '../../../../../../../services/util.service';
import {FloorPlanApiService} from '../../../../../../../services/floor-plan-api.service';
import {FloorPlanDiscrepancy} from '../../../../models/floor-plan-discrepancy.model';
import {DrawingDiscrepancyTableComponent} from '../drawing-discrepancy-table/drawing-discrepancy-table.component';
import {PermissionService} from '../../../../../../../services/permission.service';

@Component({
  selector: 'lc-drawing-discrepancy-pane',
  templateUrl: './drawing-discrepancy-pane.component.html'
})
export class DrawingDiscrepancyPaneComponent implements OnInit, OnDestroy {

  @ViewChild('sizeDifferentTable', {static: true})
  public sizeDifferentTable: DrawingDiscrepancyTableComponent;

  @ViewChild('noDatabaseTable', {static: true})
  public noDatabaseTable: DrawingDiscrepancyTableComponent;

  @ViewChild('noFloorPlanTable', {static: true})
  public noFloorPlanTable: DrawingDiscrepancyTableComponent;

  @ViewChild('multipleRoomAssignmentsTable', {static: true})
  public multipleRoomAssignmentsTable: DrawingDiscrepancyTableComponent;

  public floorPlanDiscrepancy: FloorPlanDiscrepancy = new FloorPlanDiscrepancy();

  public readonly SIZE_DISCREPANCY_DESCRIPTION: string = 'Size different';
  public readonly NO_FLOOR_PLAN_DISCREPANCY_DESCRIPTION: string = 'Not found in floor plan';
  public readonly NO_DATABASE_DISCREPANCY_DESCRIPTION: string = 'Not found in database';
  public readonly UNRESOLVED_ROOMS_IN_FLOOR_PLAN_DESCRIPTION: string = 'Unresolved rooms in floor plan';

  public findDiscrepanciesElement: string = ElementConstants.REAL_PROPERTY_DRAWING_FIND_DISCREPANCIES;

  public acceptSizeDiscrepanciesHeaderButton: LcHeaderButton = {
    text: 'Accept Size Discrepancies',
    actionId: 'acceptSizeDiscrepancies',
    icon: 'fas fa-eye'
  };

  public addRoomsHeaderButton: LcHeaderButton = {
    text: 'Add Rooms',
    actionId: 'addRooms',
    icon: 'fas fa-plus'
  };

  public sizeDifferentHeaderButtons: LcHeaderButton[] = [];
  public noDatabaseHeaderButtons: LcHeaderButton[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private drawingService: DrawingService,
              private floorPlanApiService: FloorPlanApiService,
              private floorService: FloorService,
              private logger: LoggerService,
              private permissionService: PermissionService,
              private spaceService: SpaceService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_DRAWING_ACCEPT_SIZE_DISCREPANCIES)) {
      this.sizeDifferentHeaderButtons.push(this.acceptSizeDiscrepanciesHeaderButton);
    }

    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_DRAWING_ADD_ROOM_DISCREPANCIES)) {
      this.noDatabaseHeaderButtons.push(this.addRoomsHeaderButton);
    }

    this.loadDiscrepancies();
    this.subscribeToRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadDiscrepancies(): void {
    this.floorPlanApiService.getDiscrepanciesForFloor(this.floorService.selectedFloor.id, null)
      .pipe(takeUntil(this.destroy$))
      .subscribe(floorPlanDiscrepancy => {
        if (floorPlanDiscrepancy) {
          this.floorPlanDiscrepancy = floorPlanDiscrepancy;

          this.sizeDifferentTable.loadDiscrepancies();
          this.noDatabaseTable.loadDiscrepancies();
          this.noFloorPlanTable.loadDiscrepancies();
          this.multipleRoomAssignmentsTable.loadDiscrepancies();
        }
      });
  }

  public findDiscrepancies(): void {
    this.floorPlanApiService.findDiscrepanciesForFloor(this.floorService.selectedFloor.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.loadDiscrepancies();
      });
  }

  public headerButtonClicked(event: any): void {
    switch (event.actionId) {
      case 'acceptSizeDiscrepancies':
        this.acceptSizeDiscrepancies(event.roomDiscrepancies);
        break;
      case 'addRooms':
        this.addRooms(event.roomDiscrepancies);
        break;
      default:
        this.logger.error(`No action defined for '${event.actionId}'`);
    }
  }

  private acceptSizeDiscrepancies(roomDiscrepancies: Array<RoomDiscrepancy>): void {
    const acceptedFloorPlanDiscrepancies: FloorPlanDiscrepancy = new FloorPlanDiscrepancy();
    acceptedFloorPlanDiscrepancies.floorId = this.floorPlanDiscrepancy.floorId;
    acceptedFloorPlanDiscrepancies.roomDiscrepancies = roomDiscrepancies;

    this.floorPlanApiService.acceptSizeDiscrepancies(acceptedFloorPlanDiscrepancies)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.loadDiscrepancies();
      });
  }

  private addRooms(roomDiscrepancies: Array<RoomDiscrepancy>): void {
    this.drawingService.selectedFloorPlanDiscrepancy = new FloorPlanDiscrepancy();
    this.drawingService.selectedFloorPlanDiscrepancy.floorId = this.floorPlanDiscrepancy.floorId;
    this.drawingService.selectedFloorPlanDiscrepancy.roomDiscrepancies = [];

    this.drawingService.selectedDiscrepancyRooms = [];

    for (let i: number = 0; i < roomDiscrepancies.length; i++) {
      const roomDiscrepancy: RoomDiscrepancy = roomDiscrepancies[i];

      const room: Room = new Room();
      room.identifier = roomDiscrepancy.roomNumber;
      room.localName = roomDiscrepancy.localName;
      room.siteRef = this.drawingService.selectedDrawingSummary.siteRef;
      room.facilityRef = this.drawingService.selectedDrawingSummary.facilityRef;
      room.floorRef = this.drawingService.selectedDrawingSummary.floorRef;
      room.isRecordActive = true;

      room.measurement.size = roomDiscrepancy.floorPlanArea;
      room.measurement.perimeter = roomDiscrepancy.floorPlanPerimeter;
      room.measurement.sizeUnit = roomDiscrepancy.floorPlanAreaUnit;
      room.measurement.perimeterUnit = roomDiscrepancy.floorPlanPerimeterUnit;

      this.drawingService.selectedDiscrepancyRooms.push(room);
    }

    this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_DRAWING_ADD_ROOMS);
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.spaceService.refreshDiscrepanciesRequired$,
      this.findDiscrepancies.bind(this));
  }
}
