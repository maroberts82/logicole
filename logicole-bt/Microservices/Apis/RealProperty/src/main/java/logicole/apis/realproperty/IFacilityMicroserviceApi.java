package logicole.apis.realproperty;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.*;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityAttributeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityDashboardInfo;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/facility")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFacilityMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getFacilityById")
    Facility getFacilityById(@QueryParam("id") String id);

    @POST
    @Path("/getFacilitiesBySearch")
    List<Facility> getFacilitiesBySearch(SearchInput searchInput);

    @GET
    @Path("/getFacilityIdListByUserOrgId")
    List<String> getFacilityIdListByUserOrgId(@QueryParam("userOrgId") String userOrgId, @QueryParam("selectedStatus") String selectedStatus);

    @POST
    @Path("/getFacilitySummariesBySearch")
    List<FacilitySummary> getFacilitySummariesBySearch(FacilitySearchInput fcSearchInput);

    @POST
    @Path("/getFacilitiesByIds")
    List<Facility> getFacilitiesByIds(List<String> id);

    @GET
    @Path("/getFacilitiesBySiteUid")
    List<FacilitySummary> getFacilitiesBySiteUid(@QueryParam("rpsuid") String rpsuid);

    @GET
    @Path("/getActiveFacilitiesBySiteUid")
    List<FacilitySummary> getActiveFacilitiesBySiteUid(@QueryParam("rpsuid") String rpsuid);

    @GET
    @Path("/getFacilitiesBySiteId")
    List<FacilitySummary> getFacilitiesBySiteId(@QueryParam("siteId") String siteId);
    
    @GET
    @Path("/getActiveFacilitiesBySiteId")
    List<FacilitySummary> getActiveFacilitiesBySiteId(@QueryParam("siteId") String siteId);
    
    @GET
    @Path("/getFacilityByRpuid")
    Facility getFacilityByRpuid(@QueryParam("rpuid") String rpuid);

    @POST
    @Path("/createFacility")
    Facility createFacility(@QueryParam("siteUid") String siteUid, Facility facility) throws ApplicationException;

    @POST
    @Path("/updateFacility")
    Facility updateFacility(Facility facility);

    @GET
    @Path("/setFacilityActive")
    Facility setFacilityActive(@QueryParam("id") String id);

    @GET
    @Path("/setFacilityInactive")
    Facility setFacilityInactive(@QueryParam("id") String id);

    @POST
    @Path("/updateFacilityAddress")
    Facility updateFacilityAddress(FacilityAddress facilityAddress);

    @POST
    @Path("/updateFacilityGeoLocation")
    Facility updateFacilityGeoLocation(FacilityGeoLocation facilityGeoLocation);

    @GET
    @Path("/getFacilityAllocationByFacilityId")
    List<FacilityAllocation> getFacilityAllocationByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/addFacilityAllocation")
    FacilityAllocation addFacilityAllocation(FacilityAllocation allocation) throws ApplicationException;

    @POST
    @Path("/updateFacilityAllocation")
    FacilityAllocation updateFacilityAllocation(FacilityAllocation allocation) throws ApplicationException;

    @GET
    @Path("/deleteFacilityAllocation")
    FacilityAllocation deleteFacilityAllocation(@QueryParam("id") String id) throws ApplicationException;

    @GET
    @Path("/getFacilityFunctionByFacilityId")
    List<FacilityFunction> getFacilityFunctionByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/addFacilityFunction")
    FacilityFunction addFacilityFunction(FacilityFunction facilityFunction) throws ApplicationException;

    @POST
    @Path("/updateFacilityFunction")
    FacilityFunction updateFacilityFunction(FacilityFunction facilityFunction) throws ApplicationException;

    @GET
    @Path("/deleteFacilityFunction")
    FacilityFunction deleteFacilityFunction(@QueryParam("id") String id) throws ApplicationException;

    @GET
    @Path("/getFacilityConfigurationByFacilityId")
    List<FacilityConfiguration> getFacilityConfigurationByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/addFacilityConfiguration")
    FacilityConfiguration addFacilityConfiguration(FacilityConfiguration facilityConfiguration) throws ApplicationException;

    @POST
    @Path("/updateFacilityConfiguration")
    FacilityConfiguration updateFacilityConfiguration(FacilityConfiguration facilityConfiguration) throws ApplicationException;

    @GET
    @Path("/deleteFacilityConfiguration")
    FacilityConfiguration deleteFacilityConfiguration(@QueryParam("id") String id) throws ApplicationException;

    @GET
    @Path("/getFacilityMeasurementByFacilityId")
    List<FacilityMeasurement> getFacilityMeasurementByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/addFacilityMeasurement")
    FacilityMeasurement addFacilityMeasurement(FacilityMeasurement measurement) throws ApplicationException;

    @POST
    @Path("/updateFacilityMeasurement")
    FacilityMeasurement updateFacilityMeasurement(FacilityMeasurement measurement) throws ApplicationException;

    @GET
    @Path("/deleteFacilityMeasurement")
    FacilityMeasurement deleteFacilityMeasurement(@QueryParam("id") String id) throws ApplicationException;

    @GET
    @Path("/getFacilityConditionByFacilityId")
    FacilityCondition getFacilityConditionByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/updateFacilityCondition")
    Facility updateFacilityCondition(FacilityCondition condition) throws ApplicationException;

    @POST
    @Path("/updateFacilityContacts")
    Facility updateFacilityContacts(@NotNull @QueryParam("id") String id, List<FacilityBusinessContact> contacts);

    @GET
    @Path("/getFacilityNotes")
    List<Note> getFacilityNotes(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/saveFacilityNote")
    Facility saveFacilityNote(@QueryParam("facilityId") String facilityId, Note note);

    @POST
    @Path("/saveFacilityNotes")
    Facility saveFacilityNotes(@QueryParam("facilityId") String facilityId, List<Note> notes);

    @POST
    @Path("/deleteFacilityNote")
    Facility deleteFacilityNote(@QueryParam("facilityId") String facilityId, @QueryParam("noteId") String noteId);

    @POST
    @Path("/deleteFacilityNotes")
    Facility deleteFacilityNotes(@QueryParam("facilityId") String facilityId, List<String> noteIds);

    @GET
    @Path("/getFacilityOccupancyByFacilityId")
    List<FacilityOccupancy> getFacilityOccupancyByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/addFacilityOccupancy")
    FacilityOccupancy addFacilityOccupancy(FacilityOccupancy occupancy) throws ApplicationException;

    @POST
    @Path("/updateFacilityOccupancy")
    FacilityOccupancy updateFacilityOccupancy(FacilityOccupancy occupancy) throws ApplicationException;

    @GET
    @Path("/deleteFacilityOccupancy")
    FacilityOccupancy deleteFacilityOccupancy(@QueryParam("id") String id) throws ApplicationException;

    @GET
    @Path("/getFacilityPermitByFacilityId")
    List<FacilityPermit> getFacilityPermitByFacilityId(@QueryParam("id") String id);

    @POST
    @Path("/addFacilityPermit")
    FacilityPermit addFacilityPermit(FacilityPermit facilityPermit) throws ApplicationException;

    @POST
    @Path("/updateFacilityPermit")
    FacilityPermit updateFacilityPermit(FacilityPermit facilityPermit) throws ApplicationException;

    @GET
    @Path("/deleteFacilityPermit")
    FacilityPermit deleteFacilityPermit(@QueryParam("id") String id) throws ApplicationException;

    @GET
    @Path("/getFacilityReviewByFacilityId")
    List<FacilityReview> getFacilityReviewByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/addFacilityReview")
    FacilityReview addFacilityReview(FacilityReview facilityReview) throws ApplicationException;

    @POST
    @Path("/updateFacilityReview")
    FacilityReview updateFacilityReview(FacilityReview facilityReview) throws ApplicationException;

    @GET
    @Path("/deleteFacilityReview")
    FacilityReview deleteFacilityReview(@QueryParam("id") String id) throws ApplicationException;

    @POST
    @Path("/getSiteRefsByFacilityIds")
    List<SiteRef> getSiteRefsByFacilityIds(List<String> facilityIds, @QueryParam("isActive") boolean isActive);

    @GET
    @Path("/getMaxUploadSize")
    Integer getMaxUploadSize();

    @POST
    @Path("/saveAttachment")
    Attachment saveAttachment(@QueryParam("facilityId") String facilityId, Attachment attachmentToSave);

    @GET
    @Path("/removeAttachment")
    boolean removeAttachment(@QueryParam("facilityId") String facilityId, @QueryParam("fileId") String fileId);

    @GET
    @Path("findActiveFacilities")
    List<FacilitySummary> getActiveFacilities();

    @GET
    @Path("/getFacilityDashboardCounts")
    FacilityDashboardInfo getFacilityDashboardCounts();

    @POST
    @Path("/saveAssetReviews")
    List<FacilityReview> saveAssetReviews(List<FacilityReview> assetReviews);

    @POST
    @Path("/savePermits")
    List<FacilityPermit> savePermits(List<FacilityPermit> permits);

    @POST
    @Path("/updateFacilityAcquisition")
    Facility updateFacilityAcquisition(FacilityAcquisition facilityAcquisition) throws ApplicationException;

    @POST
    @Path("/updateFacilityFunding")
    Facility updateFacilityFunding(FacilityFunding facilityAcquisition) throws ApplicationException;

    @POST
    @Path("/updateFacilityClassification")
    FacilityClassification updateFacilityClassification(FacilityClassification facilityClassification);

    @POST
    @Path("/updateFacilityStructural")
    FacilityStructural updateFacilityStructural(FacilityStructural facilityStructural) throws ValidationException;

    @POST
    @Path("/updateFacilityAdditional")
    FacilityAdditional updateFacilityAdditional(FacilityAdditional facilityAdditional);

    @POST
    @Path("/getFacilityEmailNotification")
    EmailMessage getFacilityEmailNotification(@QueryParam("installName") String installName,
                                              FacilityEmailWrapper facilityEmailWrapper) throws ApplicationException;

    @POST
    @Path("/updateFacilityHeader")
    Facility updateFacilityHeader(FacilityHeader facilityHeader) throws ApplicationException;

    @GET
    @Path("/isFacilityRpuidUnique")
    boolean isFacilityRpuidUnique(@QueryParam("rpuid") String rpuid);

    @GET
    @Path("/getMaxFacilityAttachmentSize")
    Integer getMaxFacilityAttachmentSize();

    @POST
    @Path("/processSyncResponse")
    void processSyncResponse(RealPropertyDataSyncResponse response);

    @GET
    @Path("/findBySiteId")
    List<Facility> findBySiteId(@QueryParam("siteId") String siteId);

    @POST
    @Path("/createFacilitySyncResponse")
    void createFacilitySyncResponse(@QueryParam("facilityId") String facilityId,
                                    RealPropertyDataSyncResponse response);

    @POST
    @Path("/createFacilityAllocationSyncResponse")
    void createFacilityAllocationSyncResponse(@QueryParam("facilityId") String facilityId,
                                              RealPropertyDataSyncResponse response);

    @POST
    @Path("/createFacilityFunctionSyncResponse")
    void createFacilityFunctionSyncResponse(@QueryParam("facilityId") String id, RealPropertyDataSyncResponse response);

    @POST
    @Path("/createFacilityConfigurationSyncResponse")
    void createFacilityConfigurationSyncResponse(@QueryParam("facilityId") String id, RealPropertyDataSyncResponse response);

    @POST
    @Path("/createFacilityMeasurementSyncResponse")
    void createFacilityMeasurementSyncResponse(@QueryParam("facilityId") String id, RealPropertyDataSyncResponse response);

    @POST
    @Path("/createFacilityOccupancySyncResponse")
    void createFacilityOccupancySyncResponse(@QueryParam("facilityId") String id, RealPropertyDataSyncResponse response);

    @POST
    @Path("/createFacilityPermitSyncResponse")
    void createFacilityPermitSyncResponse(@QueryParam("facilityId") String id, RealPropertyDataSyncResponse response);

    @POST
    @Path("/createFacilityReviewSyncResponse")
    void createFacilityReviewSyncResponse(@QueryParam("facilityId") String id, RealPropertyDataSyncResponse response);

    @POST
    @Path("/updateFacilitySyncResponse")
    void updateFacilitySyncResponse(RealPropertyDataSyncResponse response);

    @POST
    @Path("/updateFacilityAllocationSyncResponse")
    void updateFacilityAllocationSyncResponse(RealPropertyDataSyncResponse response);

    @POST
    @Path("/updateFacilityConfigurationSyncResponse")
    void updateFacilityConfigurationSyncResponse(RealPropertyDataSyncResponse response);

    @POST
    @Path("/updateFacilityFunctionSyncResponse")
    void updateFacilityFunctionSyncResponse(RealPropertyDataSyncResponse response);

    @POST
    @Path("/updateFacilityMeasurementSyncResponse")
    void updateFacilityMeasurementSyncResponse(RealPropertyDataSyncResponse response);

    @POST
    @Path("/updateFacilityOccupancySyncResponse")
    void updateFacilityOccupancySyncResponse(RealPropertyDataSyncResponse response);

    @POST
    @Path("/updateFacilityPermitSyncResponse")
    void updateFacilityPermitSyncResponse(RealPropertyDataSyncResponse response);

    @POST
    @Path("/updateFacilityReviewSyncResponse")
    void updateFacilityReviewSyncResponse(RealPropertyDataSyncResponse response);

    @GET
    @Path("/findFacilityByDataSyncRequestId")
    Facility findFacilityByDataSyncRequestId(@QueryParam("requestId") String requestId);

    @GET
    @Path("/getFacilityMeasurementByFacilityIdType")
    FacilityMeasurement getFacilityMeasurementByFacilityIdType(@QueryParam("id") String id, @QueryParam("type") String type);

    @GET
    @Path("/createCategoryCodeRefObjects")
    InitializationRoutineResult createCategoryCodeRefObjects();

    @POST
    @Path("/getFacilitiesByNodeIdentifiers")
    List<FacilitySummary> getFacilitiesByNodeIdentifiers(List<String> nodeIdentifiers, String selectedStatus);

    @GET
    @Path("/getFailedFacilitiesToDmlssSync")
    List<Facility> getFailedFacilitiesToDmlssSync();

    @GET
    @Path("/getFacilityByImageDataId")
    Facility getFacilityByImageDataId(@QueryParam("imageDataId") String imageDataId);

    @GET
    @Path("/getFacilityAllocationByImageDataId")
    FacilityAllocation getFacilityAllocationByImageDataId(@QueryParam("imageDataId") String imageDataId);

    @GET
    @Path("/getFacilityConfigurationByImageDataId")
    FacilityConfiguration getFacilityConfigurationByImageDataId(@QueryParam("imageDataId") String imageDataId);

    @GET
    @Path("/getFacilityFunctionByImageDataId")
    FacilityFunction getFacilityFunctionByImageDataId(@QueryParam("imageDataId") String imageDataId);

    @GET
    @Path("/getFacilitMeasurementyByImageDataId")
    FacilityMeasurement getFacilityMeasurementByImageDataId(@QueryParam("imageDataId") String imageDataId);

    @GET
    @Path("/getFacilityPermitByImageDataId")
    FacilityPermit getFacilityPermitByImageDataId(@QueryParam("imageDataId") String imageDataId);

    @GET
    @Path("/getFacilityReviewByImageDataId")
    FacilityReview getFacilityReviewByImageDataId(@QueryParam("imageDataId") String imageDataId);

    @GET
    @Path("/getFacilityOccupancyByImageDataId")
    FacilityOccupancy getFacilityOccupancyByImageDataId(@QueryParam("imageDataId") String imageDataId);

    @GET
    @Path("/getFacilitiesRequiringHistoricEvaluation")
    List<FacilitySummary> getFacilitiesRequiringHistoricEvaluation();

    @GET
    @Path("/getFacilitiesWithExpiringPermits")
    List<FacilitySummary> getFacilitiesWithExpiringPermits();

    @GET
    @Path("/getFacilitiesWithExpiredPermits")
    List<FacilitySummary> getFacilitiesWithExpiredPermits();

    @GET
    @Path("/getFacilityGrantsByFacilityId")
    List<FacilityGrant> getFacilityGrantsByFacilityId(@QueryParam("facilityId") String facilityId) throws ApplicationException;

    @GET
    @Path("/getCurrentFacilityGrantById")
    FacilityGrant getCurrentFacilityGrantById(@QueryParam("grantId") String grantId) throws ApplicationException;

    @POST
    @Path("/addFacilityGrant")
    FacilityGrant addFacilityGrant(FacilityGrant grant) throws ApplicationException;

    @POST
    @Path("/updateFacilityGrant")
    FacilityGrant updateFacilityGrant(FacilityGrant grant) throws ApplicationException;

    @POST
    @Path("/updateFacilityGrantAmendments")
    FacilityGrant updateFacilityGrantAmendments(FacilityGrant grant) throws ApplicationException;

    @GET
    @Path("/deleteFacilityGrant")
    List<FacilityGrant> deleteFacilityGrant(@QueryParam("grantId") String grantId) throws ApplicationException;

    @GET
    @Path("/getDocumentTypes")
    List<String> getDocumentTypes();

    @POST
    @Path("/bulkUpdateFacilitiesActive")
    BulkUpdateResult bulkUpdateFacilitiesActive(List<String> facilityIds);

    @POST
    @Path("/bulkUpdateFacilitiesInactive")
    BulkUpdateResult bulkUpdateFacilitiesInactive(List<String> facilityIds);

    @GET
    @Path("/getCOBieExportDataByFacilityId")
    FacilityCOBieExportData getCOBieExportDataByFacilityId(@QueryParam("facilityId") String facilityId);

    @GET
    @Path("/getFacilitiesBySiteAndOrg")
    List<Facility> getFacilitiesBySiteAndOrg(@QueryParam("siteId") String siteId, @QueryParam("managedByNodeRefId") String managedByNodeRefId, @QueryParam("selectedStatus") String selectedStatus);

    @GET
    @Path("/isContactInFacility")
    boolean isContactInFacility(@QueryParam("contactId") String contactId);

    @POST
    @Path("/updateFacilityAttributes")
    Facility updateFacilityAttributes(@QueryParam("id") String id, List<FacilityAttributeRef> facilityAttributeRef) throws ApplicationException;

}

