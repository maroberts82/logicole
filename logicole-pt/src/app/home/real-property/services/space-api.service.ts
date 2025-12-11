import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {ApiConstants} from '@lc-constants/*';

import {ApiService} from '../../../services/api.service';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {LoggerService} from '@lc-logger-service';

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
import {SearchInput} from '../../../models/search-input.model';
import {SpaceDashboardInfo} from '../../dashboard/models/space-dashboard-info';
import {Zone} from '../space/models/zone.model';
import {GraphicalSearchRecord} from '../../../common-components/lc-graphical-search/model/graphical-search-record.model';
import {MultiRoomBulkUpdate} from '../space/models/multi-room-bulk-update.model';
import {SpaceRef} from '../space/models/space-ref.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {CustomFieldValue} from '../../../models/custom-field-value.model';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {AuditSearch} from '../space/models/audit-search.model';

@Injectable({
  providedIn: 'root'
})
export class SpaceApiService extends ApiService {
  public serviceName: string = 'Space Api Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SPACE_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getSpaceDashboardStats(): Observable<SpaceDashboardInfo> {
    return this.get(`getSpaceDashboardCounts`);
  }

  public addFloorToFacility(facilityId: string, floorToAdd: Floor): Observable<Floor> {
    return this.post('addFloorToFacility?facilityId=' + facilityId, floorToAdd);
  }

  public addZone(zone: Zone): Observable<Zone> {
    return this.post('addZone', zone);
  }

  public createOccupant(occupant: Occupant): Observable<Occupant> {
    return this.post('createOccupant', occupant);
  }

  public createRoom(room: Room): Observable<Room> {
    return this.post('createRoom', room);
  }

  public createRooms(rooms: Array<Room>): Observable<BulkUpdateResults> {
    return this.post('createRooms', rooms);
  }

  public deleteFloorById(floorId: string): Observable<Floor> {
    return this.get('deleteFloorById?floorId=' + floorId);
  }

  public deleteRoomNote(roomId, noteId) {
    return this.get('deleteRoomNote?roomId=' + roomId + '&noteId=' + noteId);
  }

  public deleteZoneById(zoneId: string): Observable<Zone> {
    return this.post('deleteZoneById?zoneId=' + zoneId, null);
  }

  public getFloorById(floorId: string): Observable<Floor> {
    return this.get('getFloorById?id=' + floorId);
  }

  public getFloorsByFacilityId(facilityId: string): Observable<Array<Floor>> {
    return this.get('getFloorsByFacilityId?facilityId=' + facilityId);
  }

  public getActiveOccupantsBySite(siteId: string): Observable<Occupant[]> {
    return this.get('getActiveOccupantsBySite?siteId=' + siteId + '&isActive=true');
  }

  public getOccupantsSearchResultsAndAggregations(searchInput: SearchInput) {
    return this.post('getOccupantSearchResults', searchInput);
  }

  public getOccupantById(id): Observable<Occupant> {
    return this.get('getOccupantById?id=' + id);
  }

  public getOccupantsByRoomId(roomId: string): Observable<OccupantSummary[]> {
    return this.get('getOccupantsByRoomId?roomId=' + roomId);
  }

  public getOccupantsByRoomIds(roomIdList: string[]): Observable<OccupantSummary[]> {
    return this.post('getOccupantsByRoomIds', roomIdList);
  }

  public getRoomNames(): Observable<Array<string>> {
    return this.get('getRoomNames');
  }

  public getRoomSummariesByFacilityId(facilityId: string, selectedStatus: string): Observable<RoomSummary[]> {
    return this.get('getRoomSummaryByFacilityId?facilityId=' + facilityId + '&selectedStatus=' + selectedStatus);
  }

  public getRoomSummariesByFloorId(floorId: string, selectedStatus: string): Observable<RoomSummary[]> {
    return this.get('getRoomSummaryByFloorId?floorId=' + floorId + '&selectedStatus=' + selectedStatus);
  }

  public searchRoomSummaries(searchInput: String): Observable<RoomSummary[]> {
    return this.get('searchRoomSummaries?searchInput=' + searchInput);
  }

  public getRoomSearchResultsAndAggregations(searchInput: SearchInput) {
    return this.post('getRoomSearchResults', searchInput);
  }

  public getRoomSummariesByAuditDateRange(auditSearch: AuditSearch): Observable<RoomSummary[]> {
    return this.post('getRoomSummariesByAuditDateRange', auditSearch);
  }

  // retrieve Room Details
  public getRoomById(id): Observable<Room> {
    return this.get('getRoomById?id=' + id);
  }

  public getRoomsById(roomIds: SpaceRef[]): Observable<Room> {
    return this.post('getRoomsById', roomIds);
  }

  public getRoomByRoomNumber(facilityId: string, roomNumber: string): Observable<Room> {
    return this.get('getRoomByRoomNumber?facilityId=' + facilityId + '&roomNumber=' + roomNumber);
  }

  public getRoomsByOccupantIdAndStatus(occupantId: string, selectedStatus: string): Observable<Room[]> {
    return this.get('getRoomsByOccupantIdAndStatus?occupantId=' + occupantId + '&selectedStatus=' + selectedStatus);
  }

  public getMaxUploadSize() {
    return this.get('getMaxUploadSize');
  }

  public getZoneById(zoneId: string): Observable<Zone> {
    return this.get('getZoneById?zoneId=' + zoneId);
  }

  public getZonesByFacilityId(facilityId: string): Observable<Array<Zone>> {
    return this.get('getZonesByFacilityId?facilityId=' + facilityId);
  }

  public removeAttachment(roomId, fileId) {
    return this.get('removeRoomAttachment?roomId=' + roomId + '&fileId=' + fileId);
  }

  public saveAttachment(roomId, attachmentToSave) {
    return this.post('saveRoomAttachment?roomId=' + roomId, attachmentToSave);
  }

  public saveRoomNote(roomId, noteToSave) {
    return this.post('saveRoomNote?roomId=' + roomId, noteToSave);
  }

  public setRoomActive(id): Observable<BulkUpdateResults> {
    return this.get('updateRoomActive?roomId=' + id + '&isActive=true');
  }

  public setRoomInactive(id): Observable<BulkUpdateResults> {
    return this.get('updateRoomActive?roomId=' + id + '&isActive=false');
  }

  public setOccupantActive(id): Observable<Occupant> {
    return this.get('setOccupantActive?occupantId=' + id + '&isActive=true');
  }

  public setOccupantInactive(id): Observable<Occupant> {
    return this.get('setOccupantActive?occupantId=' + id + '&isActive=false');
  }

  public updateFloor(floorToUpdate: Floor): Observable<Floor> {
    return this.post('updateFloor', floorToUpdate);
  }

  public updateOccupant(occupant: Occupant): Observable<Occupant> {
    return this.post('updateOccupant', occupant);
  }

  public updateRoomAdditional(roomAdditional: RoomAdditional): Observable<Room> {
    return this.post('updateRoomAdditional', roomAdditional);
  }

  public updateRoomAttributes(roomId, attributes: RoomAttribute[]): Observable<Room> {
    return this.post('updateRoomAttributes?roomId=' + roomId, attributes);
  }

  public updateRoomClassification(roomClassification: RoomClassification): Observable<Room> {
    return this.post('updateRoomClassification', roomClassification);
  }

  public updateRoomCleaningRequirement(roomId: string, roomCleaningRequirement: RoomCleaningRequirement): Observable<Room> {
    return this.post('updateRoomCleaningRequirement?roomId=' + roomId, roomCleaningRequirement);
  }

  public updateRoomCommunication(roomCommunication: RoomCommunication): Observable<Room> {
    return this.post('updateRoomCommunication', roomCommunication);
  }

  public updateRoomHazards(roomId, roomHazards: RoomHazard[]): Observable<Room> {
    return this.post('updateRoomHazards?roomId=' + roomId, roomHazards);
  }

  public updateRoomHeader(roomHeader: RoomHeader): Observable<Room> {
    return this.post('updateRoomHeader', roomHeader);
  }

  public updateRoomMeasurement(roomId: string, roomMeasurement: RoomMeasurement): Observable<Room> {
    return this.post('updateRoomMeasurement?roomId=' + roomId, roomMeasurement);
  }

  public updateRoomOccupancy(roomId: string, occupants: OccupantSummary[]): Observable<Room> {
    return this.post('updateRoomOccupancy?roomId=' + roomId, occupants);
  }

  public updateRoomRecordAudit(roomRecordAudit: RoomRecordAudit): Observable<Room> {
    return this.post('updateRoomAudit', roomRecordAudit);
  }

  public updateZone(zone: Zone): Observable<Zone> {
    return this.post('updateZone', zone);
  }

  public updateRoomDataDrops(roomId: string, roomDataDrops: RoomDataDrop[]): Observable<Room> {
    return this.post('updateRoomDataDrops?roomId=' + roomId, roomDataDrops);
  }

  public bulkUpdateMultiRoomDataToRooms(multiRoomBulkUpdate: MultiRoomBulkUpdate) {
    return this.post('bulkUpdateMultiRoomDataToRooms', multiRoomBulkUpdate);
  }

  public bulkUpdateRoomActiveToRooms(roomIds: string[]) {
    return this.post('bulkSetRoomActiveToRooms', roomIds);
  }

  public bulkUpdateRoomInactiveToRooms(roomIds: string[]) {
    return this.post('bulkSetRoomInactiveToRooms', roomIds);
  }

  public isRoomNumberUnique(facilityId: string, roomId: string, roomNum: string): Observable<boolean> {
    return this.get('isRoomNumberUnique?facilityId=' + facilityId + '&roomId=' + roomId + '&roomNum=' + roomNum);
  }

  public deleteRoom(roomId: string) {
    return this.get('deleteRoom?id=' + roomId);
  }

  public getGraphicalSearchRecordsByRoomIds(roomIds: Array<string>): Observable<GraphicalSearchRecord[]> {
    return this.post('getGraphicalSearchRecordsByRoomIds', roomIds);
  }

  public getRoomsByFacilityId(facilityId: string): Observable<Room[]> {
    return this.get(`getRoomsByFacilityId?facilityId=${facilityId}`);
  }

  public getMaxRoomAttachmentSize() {
    return this.get('getMaxRoomAttachmentSize');
  }

  public getRpieAssetsForSpace(facilityId: string, roomId: string): Observable<AssetSummary[]> {
    return this.get('getRpieAssetsForSpace?facilityId=' + facilityId + '&roomId=' + roomId);
  }

  public getRoomSummariesByIds(roomIds: string[]): Observable<RoomSummary[]> {
    return this.post('getRoomSummariesByIds', roomIds);
  }

  public getZonesByIds(zoneIds: string[]): Observable<Zone[]> {
    return this.post('getZonesByIds', zoneIds);
  }

  public getRoomSummariesByFacilityIds(facilityIds: string[]): Observable<RoomSummary[]> {
    return this.post('getRoomSummariesByFacilityIds', facilityIds);
  }

  public getZonesByFacilityIds(facilityIds: string[]): Observable<Zone[]> {
    return this.post('getZonesByFacilityIds', facilityIds);
  }

  public getSpaceTags() {
    return this.get('getSpaceTags');
  }

  public getAllCustomFieldValues(id: string): Observable<CustomFieldValue[]> {
    return this.get(`getAllCustomFieldValues?id=${id}`);
  }

  public saveCustomFieldValues(id: string, customFieldValues: CustomFieldValue[]): Observable<CustomFieldValue[]> {
    return this.post(`saveCustomFieldValues?id=${id}`, customFieldValues);
  }

  public getWorkOrdersByRoomId(roomId: string): Observable<WorkOrder[]> {
    return this.get('getWorkOrdersByRoomId?roomId=' + roomId);
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.get('getDocumentTypes');
  }
}
