import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {ElementConstants, RouteInfo} from '@lc-constants/*';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {SpaceRef} from '../../space/models/space-ref.model';
import {RoomSummary} from '../../space/models/room-summary.model';
import {UtilService} from '../../../../services/util.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {FacilityRef} from '../../models/facility-ref.model';
import {PermissionService} from '../../../../services/permission.service';
import {SpaceService} from '../../services/space.service';

@Component({
  selector: 'lc-room-selection-control',
  templateUrl: './lc-room-selection-control.component.html'
})
export class LcRoomSelectionControlComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public newRecord: boolean = false;
  @Input() public parentRecordId: string;
  @Input() public panelCollapsed: boolean = false;
  @Input() public facilityRefs: FacilityRef[] = [];
  @Input() public spaceRefs: SpaceRef[] = [];
  @Input() public isParentRecordBeingEdited: boolean = true;
  @Input() private navigateToOnMissingParentRecord: RouteInfo;
  @Input() private editPermission: string;

  /*
    The following output properties are for sending back information about the state of the control:

      isEditingZonesChangedEvent: sends back a boolean indicating whether or not the the control is
                                  in edit mode so that the other panels can be enabled/disabled.
      saveZonesEvent:             sends back the spaceRefs that are being selected. Because the save
                                  method may be different for each type of parent record (e.g.,
                                  project or requirement, etc.), the parent record does the saving.
                                  For example, in the declaration for the control in the parent HTML
                                  component, you would have a parameter like this:

                                    (saveRoomEvent)="saveRooms($event)"

                                  And then in the .ts file for the parent component, you would have
                                  a method to do the save:

                                    public saveRoom(spaceRefs) {
                                      this.requirementsService.saveRequirementZones(spaceRefs);
                                    }
  */

  @Output() private isEditingRoomsChangedEvent = new EventEmitter<boolean>();
  @Output() private saveRoomsEvent = new EventEmitter<SpaceRef[]>();

  public isEditingRooms: boolean = false;
  public loadingRooms: boolean = false;
  public isAllSelected: boolean = false;
  public hasEditRoomsPermission = false;
  public canViewSelectedRooms = false;
  public rooms: RoomSummary[] = [];
  public allAvailableRooms: RoomSummary[] = [];
  public currentAvailableRooms: RoomSummary[] = [];
  public selectedRooms: RoomSummary[] = [];

  @ViewChild('availableRoomsTableWrapper')
  public availableRoomsTableWrapperComponent: LcDataWrapperComponent;
  public availableRoomsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableRoomsTableWrapper',
    title: 'All Rooms',
    dataFields: [
      {name: 'roomNumber', label: 'Room Number', sortable: true, filterable: true, exportable: true},
      {name: 'roomName', label: 'Room Name', sortable: true, filterable: true, exportable: true},
      {name: 'floorNumber', label: 'Floor', sortable: true, filterable: true, exportable: true},
      {name: 'currentRoomType', label: 'Room Type', sortable: true, filterable: true, exportable: true},
      {name: 'currentCode', label: 'Room Code', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'primaryDepartmentDisplay', label: 'Department ID - Name', sortable: true, filterable: true, exportable: true},
      {name: 'primaryOrganizationDisplay', label: 'Service ID - Name', sortable: true, filterable: true, exportable: true},
      {name: 'primaryRoomSize', label: 'Room Size (Primary)', sortable: true, filterable: true, exportable: true},
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };
  public availableRoomsPagingSelections: number[] = [10, 25, 50, 75, 100];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private spaceService: SpaceService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
    this.setIsEditingRooms(false);
  }

  public ngOnInit(): void {
    if (this.utilService.isNullOrEmpty(this.parentRecordId)) {
      this.navigationService.navigateTo(this.navigateToOnMissingParentRecord);
    }
    this.canViewRoomDetails();
    this.hasEditRoomsPermission = this.permissionService.checkElements(this.editPermission);
    this.populateRoomList();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public canViewRoomDetails() {
    this.canViewSelectedRooms = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_VIEW);
  }

  private setIsEditingRooms(isEditingRooms) {
    this.isEditingRooms = isEditingRooms;
    this.isEditingRoomsChangedEvent.emit(isEditingRooms);
  }

  public cancelEditRooms(): void {
    this.setIsEditingRooms(false);
  }

  public editRooms(): void {
    this.setIsEditingRooms(true);
    this.panelCollapsed = false;
    this.selectedRooms = [];
    this.loadRooms();
  }

  public populateRoomList() {
    this.rooms = [];
    if (this.spaceRefs) {
      if (this.spaceRefs.length > 0) {
        this.loadingRooms = true;
        const roomIds: string[] = [];
        this.spaceRefs.forEach(spaceRef => {
          roomIds.push(spaceRef.id);
        });
        if (roomIds.length > 0) {
          this.spaceService.getRoomSummariesByIds(roomIds)
            .pipe(
              takeUntil(this.destroy$),
              finalize(() => this.loadingRooms = false)
            )
            .subscribe(rooms => {
              rooms.forEach(room => this.rooms.push(new RoomSummary(room)));
            });
        } else {
          this.rooms = [];
          this.loadingRooms = false;
        }
      }
    }
  }

  public loadRooms(): void {
    const facilityIds: string[] = [];
    this.allAvailableRooms = [];

    if (this.facilityRefs.length > 0) {
      this.facilityRefs.forEach(facilityRef => {
        if (!this.utilService.isNullOrEmpty(facilityRef)) {
          facilityIds.push(facilityRef.id);
        }
      });

      if (facilityIds.length > 0) {
        this.loadingRooms = true;
        this.spaceService.getRoomSummariesByFacilityIds(facilityIds)
          .pipe(
            takeUntil(this.destroy$),
            finalize(() => this.loadingRooms = false)
          )
          .subscribe(rooms => {
            rooms.forEach(room => this.allAvailableRooms.push(new RoomSummary(room)));

            this.setSelectedRooms();

            this.allAvailableRooms
              .filter(availableRoom => this.selectedRooms
                .find(selectedRoom => selectedRoom.id === availableRoom.id)
              )
              .forEach(foundRoom => {
                foundRoom.selected = true;
              });

            this.availableRoomsTableWrapperComponent.populateDataList(this.allAvailableRooms);
            this.isAllSelected = false;
          });
      }
    }
  }

  public setSelectedRooms(): void {
    if (this.utilService.isArrayNullOrEmpty(this.rooms)) {
      return;
    }

    for (let i = 0; i < this.rooms.length; i++) {
      const index: number = this.selectedRooms.findIndex(x => x.id === this.rooms[i].id);
      if (index === -1) {
        const room: RoomSummary = new RoomSummary(this.rooms[i]);
        this.selectedRooms.push(room);
      }
    }
  }

  public saveRooms(): void {
    // Convert RoomSummary[] to SpaceRef[]
    const roomsToSave: SpaceRef[] = [];
    if (this.selectedRooms.length > 0) {
      for (let i = 0; i < this.selectedRooms.length; i++) {
        const ref: SpaceRef = new SpaceRef();
        ref.id = this.selectedRooms[i].id;
        ref.identifier = this.selectedRooms[i].roomNumber;
        ref.localName = this.selectedRooms[i].roomName;
        roomsToSave.push(ref);
      }
    }
    this.saveRoomsEvent.emit(roomsToSave);
    this.availableRoomsTableWrapperComponent.populateDataList([]);
    this.setIsEditingRooms(false);
  }

  public trackById(index, room: RoomSummary): string {
    return room.id;
  }

  public availableRoomsAllDataUpdated(data: any): void {
    this.allAvailableRooms = data.length ? data : [];
  }

  public availableRoomsDataUpdated(data: any): void {
    this.currentAvailableRooms = data.length ? data : [];
  }

  public onCheckboxChange(selected: boolean, room: RoomSummary): void {
    // Put the room in the list to display at the top
    if (selected) {
      this.selectedRooms.push(room);
    } else {
      // Uncheck the room in the table when dismissed from the top
      const selection = this.allAvailableRooms.filter(selection => selection.id === room.id);
      if (selection.length > 0) {
        selection[0].selected = false;
      }
      const index: number = this.selectedRooms.findIndex(x => x.id === room.id);
      if (index !== -1) {
        this.selectedRooms.splice(index, 1);
      }
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    if (!selected) {
      this.selectedRooms = [];
    }
    for (let i = 0; i < this.allAvailableRooms.length; i++) {
      this.allAvailableRooms[i].selected = selected;
      // This checks to make sure it hasn't already been added
      if (selected) {
        const index: number = this.selectedRooms.findIndex(x => x.id === this.allAvailableRooms[i].id);
        if (index === -1) {
          this.selectedRooms.push(this.allAvailableRooms[i]);
        }
      }
    }
  }

  public selectRoomSummary(selectedRoom: RoomSummary): void {
    if (selectedRoom != null) {
      this.spaceService.retrieveRoom(selectedRoom, true);
    }
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (!this.utilService.isNullOrEmpty(changes.spaceRefs)) {
      if (!changes.spaceRefs.isFirstChange()) {
        if (!this.utilService.compareObjectArraysById(changes.spaceRefs.currentValue, changes.spaceRefs.previousValue)) {
          this.spaceRefs = changes.spaceRefs.currentValue || [];
          this.populateRoomList();
        }
      }
    }
  }
}

