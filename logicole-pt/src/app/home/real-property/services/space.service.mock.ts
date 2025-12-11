import {Facility} from '../models/facility.model';
import {Room} from '../space/models/space.model';
import {LcDataWrapperComponent} from '@lc-common-components';
import {RoomSummary} from '../space/models/room-summary.model';
import {Observable, of} from 'rxjs';
import {HazardTypeRef} from '../space/models/hazard-type-ref.model';
import {Occupant} from '../space/models/occupant.model';
import {RoomMeasurement} from '../space/models/room-measurement.model';
import {CleaningRequirementRef} from '../space/models/cleaning-requirement-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {Floor} from '../space/models/floor.model';
import {FacilityRef} from '../models/facility-ref.model';
import {OccupantSummary} from '../space/models/occupant-summary.model';
import {RoomCommunication} from '../space/models/room-communication.model';
import {RoomAttribute} from '../space/models/room-attribute.model';
import {TextValue} from '../../../models/text-value.model';
import {RoomHazardUpdate} from '../space/models/room-hazard-update.model';
import {AttributeTypeRef} from '../space/models/attribute-type-ref.model';
import {Zone} from '../space/models/zone.model';
import {CategoryCode} from '../models/category-code.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {DmisIdRef} from '../models/dmis-id-ref.model';
import {FacilityAllocation} from '../models/facility-allocation.model';

export class SpaceServiceMock {

  public areRoomsLoading: boolean = false;
  public roomsWrapperComponent: LcDataWrapperComponent;
  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = 'ALL';
  public roomSummariesStatus: string = this.ACTIVE;

  public allRoomSummaries: RoomSummary[] = [];
  public displayedRoomSummaries: RoomSummary[] = [];
  public selectedRoomSummaries: RoomSummary[] = [];
  public currentRoomPosition: number = 0;

  public selectedRoom: Room = new Room();
  public selectedFloor: Floor = new Floor();
  public selectedFacilityOnRoomManagementView: Facility = null;
  public cleaningReqmtRef: CleaningRequirementRef = new CleaningRequirementRef();

  public allCurrentOccupants: OccupantSummary[] = [];
  public displayedCurrentOccupants: OccupantSummary[] = [];
  public currentActiveOccupants: Occupant[] = [];
  public currentOccupantRoomRecords: Room[] = [];
  public currentOccupantPosition: number = 0;

  public selectedOccupant: Occupant = new Occupant();
  public selectedOccupants: Occupant[] = [];

  public attributeTypes: AttributeTypeRef[] = [];
  public hazardTypes: HazardTypeRef[] = [];

  public updateActionList: TextValue[] = [];
  public bulkUpdateHazardsSelected: boolean = false;
  public roomHazardUpdates: RoomHazardUpdate[] = [];
  public selectedBulkUpdateRoomSummaries: RoomSummary[] = [];

  public selectedGraphicalSearchFloorId: string;
  public selectedGraphicalSearchRoomNumbers: Array<string> = [];
  public areGraphicalSearchRecordsLoading: boolean = false;

  public editingAnyRoomSection: boolean = false;

  constructor() {
    this.selectedRoom.cleaningReq.cleaningReqmtRef = this.cleaningReqmtRef;
    this.selectedOccupant.customerId = 'blah';
    this.selectedOccupant.managedByNodeRef = new OrganizationRef();
    this.selectedFloor.facilityRef = new FacilityRef();
    this.selectedFloor.facilityRef.name = 'foobar';
  }


  public compareObjectsById(): Observable<boolean> {
    return of(true);
  }

  public loadSpaceMeasurementUnits() {
  }

  public loadAttributeTypes() {
  }

  public loadCategoryCodes(): void {
  }

  public loadFacilityFunctionCategoryCodes(): void {
  }

  public getFacilityAllocationsById(facilityId: string): Observable<FacilityAllocation[]> {
     return of([new FacilityAllocation()]);
  }

  public getFacilityAllocations(): Observable<FacilityAllocation[]> {
    return of([new FacilityAllocation()]);
  }

  public removeDuplicateDmisIds(dmisIds: DmisIdRef[]): DmisIdRef[] {
    return [];
  }

  public removeDuplicateCategoryCodes(categoryCodes: CategoryCode[]): CategoryCode[] {
    return [];
  }

  public loadHazardTypes() {
  }

  public loadRoomTypes() {
  }

  public loadRoomSummaries(facilityId: string, selectedStatus: string): Observable<RoomSummary[]> {
    return of([new RoomSummary()]);
  }

  public loadActiveOccupants(siteId: string) {
  }

  public loadPhoneClass() {
  }

  public getMaxUploadSize() {
    return of(100);
  }

  public loadFloors() {
  }

  public retrieveRoomOccupants() {
  }

  public setRoomActive(id): Observable<boolean> {
    return of(true);
  }

  public setRoomInactive(id): Observable<boolean> {
    return of(true);
  }

  public updateRoomAttributes(roomId: string, attributes: RoomAttribute[]): Observable<RoomAttribute[]> {
    return of([new RoomAttribute()]);
  }

  public updateRoomCommunication(roomCommunication: RoomCommunication): Observable<RoomCommunication> {
    return of(new RoomCommunication());
  }

  public updateRoomMeasurement(roomMeasurement: RoomMeasurement): Observable<RoomMeasurement> {
    return of(new RoomMeasurement());
  }

  public updateRoomOccupancy(roomId: string, occupants: OccupantSummary[]): Observable<OccupantSummary[]> {
    return of([new OccupantSummary()]);
  }

  public loadOccupantsRoomRecords(selectedStatus: string) {
  }

  public displayCategoryValues(room: Room) {
  }

  public bulkUpdateRoomHazardsToRooms(roomIds: string[], roomHazardUpdates: RoomHazardUpdate[]) {
  }

  public isRoomNumberUnique(facilityId: string, roomId: string, roomNum: string): Observable<boolean> {
    return of();
  }

  public getRoomById(id): Observable<Room> {
    return of(new Room());
  }

  public getFloorsByFacilityId(facilityId: string): Observable<Array<Floor>> {
    return of([new Floor()]);
  }

  public getZonesByFacilityId(facilityId: string): Observable<Array<Zone>> {
    return of([new Zone()]);
  }

  public getRoomNames(): Observable<Array<string>> {
    return of([]);
  }

  public getActiveOccupantsBySite(siteId: string): Observable<Occupant[]> {
    return of([new Occupant()]);
  }

  public getMaxRoomAttachmentSize() {
    return of(100);
  }

  public getRpieAssetsForSpace(facilityId: string, roomId: string): Observable<Array<AssetSummary>> {
    return of([]);
  }

  public getFloorById(floorId: string) {
    return of(new Floor());
  }

  public getWorkOrdersByRoomId(roomId: string): Observable<WorkOrder[]> {
    return of([new WorkOrder()]);
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }

  public createCompleteArrayOfRoomHazards() {
  }

  public mapHazardTypeRefsToRoomHazardRecords() {
  }

  public determineExistingHazards() {
  }
}
