import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {Asset} from '../../../models/asset.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {AssetService} from '../../../services/asset.service';
import {UtilService} from '../../../../../../services/util.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RoomSummary} from '../../../../../real-property/space/models/room-summary.model';
import {takeUntil} from 'rxjs/operators';
import {SpaceRef} from '../../../../../real-property/space/models/space-ref.model';
import {LcZoneSelection} from '../../../../../real-property/models/lc-zone-selection.model';
import {AssetApiService} from '../../../services/asset-api.service';
import {ZoneRef} from '../../../../../real-property/space/models/zone-ref.model';
import {NotificationService, StateNavigationService} from '@lc-services/*';

@Component({
  selector: 'lc-equipment-space',
  templateUrl: './equipment-space.component.html',
  styleUrls: []
})
export class EquipmentSpaceComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public assetCopy: Asset = new Asset();
  public allAvailableRooms: RoomSummary[] = [];
  public allAvailableZones: LcZoneSelection[] = [];
  public currentAvailableRooms: RoomSummary[] = [];
  public currentlyAvailableZones: LcZoneSelection[] = [];
  public pagingSelections: number[] = [10, 25, 50, 75, 100];
  public rooms: RoomSummary[] = [];
  public selectedRooms: RoomSummary[] = [];
  public selectedZones: LcZoneSelection[] = [];
  public spaceRefs: SpaceRef[] = [];
  public zoneRefs: ZoneRef[] = [];
  public zones: LcZoneSelection[] = [];

  public collapsed: boolean = false;
  public isAllSelectedRooms: boolean = false;
  public isAllSelectedZones: boolean = false;
  public loadingRooms: boolean = false;
  public loadingZones: boolean = false;
  public roomsCollapsed: boolean = false;
  public zonesCollapsed: boolean = false;
  public isRoomsEditing: boolean = false;
  public isZonesEditing: boolean = false;

  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;
  public graphicalSearchElement: string = ElementConstants.ASSET_MANAGEMENT_GRAPHICAL_SEARCH;

  @ViewChild('availableRoomsTableWrapper')
  public availableRoomsTableWrapperComponent: LcDataWrapperComponent;
  public availableRoomsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableRoomsTableWrapper',
    title: 'All Rooms',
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
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };

  @ViewChild('availableZonesTableWrapper')
  public availableZonesTableWrapperComponent: LcDataWrapperComponent;
  public availableZonesTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableZonesTableWrapper',
    title: 'All Zones',
    dataFields: [
      {name: 'name', label: 'Zone Name', sortable: true, filterable: true, exportable: true},
      {name: 'zoneTypeRef.name', label: 'Zone Type', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Zone Description', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };

  constructor(public assetApiService: AssetApiService,
              public assetService: AssetService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.loadEquipmentSpaces();
    this.utilService.subscribeToRefresh(this.destroy$,
      this.assetService.refreshEquipmentSpaces$,
      this.loadEquipmentSpaces.bind(this));
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadEquipmentSpaces() {
    this.spaceRefs = this.assetService.selectedAsset.spaceRefList;
    this.zoneRefs = this.assetService.selectedAsset.zoneRefList;
    this.populateRoomList();
    this.populateZoneList();
  }

  public availableRoomsAllDataUpdated(data: any): void {
    this.allAvailableRooms = data.length ? data : [];
  }

  public availableRoomsDataUpdated(data: any): void {
    this.currentAvailableRooms = data.length ? data : [];
  }

  public availableZonesAllDataUpdated(data: any): void {
    this.allAvailableZones = data.length ? data : [];
  }

  public availableZonesDataUpdated(data: any): void {
    this.currentlyAvailableZones = data.length ? data : [];
  }

  public loadRooms(): void {
    const facilityIds: string[] = [];
    facilityIds.push(this.assetService.selectedAsset.locationInformation.facilityRef.id);
    this.allAvailableRooms = [];

    if (facilityIds.length > 0) {
      this.loadingRooms = true;
      this.assetService.getRoomSummariesByFacilityIds(facilityIds)
        .pipe(takeUntil(this.destroy$))
        .subscribe(rooms => {
            rooms.forEach(room => this.allAvailableRooms.push(new RoomSummary(room)));
            this.allAvailableRooms = this.utilService.sortByName(this.allAvailableRooms, 'roomNumber');
            this.setSelectedRooms();

            this.allAvailableRooms
              .filter(availableRoom => this.selectedRooms
                .find(selectedRoom => selectedRoom.id === availableRoom.id)
              )
              .forEach(foundRoom => {
                foundRoom.selected = true;
              });

            this.availableRoomsTableWrapperComponent.populateDataList(this.allAvailableRooms);
            this.isAllSelectedRooms = false;
            this.loadingRooms = false;
          },
          (error) => {
            this.loadingRooms = false;
          });
    }
  }

  public loadZones(): void {
    const facilityIds: string[] = [];
    facilityIds.push(this.assetService.selectedAsset.locationInformation.facilityRef.id);
    this.allAvailableZones = [];

    if (facilityIds.length > 0) {
      this.loadingZones = true;
      this.assetService.getZonesByFacilityIds(facilityIds)
        .pipe(takeUntil(this.destroy$))
        .subscribe(zones => {
            zones.forEach(value => value.name = this.utilService.isNullOrEmpty(value.name) ? '' : value.name);
            this.allAvailableZones = this.utilService.sortByName(zones, 'name');
            this.setSelectedZones();

            this.allAvailableZones
              .filter(availableZone => this.selectedZones
                .find(selectedZone => selectedZone.id === availableZone.id)
              )
              .forEach(foundZone => {
                foundZone.selected = true;
              });

            this.availableZonesTableWrapperComponent.populateDataList(this.allAvailableZones);
            this.isAllSelectedZones = false;
            this.loadingZones = false;
          },
          (error) => {
            this.loadingZones = false;
          });
    }
  }

  public onCancelEditRooms() {
    this.isRoomsEditing = false;
    this.assetService.editingAnyComponent = false;
  }

  public onCancelEditZones() {
    this.isZonesEditing = false;
    this.assetService.editingAnyComponent = false;
  }

  public onCheckboxChangeRooms(selected: boolean, room: RoomSummary): void {
    if (selected) {
      this.selectedRooms.push(room);
    } else {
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

  public onCheckboxChangeZones(selected: boolean, zone: LcZoneSelection): void {
    if (selected) {
      this.selectedZones.push(zone);
    } else {
      const selection = this.allAvailableZones.filter(selection => selection.id === zone.id);
      if (selection.length > 0) {
        selection[0].selected = false;
      }
      const index: number = this.selectedZones.findIndex(x => x.id === zone.id);
      if (index !== -1) {
        this.selectedZones.splice(index, 1);
      }
    }
  }

  public onGraphicalSearch() {
    const roomIds: string[] = [];
    for (let i: number = 0; i < this.rooms.length; i++) {
      roomIds.push(this.rooms[i].id);
    }

    if (roomIds.length > 0) {
      this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_GRAPHICAL_SEARCH, {roomIds: roomIds});
    } else {
      this.notificationService.errorMsg('There are no rooms.');
    }
  }

  public onEditRooms() {
    this.isRoomsEditing = true;
    this.assetService.editingAnyComponent = true;
    this.selectedRooms = [];
    this.loadRooms();
  }

  public onEditZones() {
    this.isZonesEditing = true;
    this.assetService.editingAnyComponent = true;
    this.loadZones();

  }

  public onSaveRooms() {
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

    this.assetApiService.saveRoomsSupported(this.assetService.selectedAsset.id, roomsToSave)
      .pipe(takeUntil(this.destroy$))
      .subscribe(equipmentRecord => {
        this.assetService.selectedAsset = equipmentRecord;
        this.spaceRefs = this.assetService.selectedAsset.spaceRefList;
        this.populateRoomList();
        this.isRoomsEditing = false;
        this.assetService.editingAnyComponent = false;
      });
  }

  public onSaveZones() {
    const zonesToSave: ZoneRef[] = [];
    if (this.selectedZones.length > 0) {
      for (let i = 0; i < this.selectedZones.length; i++) {
        const ref: ZoneRef = new ZoneRef();
        ref.id = this.selectedZones[i].id;
        ref.name = this.selectedZones[i].name;
        ref.description = this.selectedZones[i].description;
        ref.zoneTypeRef = this.selectedZones[i].zoneTypeRef;
        zonesToSave.push(ref);
      }
    }

    this.assetApiService.saveZonesSupported(this.assetService.selectedAsset.id, zonesToSave)
      .pipe(takeUntil(this.destroy$))
      .subscribe(equipmentRecord => {
        this.assetService.selectedAsset = equipmentRecord;
        this.zoneRefs = this.assetService.selectedAsset.zoneRefList;
        this.populateZoneList();
        this.isZonesEditing = false;
        this.assetService.editingAnyComponent = false;
      });
  }

  public populateRoomList() {
    if (this.spaceRefs) {
      if (this.spaceRefs.length > 0) {
        this.loadingRooms = true;
        const roomIds: string[] = [];
        this.spaceRefs.forEach(spaceRef => {
          roomIds.push(spaceRef.id);
        });
        if (roomIds.length > 0) {
          this.assetService.getRoomSummariesByIds(roomIds)
            .pipe(takeUntil(this.destroy$))
            .subscribe(rooms => {
              this.rooms = [];
              rooms.forEach(room => this.rooms.push(new RoomSummary(room)));
              this.rooms = this.utilService.sortByName(this.rooms, 'roomNumber');
              this.loadingRooms = false;
            }, error => {
              this.loadingRooms = false;
            });
        } else {
          this.rooms = [];
          this.loadingRooms = false;
        }
      } else {
        this.rooms = [];
      }
    } else {
      this.rooms = [];
    }
  }

  public populateZoneList() {
    if (this.zoneRefs) {
      if (this.zoneRefs.length > 0) {
        this.loadingZones = true;
        const zoneIds: string[] = [];
        this.zoneRefs.forEach(zoneRef => {
          zoneIds.push(zoneRef.id);
        });
        if (zoneIds.length > 0) {
          this.assetService.getZonesByIds(zoneIds)
            .pipe(takeUntil(this.destroy$))
            .subscribe(zones => {
              zones.forEach(value => value.name = this.utilService.isNullOrEmpty(value.name) ? '' : value.name);
              this.zones = this.utilService.sortByName(zones, 'name');
              this.loadingZones = false;
            }, error => {
              this.loadingZones = false;
            });
        } else {
          this.zones = [];
          this.loadingZones = false;
        }
      } else {
        this.zones = [];
      }
    } else {
      this.zones = [];
    }
  }

  public toggleAllCheckboxesRooms(selected: boolean): void {
    if (!selected) {
      this.selectedRooms = [];
    }
    for (let i = 0; i < this.allAvailableRooms.length; i++) {
      this.allAvailableRooms[i].selected = selected;

      if (selected) {
        const index: number = this.selectedRooms.findIndex(x => x.id === this.allAvailableRooms[i].id);
        if (index === -1) {
          this.selectedRooms.push(this.allAvailableRooms[i]);
        }
      }
    }
  }

  public toggleAllCheckboxesZones(selected: boolean): void {
    if (!selected) {
      this.selectedZones = [];
    }
    for (let i = 0; i < this.allAvailableZones.length; i++) {
      this.allAvailableZones[i].selected = selected;
      if (selected) {
        const index: number = this.selectedZones.findIndex(x => x.id === this.allAvailableZones[i].id);
        if (index === -1) {
          this.selectedZones.push(this.allAvailableZones[i]);
        }
      }
    }
  }

  public trackByRoomId(index, room: RoomSummary): string {
    return room.id;
  }

  public trackByZoneId(index, zone: LcZoneSelection): string {
    return zone.id;
  }

  private setSelectedRooms(): void {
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

  private setSelectedZones(): void {
    if (this.utilService.isArrayNullOrEmpty(this.zones)) {
      return;
    }
    for (let i = 0; i < this.zones.length; i++) {
      const index: number = this.selectedZones.findIndex(x => x.id === this.zones[i].id);
      if (index === -1) {
        const zone: LcZoneSelection = new LcZoneSelection(this.zones[i]);
        this.selectedZones.push(zone);
      }
    }
  }
}
