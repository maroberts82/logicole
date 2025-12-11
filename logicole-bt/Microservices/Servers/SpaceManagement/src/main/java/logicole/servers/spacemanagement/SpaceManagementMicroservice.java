package logicole.servers.spacemanagement;

import logicole.apis.space.ISpaceMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.space.AuditSearch;
import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.FloorPlanLegendEntry;
import logicole.common.datamodels.space.Occupant;
import logicole.common.datamodels.space.OccupantSummary;
import logicole.common.datamodels.space.RoomAdditional;
import logicole.common.datamodels.space.RoomAttribute;
import logicole.common.datamodels.space.RoomAttributeBulkUpdates;
import logicole.common.datamodels.space.RoomAudit;
import logicole.common.datamodels.space.RoomAuditDataBulkUpdate;
import logicole.common.datamodels.space.RoomBulkMultiUpdate;
import logicole.common.datamodels.space.RoomClassification;
import logicole.common.datamodels.space.RoomCleaningRequirement;
import logicole.common.datamodels.space.RoomCommunication;
import logicole.common.datamodels.space.RoomDataDrop;
import logicole.common.datamodels.space.RoomHazard;
import logicole.common.datamodels.space.RoomHazardBulkUpdates;
import logicole.common.datamodels.space.RoomHeader;
import logicole.common.datamodels.space.RoomMeasurement;
import logicole.common.datamodels.space.RoomOccupancy;
import logicole.common.datamodels.space.RoomOccupancyBulkUpdates;
import logicole.common.datamodels.space.RoomSummary;
import logicole.common.datamodels.space.RoomTypeAndCodeBulkUpdate;
import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.SpaceDashboardInfo;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.Zone;
import logicole.common.datamodels.space.cobie.export.FloorCOBieExportData;
import logicole.common.datamodels.space.cobie.export.RoomCOBieExportData;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.export.ZoneCOBieExportData;
import logicole.common.datamodels.space.cobie.staging.COBieFileImport;
import logicole.common.datamodels.space.cobie.staging.COBieFloorImportSummary;
import logicole.common.datamodels.space.cobie.staging.COBieSpaceImportSummary;
import logicole.common.datamodels.space.cobie.staging.COBieZoneImportSummary;
import logicole.common.datamodels.space.lookupdata.AttributeType;
import logicole.common.datamodels.space.lookupdata.HazardType;
import logicole.common.datamodels.space.lookupdata.SpaceType;
import logicole.common.servers.servers.Microservice;
import logicole.servers.spacemanagement.business.SpaceManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class SpaceManagementMicroservice extends Microservice implements ISpaceMicroserviceApi {

    public SpaceManagementMicroservice() {
        super("Space Management");
    }

    @Inject
    private SpaceManager spaceManager;

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = spaceManager;
    }

    @Override
    public Floor getFloorById(String id) {
        return spaceManager.getFloorById(id);
    }

    @Override
    public Occupant getOccupantById(String id) {
        return spaceManager.getOccupantById(id);
    }

    @Override
    public SearchResult<Occupant> getOccupantSearchResults(SearchInput searchInput) {
        return spaceManager.aggregateSearchOccupant(searchInput);
    }

    @Override
    public ESearchEngine getOccupantSearchEngine() {
        return spaceManager.getOccupantSearchEngine();
    }

    @Override
    public Occupant getOccupantByCustomerIdAndManagedByNode(String customerId, String managedByNodeId) {
        return spaceManager.getOccupantByCustomerIdAndManagedByNode(customerId, managedByNodeId);
    }

    @Override
    public List<Occupant> getOccupantsByDepartmentIdAndSite(String departmentId, String siteId) {
        return spaceManager.getOccupantsByDepartmentIdAndSite(departmentId, siteId);
    }

    @Override
    public List<Floor> getFloorsByFacilityId(String facilityId) {
        return spaceManager.getFloorsByFacilityId(facilityId);
    }

    @Override
    public Floor deleteFloorById(String floorId) {
        return spaceManager.deleteFloorById(floorId);
    }

    @Override
    public Floor addFloor(Floor floorToAdd) {
        return spaceManager.addFloor(floorToAdd);
    }

    @Override
    public Space getRoomById(String id) {
        return spaceManager.getRoomById(id);
    }

    @Override
    public List<Space> getRoomsById(List<SpaceRef> roomList) {
        return spaceManager.getRoomsById(roomList);
    }

    @Override
    public List<Zone> getZonesByIds(List<String> zoneIds) {
        return spaceManager.getZonesByIds(zoneIds);
    }

    @Override
    public List<Space> getRoomsByFacilityIds(List<String> facilityIds) {
        return spaceManager.getRoomsByFacilityIds(facilityIds);
    }

    @Override
    public long getRoomStatusCountByFacilityId(String facilityId, Boolean isActive) {
        return spaceManager.getRoomStatusCountByFacilityId(facilityId, isActive);
    }

    @Override
    public List<Zone> getZonesByFacilityIds(List<String> facilityIds) {
        return spaceManager.getZonesByFacilityIds(facilityIds);
    }

    @Override
    public Space getRoomByRoomNumber(String facilityId, String roomNumber) {
        return spaceManager.getRoomByRoomNumber(facilityId, roomNumber);
    }

    @Override
    public List<OccupantSummary> getOccupantsByRoomId(String roomId) {
        return spaceManager.getOccupantsByRoomId(roomId);
    }

    @Override
    public List<OccupantSummary> getOccupantsByRoomIds(List<String> roomIdList) {
        return spaceManager.getOccupantsByRoomIds(roomIdList);
    }

    @Override
    public List<Space> getRoomsByFacilityId(String facilityId) {
        return spaceManager.getRoomsByFacilityId(facilityId);
    }

    @Override
    public List<Space> getRoomsByFloorId(String floorId) {
        return spaceManager.getRoomsByFloorId(floorId);
    }

    @Override
    public List<Space> getRoomsByOccupantId(String occupantId) {
        return spaceManager.getRoomsByOccupantId(occupantId);
    }

    @Override
    public List<Space> getRoomsByOccupantIds(List<String> occupantIds) {
        return spaceManager.getRoomsByOccupantIds(occupantIds);
    }

    @Override
    public Space createRoom(Space space) {
        return spaceManager.createRoom(space);
    }

    @Override
    public Occupant createOccupant(Occupant occupant) {
        return spaceManager.createOccupant(occupant);
    }

    @Override
    public Occupant deleteOccupantById(String occupantId) {
        return spaceManager.deleteOccupantById(occupantId);
    }

    @Override
    public Floor updateFloor(Floor floorToUpdate) {
        return spaceManager.updateFloor(floorToUpdate);
    }

    @Override
    public Occupant updateOccupant(Occupant occupant) {
        return spaceManager.updateOccupant(occupant);
    }

    @Override
    public Space updateRoom(Space space) {
        return spaceManager.updateRoom(space);
    }

    @Override
    public Space updateRoomAdditional(RoomAdditional roomAdditional) {
        return spaceManager.updateRoomAdditional(roomAdditional);
    }

    @Override
    public Space updateRoomAttributes(String roomId, List<RoomAttribute> roomAttribute) {
        return spaceManager.updateRoomAttributes(roomId, roomAttribute);
    }

    @Override
    public Space updateRoomAudit(RoomAudit roomAudit) {
        return spaceManager.updateRoomAudit(roomAudit);
    }

    @Override
    public Space updateRoomClassification(RoomClassification roomClassification) {
        return spaceManager.updateRoomClassification(roomClassification);
    }

    @Override
    public Space updateRoomCleaningRequirement(String roomId, RoomCleaningRequirement roomCleaningRequirement) {
        return spaceManager.updateRoomCleaningRequirement(roomId, roomCleaningRequirement);
    }

    @Override
    public Space updateRoomHeader(RoomHeader roomHeader) {
        return spaceManager.updateRoomHeader(roomHeader);
    }

    @Override
    public Space updateRoomOccupancy(String roomId, List<OccupantSummary> occupants) {
        return spaceManager.updateRoomOccupancy(roomId, occupants);
    }

    @Override
    public Space updateRoomMeasurement(String roomId, RoomMeasurement roomMeasurement) {
        return spaceManager.updateRoomMeasurement(roomId, roomMeasurement);
    }

    @Override
    public Space updateRoomHazards(String roomId, List<RoomHazard> roomHazards) {
        return spaceManager.updateRoomHazards(roomId, roomHazards);
    }

    @Override
    public Space updateRoomCommunication(RoomCommunication roomCommunication) {
        return spaceManager.updateRoomCommunication(roomCommunication);
    }

    @Override
    public Space updateRoomDataDrops(String roomId, List<RoomDataDrop> roomDataDrops) {
        return spaceManager.updateRoomDataDrops(roomId, roomDataDrops);
    }

    @Override
    public Boolean updateRoomActive(String roomId, Boolean isActive) {
        return spaceManager.updateRoomActive(roomId, isActive);
    }

    @Override
    public Space saveRoomNote(String roomId, Note roomNote) {
        return spaceManager.saveRoomNote(roomId, roomNote);
    }

    @Override
    public Space deleteRoomNote(String roomId, String noteId) {
        return spaceManager.deleteRoomNote(roomId, noteId);
    }

    @Override
    public Attachment saveRoomAttachment(String roomId, Attachment attachmentToSave) {
        return spaceManager.saveRoomAttachment(roomId, attachmentToSave);
    }

    @Override
    public boolean removeRoomAttachment(String roomId, String fileId) {
        return spaceManager.removeRoomAttachment(roomId, fileId);
    }

    @Override
    public Integer getMaxUploadSize() {
        return spaceManager.getMaxUploadSize();
    }

    @Override
    public Integer getMaxSpaceAttachmentSize() {
        return spaceManager.getMaxSpaceAttachmentSize();
    }

    @Override
    public List<Space> searchRooms(String searchInput) {
        return spaceManager.searchRooms(searchInput);
    }

    @Override
    public SearchResult<Space> getRoomSearchResults(SearchInput searchInput) {
        return spaceManager.aggregateSearchRoom(searchInput);
    }

    @Override
    public SearchResult<Floor> getFloorSearchResults(SearchInput searchInput) {
        return spaceManager.aggregateSearchFloor(searchInput);
    }

    @Override
    public List<RoomSummary> getSpacesByAuditDateRange(AuditSearch auditSearch) {
        return spaceManager.getSpacesByAuditDateRange(auditSearch);
    }

    @Override
    public Zone getZoneById(String zoneId) {
        return spaceManager.getZoneById(zoneId);
    }

    @Override
    public List<Zone> getZonesByFacilityId(String facilityId) {
        return spaceManager.getZonesByFacilityId(facilityId);
    }

    @Override
    public Zone deleteZoneById(String zoneId) {
        return spaceManager.deleteZoneById(zoneId);
    }

    @Override
    public Zone addZone(Zone zone) {
        return spaceManager.addZone(zone);
    }

    @Override
    public Zone updateZone(Zone zone) {
        return spaceManager.updateZone(zone);
    }

    @Override
    public List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId) {
        return spaceManager.getAllCustomFields(customizableTypeId);
    }

    @Override
    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        return spaceManager.getAllCustomFieldValues(id);
    }

    @Override
    public CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                                      @NotNull CustomField customField) {
        return spaceManager.addCustomField(maxCustomFieldRecords, customField);
    }

    @Override
    public CustomField updateCustomField(@NotNull CustomField customField) {
        return spaceManager.updateCustomField(customField);
    }

    @Override
    public void deleteCustomField(@NotNull CustomField customField) {
        spaceManager.deleteCustomField(customField);
    }

    @Override
    public boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId) {
        return spaceManager.checkIfCustomFieldValuesExist(customFieldId);
    }

    @Override
    public boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
                                       String label) {
        return spaceManager.checkDuplicateLabel(customizableTypeId, label);
    }

    @Override
    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        return spaceManager.saveCustomFieldValues(id, customFieldValues);
    }

    @Override
    public SpaceDashboardInfo getSpaceDashboardCounts(List<String> facilityIds) {
        return spaceManager.getSpaceDashboardCounts(facilityIds);
    }

    @Override
    public ESearchEngine getRoomSearchEngine() {
        return spaceManager.getRoomSearchEngine();
    }

    @Override
    public ESearchEngine getFloorSearchEngine() {
        return spaceManager.getFloorSearchEngine();
    }

    @Override
    public Integer bulkUpdateRoomHazardsToRooms(RoomHazardBulkUpdates roomHazardBulkUpdates) {
        return spaceManager.bulkUpdateRoomHazardsToRooms(roomHazardBulkUpdates);
    }

    @Override
    public Integer bulkUpdateRoomAttributesToRooms(RoomAttributeBulkUpdates roomAttributeBulkUpdates) {
        return spaceManager.bulkUpdateRoomAttributesToRooms(roomAttributeBulkUpdates);

    }

    @Override
    public Integer bulkUpdateRoomOccupanciesToRooms(RoomOccupancyBulkUpdates roomOccupancyBulkUpdates) {
        return spaceManager.bulkUpdateRoomOccupanciesToRooms(roomOccupancyBulkUpdates);
    }


    @Override
    public Integer bulkUpdateRoomTypeAndCodeToRoom(RoomTypeAndCodeBulkUpdate roomTypeAndCodeBulkUpdate) {
        return spaceManager.bulkUpdateRoomTypeAndCodeToRoom(roomTypeAndCodeBulkUpdate);
    }


    @Override
    public Integer bulkUpdateRoomAuditDataToRooms(RoomAuditDataBulkUpdate roomAuditDataBulkUpdate) {
        return spaceManager.bulkUpdateRoomAuditDataToRooms(roomAuditDataBulkUpdate);
    }

    @Override
    public List<Occupant> getActiveOccupantsBySite(String siteId, Boolean isActive) {
        return spaceManager.getActiveOccupantsBySite(siteId, isActive);
    }

    @Override
    public List<Occupant> getActiveOccupantsBySiteIds(List<String> siteIds, Boolean isActive) {
        return spaceManager.getActiveOccupantsBySiteIds(siteIds, isActive);
    }

    @Override
    public long setRoomsActiveByFacilityIds(List<String> facilityIds) {
        return spaceManager.setRoomsActiveByFacilityIds(facilityIds);
    }

    @Override
    public Boolean deleteRoom(String id) {
        return spaceManager.deleteRoom(id);
    }

    @Override
    public List<Space> getRoomsByIds(List<String> roomIds) {
        return spaceManager.getRoomsByIds(roomIds);
    }

    @Override
    public BulkUpdateResult bulkUpdateMultiRoomDataToRooms(RoomBulkMultiUpdate roomBulkMultiUpdate) {
        return spaceManager.bulkUpdateMultiRoomDataToRooms(roomBulkMultiUpdate);
    }

    @Override
    public BulkUpdateResult bulkSetRoomActiveToRooms(List<String> roomIds) {
        return spaceManager.bulkSetRoomActiveToRooms(roomIds);
    }

    @Override
    public BulkUpdateResult bulkSetRoomInactiveToRooms(List<String> roomIds) {
        return spaceManager.bulkSetRoomInactiveToRooms(roomIds);

    }

    @Override
    public List<FloorPlanLegendEntry> getDrawingLegend(String floorId, String legendType) {
        return spaceManager.getDrawingLegend(floorId, legendType);
    }

    @Override
    public List<Space> getSpacesByFacilityIds(List<String> facilityIds, Boolean isActive, Boolean isLimitedInfo) {
        return spaceManager.getSpacesByFacilityIds(facilityIds, isActive, isLimitedInfo);

    }

    @Override
    public List<FloorCOBieExportData> getFloorCOBieExportDataByFacilityId(String facilityId) {
        List<FloorCOBieExportData> exportDataList = new ArrayList<>();
        List<Floor> floors = spaceManager.getFloorsByFacilityId(facilityId);
        for (Floor floor : floors) {
            FloorCOBieExportData fced = new FloorCOBieExportData();
            fced.floorName = floor.name;
            fced.floorDescription = floor.description;
            fced.floorElevation = floor.elevation;
            fced.floorHeight = floor.height;
            exportDataList.add(fced);
        }
        return exportDataList;
    }

    @Override
    public List<SpaceCOBieExportData> getSpaceCOBieExportDataByFacilityId(String facilityId) {
        List<SpaceCOBieExportData> exportDataList = new ArrayList<>();
        List<String> facilityIdList = new ArrayList<>();
        facilityIdList.add(facilityId);
        List<Space> spaces = spaceManager.getSpacesByFacilityIds(facilityIdList, true, false);
        for (Space space : spaces) {
            SpaceCOBieExportData sced = new SpaceCOBieExportData();
            sced.spaceName = space.identifier;
            sced.spaceLocalName = space.localName;
            sced.attributes = space.attributes;
            sced.hazards = space.hazards;
            sced.phones = space.phones;
            sced.dataDrops = space.dataDrops;
            sced.designCode = space.designCode;
            if (space.floorRef != null) {
                sced.floorName = space.floorRef.name;
            }
            if (space.measurement != null) {
                sced.spaceSize = space.measurement.size;
                sced.spaceSizeUnit = space.measurement.sizeUnit.displayText;
                sced.spacePerimeter = space.measurement.perimeter;
                sced.spacePerimeterUnit = space.measurement.perimeterUnit.displayText;
            }
            if (space.currentSpaceTypeRef != null) {
                sced.currentSpaceTypeName = space.currentSpaceTypeRef.name;
            }
            if (space.designSpaceTypeRef != null) {
                sced.designCodeDescription = spaceManager.getSubTypeDescription(space.designSpaceTypeRef.id, space.designCode);
            }
            if (space.occupants != null) {
                for (RoomOccupancy occ : space.occupants) {
                    if (occ.isPrimary) {
                        if (occ.occupantRef != null) {
                            sced.meprsCode = occ.occupantRef.meprsCode;
                            Occupant occupant = spaceManager.getOccupantById(occ.occupantRef.id);
                            if (occupant != null) {
                                sced.departmentName = occupant.departmentName;
                                sced.serviceName = occupant.customerName;
                            }
                        }
                        break;
                    }
                }
            }
            sced.roomCode = space.currentCode;
            exportDataList.add(sced);
        }
        return exportDataList;
    }

    @Override
    public List<ZoneCOBieExportData> getZoneCOBieExportDataByFacilityId(String facilityId) {
        List<ZoneCOBieExportData> exportDataList = new ArrayList<>();
        List<Zone> zones = spaceManager.getZonesByFacilityId(facilityId);
        for (Zone zone : zones) {
            ZoneCOBieExportData zced = new ZoneCOBieExportData();
            zced.zoneName = zone.name;
            zced.zoneDescription = zone.description;
            zced.zoneTypeName = zone.zoneTypeRef.name;
            List<Space> rooms = spaceManager.findRoomsByFacilityIdAndZoneId(zone.facilityRef.id, zone.getId());
            for (Space room : rooms) {
                RoomCOBieExportData rced = new RoomCOBieExportData();
                rced.spaceIdentifier = room.identifier;
                rced.spaceLocalName = room.localName;
                zced.roomData.add(rced);
            }
            exportDataList.add(zced);
        }
        return exportDataList;
    }

    @Override
    public Floor getCOBieFloor(COBieFloorImportSummary cobieFloorImportSummary) {
        return spaceManager.getCOBieFloor(cobieFloorImportSummary);
    }

    @Override
    public List<Floor> getCOBieFloors(List<COBieFloorImportSummary> cobieFloorImportSummaries) {
        return spaceManager.getCOBieFloors(cobieFloorImportSummaries);
    }

    @Override
    public Space getCOBieSpace(COBieSpaceImportSummary cobieSpaceImportSummary) {
        return spaceManager.getCOBieSpace(cobieSpaceImportSummary);
    }

    @Override
    public List<Space> getCOBieSpaces(List<COBieSpaceImportSummary> cobieSpaceImportSummaries) {
        return spaceManager.getCOBieSpaces(cobieSpaceImportSummaries);
    }

    @Override
    public Zone createCOBieZone(COBieZoneImportSummary cobieZoneImportSummary) {
        return spaceManager.createCOBieZone(cobieZoneImportSummary);
    }

    @Override
    public BulkUpdateResult createCOBieZones(List<COBieZoneImportSummary> cobieZoneImportSummaries) {
        return spaceManager.createCOBieZones(cobieZoneImportSummaries);
    }

    @Override
    public List<Occupant> getActiveOccupantsByManagedByNode(@QueryParam("managedByNodeId") String managedByNodeId) {
        return spaceManager.getActiveOccupantsByManagedByNode(managedByNodeId);
    }

    @Override
    public COBieFileImport getCOBieFileImportById(String cobieFileImportId) {
        return spaceManager.getCOBieFileImportsById(cobieFileImportId);
    }

    @Override
    public List<SpaceRef> getSpaceRefListByRoomNumberList(String facilityId, List<String> roomNumberList) {
        return spaceManager.getSpaceRefListByRoomNumberList(facilityId, roomNumberList);
    }

    @Override
    public AttributeType getRoomAttributeType(String attributeType, String attributeName) {
        return spaceManager.getRoomAttributeType(attributeType, attributeName);
    }

    @Override
    public HazardType getRoomHazardType(String attributeValue) {
        return spaceManager.getRoomHazardType(attributeValue);
    }

    @Override
    public SpaceType getSpaceTypeBySubtype(String code) {
        return spaceManager.getSpaceTypeBySubtype(code);
    }

	@Override
	public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef organizationRef) {
		return spaceManager.syncFacilityManagedByNodeRef(facilityId, organizationRef);
	}

    @Override
    public Floor getFloorByFloorNumber(String facilityId, String floorNumber) {
        return spaceManager.getFloorByFloorNumber(facilityId, floorNumber);
    }

    @Override
    public Zone getCOBieZone(COBieZoneImportSummary summary) {
        return spaceManager.getCOBieZone(summary);
    }

    @Override
    public Zone getFacilityZoneByTypeId(String facilityId, String zoneTypeId) {
        return spaceManager.getFacilityZoneByTypeId(facilityId, zoneTypeId);
    }

    @Override
    public Zone updateCOBieZone(COBieZoneImportSummary cobieZoneImportSummary) {
        return spaceManager.updateCOBieZone(cobieZoneImportSummary);
    }
}
