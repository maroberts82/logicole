package logicole.apis.space;

import logicole.common.api.IMicroserviceApi;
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
import logicole.common.datamodels.space.RoomOccupancyBulkUpdates;
import logicole.common.datamodels.space.RoomSummary;
import logicole.common.datamodels.space.RoomTypeAndCodeBulkUpdate;
import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.SpaceDashboardInfo;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.Zone;
import logicole.common.datamodels.space.cobie.export.FloorCOBieExportData;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.export.ZoneCOBieExportData;
import logicole.common.datamodels.space.cobie.staging.COBieFileImport;
import logicole.common.datamodels.space.cobie.staging.COBieFloorImportSummary;
import logicole.common.datamodels.space.cobie.staging.COBieSpaceImportSummary;
import logicole.common.datamodels.space.cobie.staging.COBieZoneImportSummary;
import logicole.common.datamodels.space.lookupdata.AttributeType;
import logicole.common.datamodels.space.lookupdata.HazardType;
import logicole.common.datamodels.space.lookupdata.SpaceType;
import logicole.common.general.exception.ApplicationException;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/space")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ISpaceMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getFloorById")
    Floor getFloorById(@QueryParam("id") String id);

    @GET
    @Path("/getOccupantById")
    Occupant getOccupantById(@QueryParam("id") String id);

    @GET
    @Path("/getOccupantByCustomerIdAndManagedByNode")
    Occupant getOccupantByCustomerIdAndManagedByNode(@NotNull @QueryParam("customerId") String customerId,
                                                     @NotNull @QueryParam("managedByNodeId") String managedByNodeId);

    @GET
    @Path("/getOccupantsByDepartmentIdAndSite")
    List<Occupant> getOccupantsByDepartmentIdAndSite(@NotNull @QueryParam("departmentId") String departmentId,
                                                     @NotNull @QueryParam("siteId") String siteId);

    @GET
    @Path("/getRoomById")
    Space getRoomById(@QueryParam("id") String id);

    @POST
    @Path("/getRoomsById")
    List<Space> getRoomsById(List<SpaceRef> roomList);

    @POST
    @Path("/getZonesByIds")
    List<Zone> getZonesByIds(List<String> zoneIds);

    @POST
    @Path("/getRoomsByFacilityIds")
    List<Space> getRoomsByFacilityIds(List<String> facilityIds);

    @GET
    @Path("getRoomStatusCountByFacilityId")
    long getRoomStatusCountByFacilityId(@QueryParam("facilityId") String facilityId, @QueryParam("isActive") Boolean isActive);

    @POST
    @Path("/getZonesByFacilityIds")
    List<Zone> getZonesByFacilityIds(List<String> facilityIds);

    @GET
    @Path("/getRoomByRoomNumber")
    Space getRoomByRoomNumber(@QueryParam("facilityId") String facilityId, @QueryParam("roomNumber") String roomNumber);

    @GET
    @Path("/getFloorsByFacilityId")
    List<Floor> getFloorsByFacilityId(@QueryParam("facilityId") String facilityId);

    @GET
    @Path("/deleteFloorById")
    Floor deleteFloorById(@QueryParam("floorId") String floorId);

    @POST
    @Path("/addFloorToFacility")
    Floor addFloor(Floor floorToAdd);

    @POST
    @Path("/getOccupantSearchResults")
    SearchResult<Occupant> getOccupantSearchResults(SearchInput searchInput);

    @GET
    @Path("getOccupantSearchEngine")
    ESearchEngine getOccupantSearchEngine();

    @GET
    @Path("/getOccupantsByRoomId")
    List<OccupantSummary> getOccupantsByRoomId(@QueryParam("roomId") String roomId);

    @POST
    @Path("/getOccupantsByRoomIds")
    List<OccupantSummary> getOccupantsByRoomIds(List<String> roomIdList);

    @GET
    @Path("/getRoomsByFacilityId")
    List<Space> getRoomsByFacilityId(@QueryParam("facilityId") String facilityId);

    @GET
    @Path("/getRoomsByFloorId")
    List<Space> getRoomsByFloorId(@QueryParam("floorId") String floorId);

    @GET
    @Path("/getRoomsByOccupantId")
    List<Space> getRoomsByOccupantId(@QueryParam("occupantId") String occupantId);

    @GET
    @Path("/getRoomsByOccupantIds")
    List<Space> getRoomsByOccupantIds(@QueryParam("occupantIds") List<String> occupantIds);

    @POST
    @Path("/createRoom")
    Space createRoom(Space space);

    @GET
    @Path("/deleteRoom")
    Boolean deleteRoom(@QueryParam("id") String id);

    @POST
    @Path("/createOccupant")
    Occupant createOccupant(Occupant occupant);

    @GET
    @Path("/deleteOccupantById")
    Occupant deleteOccupantById(@QueryParam("occupantId") String occupantId);

    @POST
    @Path("/updateFloor")
    Floor updateFloor(Floor floorToUpdate);

    @POST
    @Path("/updateOccupant")
    Occupant updateOccupant(Occupant occupant);

    @POST
    @Path("/updateRoom")
    Space updateRoom(Space space);

    @POST
    @Path("/updateRoomAdditional")
    Space updateRoomAdditional(RoomAdditional roomAdditional);

    @POST
    @Path("/updateRoomAttributes")
    Space updateRoomAttributes(@QueryParam("roomId") String roomId, List<RoomAttribute> roomAttribute) throws ApplicationException;

    @POST
    @Path("/updateRoomAudit")
    Space updateRoomAudit(RoomAudit roomAudit);

    @POST
    @Path("/updateRoomClassification")
    Space updateRoomClassification(RoomClassification roomClassification);

    @POST
    @Path("/updateRoomCleaningRequirement")
    Space updateRoomCleaningRequirement(@QueryParam("roomId") String roomId, RoomCleaningRequirement roomCleaningRequirement);

    @POST
    @Path("/updateRoomHeader")
    Space updateRoomHeader(RoomHeader roomHeader);

    @POST
    @Path("/updateRoomOccupancy")
    Space updateRoomOccupancy(@QueryParam("roomId") String roomId, List<OccupantSummary> occupants);

    @POST
    @Path("/updateRoomMeasurement")
    Space updateRoomMeasurement(@QueryParam("roomId") String roomId, RoomMeasurement roomMeasurement);

    @POST
    @Path("/updateRoomHazards")
    Space updateRoomHazards(@QueryParam("roomId") String roomId, List<RoomHazard> roomHazards) throws ApplicationException;

    @POST
    @Path("/updateRoomCommunication")
    Space updateRoomCommunication(RoomCommunication roomCommunication) throws ApplicationException;

    @POST
    @Path("/updateRoomDataDrops")
    Space updateRoomDataDrops(@QueryParam("roomId") String roomId, List<RoomDataDrop> roomDataDrops) throws ApplicationException;

    @GET
    @Path("/updateRoomActive")
    Boolean updateRoomActive(@QueryParam("roomId") String roomId, @QueryParam("isActive") Boolean isActive) throws ApplicationException;

    @POST
    @Path("/saveRoomNote")
    Space saveRoomNote(@QueryParam("roomId") String roomId, Note roomNote) throws ApplicationException;

    @GET
    @Path("/deleteRoomNote")
    Space deleteRoomNote(@QueryParam("roomId") String roomId, @QueryParam("noteId") String noteId) throws ApplicationException;

    @POST
    @Path("/saveRoomAttachment")
    Attachment saveRoomAttachment(@QueryParam("roomId") String roomId, Attachment attachmentToSave) throws ApplicationException;

    @GET
    @Path("/removeRoomAttachment")
    boolean removeRoomAttachment(@QueryParam("roomId") String roomId, @QueryParam("fileId") String fileId) throws ApplicationException;

    @GET
    @Path("/getMaxUploadSize")
    Integer getMaxUploadSize();

    @GET
    @Path("/getMaxSpaceAttachmentSize")
    Integer getMaxSpaceAttachmentSize();

    @GET
    @Path("/searchRooms")
    List<Space> searchRooms(@QueryParam("searchInput") String searchInput);

    @GET
    @Path("/getZoneById")
    Zone getZoneById(@QueryParam("zoneId") String zoneId);

    @GET
    @Path("/getZonesByFacilityId")
    List<Zone> getZonesByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/deleteZoneById")
    Zone deleteZoneById(@QueryParam("zoneId") String zoneId) throws ApplicationException;

    @POST
    @Path("/addZone")
    Zone addZone(Zone zone) throws ApplicationException;

    @POST
    @Path("/updateZone")
    Zone updateZone(Zone zone) throws ApplicationException;

    @GET
    @Path("/getAllCustomFields")
    List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId);

    @GET
    @Path("/getAllCustomFieldValues")
    List<CustomFieldValue> getAllCustomFieldValues(@QueryParam("id") String id);

    @POST
    @Path("/addCustomField")
    CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                               @NotNull CustomField customField);

    @POST
    @Path("/updateCustomField")
    CustomField updateCustomField(@NotNull CustomField customField);

    @POST
    @Path("/deleteCustomField")
    void deleteCustomField(@NotNull CustomField customField);

    @GET
    @Path("/checkIfCustomFieldValuesExist")
    boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId);

    @GET
    @Path("/checkDuplicateLabel")
    boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
                                @QueryParam("label") String label);

    @POST
    @Path("/saveCustomFieldValues")
    List<CustomFieldValue> saveCustomFieldValues(@QueryParam("id") String id, List<CustomFieldValue> customFieldValues);

    @POST
    @Path("/getRoomSearchResults")
    SearchResult<Space> getRoomSearchResults(SearchInput searchInput);

    @POST
    @Path("/getFloorSearchResults")
    SearchResult<Floor> getFloorSearchResults(SearchInput searchInput);

    @POST
    @Path("/getSpacesByAuditDateRange")
    List<RoomSummary> getSpacesByAuditDateRange(AuditSearch auditSearch);

    @POST
    @Path("/getSpaceDashboardCounts")
    SpaceDashboardInfo getSpaceDashboardCounts(List<String> facilityIds);

    @GET
    @Path("getRoomSearchEngine")
    ESearchEngine getRoomSearchEngine();

    @GET
    @Path("getFloorSearchEngine")
    ESearchEngine getFloorSearchEngine();

    @POST
    @Path("/bulkUpdateRoomHazardsToRooms")
    Integer bulkUpdateRoomHazardsToRooms(RoomHazardBulkUpdates roomHazardBulkUpdates);

    @POST
    @Path("/bulkUpdateRoomAttributesToRooms")
    Integer bulkUpdateRoomAttributesToRooms(RoomAttributeBulkUpdates roomAttributeBulkUpdates);

    @POST
    @Path("/bulkUpdateRoomOccupanciesToRooms")
    Integer bulkUpdateRoomOccupanciesToRooms(RoomOccupancyBulkUpdates roomOccupancyBulkUpdates);

    @POST
    @Path("/bulkUpdateRoomTypeAndCodeToRooms")
    Integer bulkUpdateRoomTypeAndCodeToRoom(RoomTypeAndCodeBulkUpdate roomTypeAndCodeBulkUpdate);

    @POST
    @Path("/bulkUpdateRoomAuditDataToRooms")
    Integer bulkUpdateRoomAuditDataToRooms(RoomAuditDataBulkUpdate roomAuditDataBulkUpdate);

    @GET
    @Path("/getActiveOccupantsBySite")
    List<Occupant> getActiveOccupantsBySite(@QueryParam("siteId") String siteId, @QueryParam("isActive") Boolean isActive);

    @POST
    @Path("/getActiveOccupantsBySiteIds")
    List<Occupant> getActiveOccupantsBySiteIds(List<String> siteIds, @QueryParam("isActive") Boolean isActive);

    @POST
    @Path("/setRoomsActiveByFacilityIds")
    long setRoomsActiveByFacilityIds(List<String> facilityIds);

    @POST
    @Path("/getRoomsByIds")
    List<Space> getRoomsByIds(List<String> roomIds);

    @POST
    @Path("/bulkUpdateMultiRoomDataToRooms")
    BulkUpdateResult bulkUpdateMultiRoomDataToRooms(RoomBulkMultiUpdate roomBulkMultiUpdate);

    @POST
    @Path("/bulkSetRoomActiveToRooms")
    BulkUpdateResult bulkSetRoomActiveToRooms(List<String> roomIds);

    @POST
    @Path("/bulkSetRoomInactiveToRooms")
    BulkUpdateResult bulkSetRoomInactiveToRooms(List<String> roomIds);

    @GET
    @Path("/getDrawingLegend")
    List<FloorPlanLegendEntry> getDrawingLegend(@QueryParam("floorId") String floorId, @QueryParam("legendType") String legendType);

    @POST
    @Path("/getSpacesByFacilityIds")
    List<Space> getSpacesByFacilityIds(List<String> facilityIds, @QueryParam("isActive") Boolean isActive, @QueryParam("isLimitedInfo") Boolean isLimitedInfo);

    @GET
    @Path("/getFloorCOBieExportDataByFacilityId")
    List<FloorCOBieExportData> getFloorCOBieExportDataByFacilityId(@QueryParam("facilityId") String facilityId);

    @GET
    @Path("/getSpaceCOBieExportDataByFacilityId")
    List<SpaceCOBieExportData> getSpaceCOBieExportDataByFacilityId(@QueryParam("facilityId") String facilityId);

    @GET
    @Path("/getZoneCOBieExportDataByFacilityId")
    List<ZoneCOBieExportData> getZoneCOBieExportDataByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/getCOBieFloor")
    Floor getCOBieFloor(COBieFloorImportSummary cobieFloorImportSummary);

    @POST
    @Path("/getCOBieFloors")
    List<Floor> getCOBieFloors(List<COBieFloorImportSummary> cobieFloorImportSummaries);

    @POST
    @Path("/getCOBieSpace")
    Space getCOBieSpace(COBieSpaceImportSummary cobieSpaceImportSummary);

    @POST
    @Path("/getCOBieSpaces")
    List<Space> getCOBieSpaces(List<COBieSpaceImportSummary> cobieSpaceImportSummaries);

    @POST
    @Path("/createCOBieZone")
    Zone createCOBieZone(COBieZoneImportSummary cobieZoneImportSummary);

    @POST
    @Path("/createCOBieZones")
    BulkUpdateResult createCOBieZones(List<COBieZoneImportSummary> cobieZoneImportSummaries);

    @GET
    @Path("/getActiveOccupantsByManagedByNode")
    List<Occupant> getActiveOccupantsByManagedByNode(@QueryParam("managedByNodeId") String managedByNodeId);

    @GET
    @Path("/getCOBieFileImportById")
    COBieFileImport getCOBieFileImportById(@QueryParam("cobieFileImportId") String cobieFileImportId);

    @POST
    @Path("/getSpaceRefListByRoomNumberList")
    List<SpaceRef> getSpaceRefListByRoomNumberList(@QueryParam("facilityId") String facilityId, List<String> roomNumberList);

    @POST
    @Path("/getRoomAttributeType")
    AttributeType getRoomAttributeType(@QueryParam("attributeType") String attributeType, @QueryParam("attributeName") String attributeName);

    @POST
    @Path("/getRoomHazardType")
    HazardType getRoomHazardType(String attributeValue);

    @GET
    @Path("/getDesignSpaceType")
    SpaceType getSpaceTypeBySubtype(@QueryParam("code") String code);

    @POST
    @Path("/syncFacilityManagedByNodeRef")
    int syncFacilityManagedByNodeRef(@NotNull @QueryParam("facilityId") String facilityId, @NotNull OrganizationRef organizationRef);

    @GET
    @Path("/getFloorByFloorNumber")
    Floor getFloorByFloorNumber(@NotNull @QueryParam("facilityId") String facilityId,
            @NotNull @QueryParam("floorNumber") String floorNumber);

    @POST
    @Path("/getCOBieZone")
    Zone getCOBieZone(COBieZoneImportSummary summary);

    @GET
    @Path("/getFacilityZoneByTypeId")
    Zone getFacilityZoneByTypeId(@NotNull @QueryParam("facilityId") String facilityId,
            @NotNull @QueryParam("zoneTypeId") String zoneTypeId);

    @POST
    @Path("/updateCOBieZone")
    Zone updateCOBieZone(COBieZoneImportSummary cobieZoneImportSummary);
}
