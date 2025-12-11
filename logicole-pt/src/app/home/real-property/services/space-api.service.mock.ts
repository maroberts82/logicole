import {Observable, of} from 'rxjs';
import {Attachment, Note} from '@lc-app-models';
import {Floor} from '../space/models/floor.model';
import {Occupant} from '../space/models/occupant.model';
import {OccupantSummary} from '../space/models/occupant-summary.model';
import {Room} from '../space/models/space.model';
import {RoomAdditional} from '../space/models/room-additional.model';
import {RoomAttribute} from '../space/models/room-attribute.model';
import {RoomClassification} from '../space/models/room-classification.model';
import {RoomCleaningRequirement} from '../space/models/room-cleaning-requirement.model';
import {RoomCommunication} from '../space/models/room-communication.model';
import {RoomDataDrop} from '../space/models/room-data-drop.model';
import {RoomHazard} from '../space/models/room-hazard.model';
import {RoomHeader} from '../space/models/room-header.model';
import {RoomMeasurement} from '../space/models/room-measurement.model';
import {RoomRecordAudit} from '../space/models/room-record-audit.model';
import {RoomSummary} from '../space/models/room-summary.model';
import {Zone} from '../space/models/zone.model';
import {GraphicalSearchRecord} from '../../../common-components/lc-graphical-search/model/graphical-search-record.model';
import {MultiRoomBulkUpdate} from '../space/models/multi-room-bulk-update.model';
import {FacilityRef} from '../models/facility-ref.model';
import {SpaceRef} from '../space/models/space-ref.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {TagRef} from '../../../models/tag-ref.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {BulkUpdateResults} from '../models/bulk-update-results';

export class SpaceApiServiceMock {

  constructor() {
  }

  public addZone(zone: Zone): Observable<Zone> {
    return of(new Zone());
  }

  public setRoomActive(id: string): Observable<BulkUpdateResults> {
    return of(new BulkUpdateResults());
  }

  public setRoomInactive(id: string): Observable<BulkUpdateResults> {
    return of(new BulkUpdateResults());
  }

  public createRoom(room: Room): Observable<Room> {
    return of(new Room());
  }

  public getFloorById(floorId: string): Observable<Floor> {
    return of(new Floor());
  }

  public getFloorsByFacilityId(facilityId: string): Observable<Floor[]> {
    return of([new Floor()]);
  }

  public getActiveOccupantsBySite(siteId: string): Observable<Occupant[]> {
    return of([new Occupant()]);
  }

  public getOccupantById(id): Observable<Occupant> {
    return of(new Occupant());
  }

  public getOccupantsByRoomId(roomId): Observable<OccupantSummary[]> {
    return of([new OccupantSummary()]);
  }

  public getRoomNames(): Observable<Array<string>> {
    return of([]);
  }

  public isRoomNumberUnique(facilityId: string, roomId: string, roomNum: string): Observable<boolean> {
    return of();
  }

  public getRoomSummaries(): Observable<RoomSummary[]> {
    return of([new RoomSummary()]);
  }

  public getRoomSummariesByFacilityId(facilityUid, selectedStatus): Observable<RoomSummary[]> {
    return of([new RoomSummary()]);
  }

  public getRoomSummariesByFloorId(floorId: string, selectedStatus: string): Observable<RoomSummary[]> {
    return of([]);
  }

  public getRoomById(id): Observable<Room> {
    return of(new Room());
  }

  public getRoomsById(id: SpaceRef[]): Observable<Room[]> {
    return of([new Room()]);
  }

  public getRoomsByFacilityId(facilityUid): Observable<Room[]> {
    return of([new Room()]);
  }

  public getRoomsByFacilityIds(facilityUid: FacilityRef[]): Observable<Room[]> {
    return of([new Room()]);
  }

  public getZoneById(zoneId: string): Observable<Zone> {
    return of(new Zone());
  }

  public getZonesByFacilityId(facilityId: string): Observable<Zone[]> {
    return of([new Zone()]);
  }

  public updateRoomAdditional(roomAdditional: RoomAdditional): Observable<Room> {
    return of(new Room());
  }

  public updateRoomAttributes(roomId, attributes: RoomAttribute[]): Observable<Room> {
    return of(new Room());
  }

  public updateRoomClassification(roomClassification: RoomClassification): Observable<Room> {
    return of(new Room());
  }

  public updateRoomCleaningRequirement(roomId, roomCleaningRequirement: RoomCleaningRequirement): Observable<Room> {
    return of(new Room());
  }

  public updateRoomCommunication(roomCommunication: RoomCommunication): Observable<Room> {
    return of(new Room());
  }

  public updateRoomDataDrops(roomDataDrops: RoomDataDrop[]): Observable<Room> {
    return of(new Room());
  }

  public updateRoomHazards(roomId, roomHazards: RoomHazard[]): Observable<Room> {
    return of(new Room());
  }

  public updateRoomHeader(roomHeader: RoomHeader): Observable<Room> {
    return of(new Room());
  }

  public updateRoomMeasurement(roomId, roomMeasurement: RoomMeasurement): Observable<Room> {
    return of(new Room());
  }

  public updateRoomOccupancy(roomId: string, occupants: OccupantSummary[]): Observable<Room> {
    return of(new Room());
  }

  public updateRoomRecordAudit(roomRecordAudit: RoomRecordAudit): Observable<Room> {
    return of(new Room());
  }

  public updateZone(zone: Zone): Observable<Zone> {
    return of(new Zone());
  }

  public saveRoomNote(roomId, noteToSave): Observable<Note> {
    return of(new Note());
  }

  public deleteRoomNote(roomId, noteId): Observable<boolean> {
    return of(true);
  }

  public deleteZoneById(zoneId: string): Observable<Zone> {
    return of();
  }

  public getMaxRoomAttachmentSize(): Observable<number> {
    return of(100);
  }

  public saveAttachment(): Observable<Attachment> {
    return of(new Attachment());
  }

  public removeAttachment(): Observable<boolean> {
    return of(true);
  }

  public bulkUpdateMultiRoomDataToRooms(multiRoomBulkUpdate: MultiRoomBulkUpdate) {
  }

  public bulkUpdateRoomActiveToRooms(roomIds: string[]) {
  }

  public bulkUpdateRoomInactiveToRooms(roomIds: string[]) {
  }

  public getGraphicalSearchRecordsByRoomIds(roomIds: Array<string>): Observable<GraphicalSearchRecord[]> {
    return of([new GraphicalSearchRecord()]);
  }

  public getRpieAssetsForSpace(facilityId: string, roomId: string): Observable<AssetSummary[]> {
    return of([]);
  }

  public getRoomSummariesByIds(roomIds: string[]): Observable<RoomSummary[]> {
    return of( [new RoomSummary()]);
  }

  public getZonesByIds(zoneIds: string[]): Observable<Zone[]> {
    return of( [new Zone()]);
  }

  public getRoomSummariesByFacilityIds(facilityIds: string[]): Observable<RoomSummary[]> {
    return of( [new RoomSummary()]);
  }

  public getZonesByFacilityIds(facilityIds: string[]): Observable<Zone[]> {
    return of( [new Zone()]);
  }

  public getSpaceTags() {
    return of ([new TagRef()]);
  }

  public getWorkOrdersByRoomId(roomId: string): Observable<WorkOrder[]> {
    return of([new WorkOrder()]);
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }
}

