import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkOrdersService} from '../../services/work-orders.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {RoomSummary} from '../../../real-property/space/models/room-summary.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {WorkOrder} from '../../models/work-order.model';
import {Zone} from 'app/home/real-property/space/models/zone.model';

@Component({
  selector: 'lc-work-order-space-tab-content',
  templateUrl: './work-order-space-tab-content.component.html'
})
export class WorkOrderSpaceTabContentComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean = false;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public locationCardCollapsed: boolean = false;

  private EDIT_SPACES_ACTION_ID = 'editSpaces';
  private CANCEL_EDIT_SPACES_ACTION_ID = 'cancelEditSpaces';
  private SAVE_SPACES_ACTION_ID = 'saveSpaces';

  private editSpacesHeaderButton: LcHeaderButton = {
    actionId: this.EDIT_SPACES_ACTION_ID,
    text: 'Edit',
    icon: 'fas fa-pencil-alt',
    isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'Edit Room Selections',
      placement: 'right',
      ariaLabel: 'Edit Room Selections'
    }
  };
  private cancelEditHeaderButton: LcHeaderButton = {
    actionId: this.CANCEL_EDIT_SPACES_ACTION_ID,
    text: 'Cancel',
    icon: 'fas fa-times',
    tooltipSettings: {
      text: 'Cancel Room Edit',
      placement: 'right',
      ariaLabel: 'Cancel Room Edit'
    }
  };
  private saveSpacesHeaderButton: LcHeaderButton = {
    actionId: this.SAVE_SPACES_ACTION_ID,
    text: 'Save',
    icon: 'fas fa-save',
    tooltipSettings: {
      text: 'Save Room Selections',
      placement: 'right',
      ariaLabel: 'Save Room Selections'
    }
  };

  @ViewChild('spacesDataWrapper')
  public spacesDataWrapperComponent: LcDataWrapperComponent;
  public spacesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'spacesDataWrapper',
    title: 'Rooms',
    isInnerObject: true,
    dataFields: [
      {name: 'roomNumber', label: 'Room Number', sortable: true, filterable: true},
      {name: 'roomName', label: 'Room Name', sortable: true, filterable: true},
      {name: 'floorNumber', label: 'Floor', sortable: true, filterable: true},
      {name: 'roomType', label: 'Room Type', sortable: true, filterable: true},
      {name: 'categoryCode', label: 'Room Code', sortable: true, filterable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true},
      {name: 'primaryDepartmentDisplay', label: 'Department ID - Name', sortable: true, filterable: true},
      {name: 'primaryOrganizationDisplay', label: 'Service ID - Name', sortable: true, filterable: true},
      {name: 'primaryRoomSize', label: 'Room Size (Primary)', sortable: true, filterable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    headerButtons: [],
    isCollapsible: true
  };

  @ViewChild('zonesDataWrapper')
  public zonesDataWrapperComponent: LcDataWrapperComponent;
  public zoneDataWrapperSettings: LcDataWrapperSettings = {
    id: 'zoneDataWrapper',
    title: 'All Zones',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 5},
    isInnerObject: true,
    dataFields: [
      {name: 'name', label: 'Zone Name', sortable: true, filterable: true},
      {name: 'zoneTypeRef.name', label: 'Zone Type', sortable: true, filterable: true},
      {name: 'description', label: 'Zone Description', sortable: true, filterable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Zone Name'},
        {name: 'zoneTypeRef.name', label: 'Zone Type'},
        {name: 'description', label: 'Zone Description'},
        {name: 'facilityRef.name', label: 'Facility Name'}
      ],
      sortDirection: '-',
      defaultSortField: 'name'
    },
    headerButtons: []
  };

  public spaceDetailsBeingEdited: boolean = false;
  public roomsBeingEdited = false;
  public hasRoomManagementPermission: boolean = false;
  public hasViewSelectedRoomPermission: boolean = false;
  public hasSpacePermission: boolean = false;
  public hasZonePermission: boolean = false;
  public displayRooms: RoomSummary[] = [];
  public originalAssignedRooms: RoomSummary[] = [];
  public allAvailableRooms: RoomSummary[];
  public areAllRoomsSelected: boolean;

  public zonesExpanded = true;
  public zonesBeingEdited = false;
  public displayZones: Zone[] = [];
  public originalZones: Zone[] = [];
  public allAvailableZones: Zone[] = [];
  public areAllZonesSelected: boolean;

  public isDataLoaded: boolean = false;

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public workOrderService: WorkOrdersService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.watchLookupAssets();
    this.updatePermissions();
    this.subscribeToZoneRefresh();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes) {
      if (changes.workOrder && this.isDataLoaded) {
        this.loadData();
      }
      if (changes.isEditDisabled && !changes.isEditDisabled.isFirstChange()) {
        this.editSpacesHeaderButton.isDisabled = changes.isEditDisabled.currentValue;
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadData(): void {
    this.isDataLoaded = true;
    this.loadRooms(this.workOrder.facilityRef.id);
    this.populateRoomList();
    this.loadZones(this.workOrder.facilityRef.id);
    this.populateZoneList();
  }

  private subscribeToZoneRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updateZones$,
      this.populateZoneList.bind(this));
  }

  private watchLookupAssets(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.processSpaceAddition$,
      this.processRoomAdditionsFromAsset.bind(this));
  }

  private processRoomAdditionsFromAsset(): void {
    this.populateRoomList();
  }

  public populateRoomList(): void {
    this.displayRooms = [];
    this.originalAssignedRooms = [];
    if (this.workOrder.spaceRefs.length > 0) {
      const roomIds: string[] = [];
      this.workOrder.spaceRefs.forEach(spaceRef => {
        if (spaceRef && spaceRef.id) {
          roomIds.push(spaceRef.id);
        }
      });
      if (roomIds.length > 0) {
        this.workOrderService.getRoomSummariesByIds(roomIds)
          .pipe(takeUntil(this.destroy$))
          .subscribe(rooms => {
            this.originalAssignedRooms = rooms;
            this.spacesDataWrapperComponent.populateDataList(this.originalAssignedRooms);
          });
      }
    }
  }

  public populateZoneList() {
    this.displayZones = [];
    this.originalZones = [];
    if (this.workOrder.zoneRefs && this.workOrder.zoneRefs.length > 0) {
      const zoneIds: string[] = [];
      this.workOrder.zoneRefs.forEach(zoneRef => {
        zoneIds.push(zoneRef.id);
      });
      if (zoneIds.length > 0) {
        this.workOrderService.getZonesByIds(zoneIds)
          .pipe(takeUntil(this.destroy$))
          .subscribe(zones => {
            this.originalZones = zones;
            this.zonesDataWrapperComponent.populateDataList(this.originalZones);
          });
      }
    }
  }

  public onViewDetails(event, room: RoomSummary): void {
    event.preventDefault();
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_SPACE_VIEW, {searchRoomId: room.id});
  }

  public editSpaceDetails(): void {
    this.workOrderService.editWorkOrder = new WorkOrder(this.workOrder);
    this.spaceDetailsBeingEdited = true;
    this.editTriggered.emit(true);
  }

  public cancelEditSpaceDetails(): void {
    this.spaceDetailsBeingEdited = false;
    this.editTriggered.emit(false);
  }

  public saveSpaceDetails(): void {
    this.workOrderService.updateSpaceDetails().pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.workOrder = workOrder;
      this.spaceDetailsBeingEdited = false;
      this.notificationService.successMsg('Work Order space details saved successfully');
      this.editTriggered.emit(false);
      this.workOrderService.refreshOtherLocation$.next(true);
    });
  }

  private cancelEditSpaces(): void {
    this.resetSpacesButtons();
    this.spacesDataWrapperComponent.populateDataList(this.originalAssignedRooms);
    this.roomsBeingEdited = false;
    this.editTriggered.emit(false);
  }

  public editZones(): void {
    this.workOrderService.editWorkOrder = new WorkOrder(this.workOrder);
    this.allAvailableZones.forEach(zone => zone['selected'] = this.workOrderService.isZoneInList(zone, this.workOrder.zoneRefs));
    this.zonesDataWrapperComponent.populateDataList(this.allAvailableZones);
    this.zonesBeingEdited = true;
    this.zonesExpanded = true;
    this.areAllZonesSelected = false;
    this.zonesDataWrapperComponent.showRefresh = false;
    this.editTriggered.emit(true);
  }

  public saveZones(): void {
    this.workOrderService.updateZones().pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.zonesBeingEdited = false;
        this.zonesDataWrapperComponent.showRefresh = true;
      })
    ).subscribe(workOrder => {
      this.workOrder = workOrder;
      this.loadZones(this.workOrder.facilityRef.id);
      this.populateZoneList();
      this.notificationService.successMsg('Work order zone information saved successfully');
      this.editTriggered.emit(false);
    });
  }

  public cancelEditZones(): void {
    this.workOrderService.editWorkOrder.zoneRefs = [];
    this.workOrder.zoneRefs = [];
    this.originalZones.forEach(originalZone => {
      this.workOrder.zoneRefs.push(this.workOrderService.mapZoneToZoneRef(originalZone));
    });
    this.zonesDataWrapperComponent.populateDataList(this.originalZones);
    this.zonesBeingEdited = false;
    this.zonesDataWrapperComponent.showRefresh = true;
    this.editTriggered.emit(false);
  }

  private resetSpacesButtons(): void {
    this.removeHeaderButton(this.saveSpacesHeaderButton);
    this.removeHeaderButton(this.cancelEditHeaderButton);
    this.addHeaderButton(this.editSpacesHeaderButton);
  }

  private editSpaces(): void {
    this.removeHeaderButton(this.editSpacesHeaderButton);
    this.addHeaderButton(this.saveSpacesHeaderButton);
    this.addHeaderButton(this.cancelEditHeaderButton);
    this.workOrderService.editWorkOrder = this.utilService.deepCopy(this.workOrder);
    this.allAvailableRooms.forEach(room => room['selected'] = this.workOrderService.isRoomInList(room, this.originalAssignedRooms));
    this.spacesDataWrapperComponent.populateDataList(this.allAvailableRooms);
    this.roomsBeingEdited = true;
    this.editTriggered.emit(true);
  }

  private saveSpaces(): void {
    this.workOrderService.updateSpaces().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.roomsBeingEdited = false)
    ).subscribe(workOrder => {
      this.workOrder = workOrder;
      this.resetSpacesButtons();
      this.displayRooms = [];
      this.populateRoomList();
      this.notificationService.successMsg('Work order space information saved successfully');
      this.editTriggered.emit(false);
    });
  }

  private loadRooms(facilityId: string): void {
    this.allAvailableRooms = [];
    this.workOrderService.getRoomSummariesByFacilityId(facilityId).pipe(
      takeUntil(this.destroy$)
    ).subscribe(roomSummaries => {
      this.allAvailableRooms = roomSummaries;
    });
  }

  private loadZones(facilityId: string): void {
    this.allAvailableZones = [];
    this.workOrderService.getZonesByFacilityId(facilityId).pipe(
      takeUntil(this.destroy$)
    ).subscribe(zones => {
      this.allAvailableZones = zones;
    });
  }

  public onSelectAllRoomsSwitchClick(): void {
    this.allAvailableRooms.forEach(room => {
      room['selected'] = this.areAllRoomsSelected;
      this.onRoomSelectedChange(room.id, this.areAllRoomsSelected);
    });
  }

  public onRoomSelectedChange(roomId: string, selected: boolean): void {
    if (selected) {
      const roomSummary = this.allAvailableRooms.find(room => room.id === roomId);
      this.workOrderService.addRoomToEditWorkOrder(roomSummary);
    } else {
      this.workOrderService.removeRoomFromEditWorkOrder(roomId);
    }
  }

  public onSelectAllZonesSwitchClick(): void {
    this.displayZones.forEach(zone => {
      zone['selected'] = this.areAllZonesSelected;
      this.onZoneSelectedChange(zone.id, this.areAllZonesSelected);
    });
  }

  public onZoneSelectedChange(id: string, selected: boolean): void {
    if (selected) {
      const zone = this.allAvailableZones.find(zone => zone.id === id);
      if (!this.workOrderService.isZoneInList(zone, this.workOrder.zoneRefs)) {
        this.workOrderService.editWorkOrder.zoneRefs.push(this.workOrderService.mapZoneToZoneRef(zone));
      }
    } else {
      const zoneRefIndex = this.workOrderService.editWorkOrder.zoneRefs.findIndex(zoneRef => zoneRef.id === id);
      this.workOrderService.editWorkOrder.zoneRefs.splice(zoneRefIndex, 1);
      this.areAllZonesSelected = false;
    }
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.spacesDataWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.spacesDataWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public onSpacesHeaderButtonClick(actionId: string): void {
    if (actionId === this.EDIT_SPACES_ACTION_ID) {
      if (this.isEditDisabled) {
        this.notificationService.warningMsg('Cannot edit while another area is being edited');
        return;
      }
      this.editSpaces();
    } else if (actionId === this.SAVE_SPACES_ACTION_ID) {
      this.saveSpaces();
    } else if (actionId === this.CANCEL_EDIT_SPACES_ACTION_ID) {
      this.cancelEditSpaces();
    }
  }

  public refreshCurrentWorkOrder(): void {
    this.workOrderService.findById(this.workOrder.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((workOrder) => {
        this.workOrder = workOrder;
        this.workOrderService.editWorkOrder = null;
        this.loadRooms(this.workOrder.facilityRef.id);
        this.populateRoomList();
        this.loadZones(this.workOrder.facilityRef.id);
        this.populateZoneList();
      });
  }

  private updatePermissions(): void {
    this.hasViewSelectedRoomPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_VIEW);
    this.hasRoomManagementPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_ROOMS_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;
    this.hasSpacePermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_SPACE_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;
    this.hasZonePermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_ZONE_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;

    this.spacesDataWrapperSettings.headerButtons = [];

    if (this.hasRoomManagementPermission) {
      this.editSpacesHeaderButton.isDisabled = this.isEditDisabled;
      this.addHeaderButton(this.editSpacesHeaderButton);
    }
  }
}
