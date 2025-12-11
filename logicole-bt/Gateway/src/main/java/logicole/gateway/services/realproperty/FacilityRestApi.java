package logicole.gateway.services.realproperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityAcquisition;
import logicole.common.datamodels.realproperty.facility.FacilityAdditional;
import logicole.common.datamodels.realproperty.facility.FacilityAddress;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContact;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContactDetail;
import logicole.common.datamodels.realproperty.facility.FacilityChildrenStatus;
import logicole.common.datamodels.realproperty.facility.FacilityClassification;
import logicole.common.datamodels.realproperty.facility.FacilityCondition;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
import logicole.common.datamodels.realproperty.facility.FacilityDmlssSync;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;
import logicole.common.datamodels.realproperty.facility.FacilityFunding;
import logicole.common.datamodels.realproperty.facility.FacilityGeoLocation;
import logicole.common.datamodels.realproperty.facility.FacilityGrant;
import logicole.common.datamodels.realproperty.facility.FacilityHeader;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;
import logicole.common.datamodels.realproperty.facility.FacilityReview;
import logicole.common.datamodels.realproperty.facility.FacilityStructural;
import logicole.common.datamodels.realproperty.facility.FacilitySummary;
import logicole.common.datamodels.realproperty.lookupdata.facility.AssetReviewTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityAttributeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityDashboardInfo;
import logicole.common.datamodels.realproperty.lookupdata.facility.PermitTypeRef;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.MultiPartFormUtil;
import logicole.gateway.rest.ExternalRestApi;
import org.apache.commons.io.IOUtils;
import org.jboss.resteasy.annotations.providers.multipart.PartType;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Api(tags = {"Facility"})
@ApplicationScoped
@Path("/facility")
public class FacilityRestApi extends ExternalRestApi<FacilityService> {

    @Inject
    private MultiPartFormUtil uploadUtil;

    @GET
    @Path("/getFacilityById")
    public Facility getFacilityById(@QueryParam("id") String id) {
        return service.getFacilityById(id);
    }

    @GET
    @Path("getActiveFacilities")
    public List<FacilitySummary> getActiveFacilities() {
        return service.getActiveFacilities();
    }

    @POST
    @Path("/getFacilitySummaries")
    public List<FacilitySummary> getFacilitySummaries(SearchInput searchInput) {
        return service.getFacilitySummaries(searchInput);
    }

    @POST
    @Path("/getFacilitiesByIds")
    public List<Facility> getFacilitiesByIds(List<String> ids) {
        return service.getFacilitiesByIds(ids);
    }

    @GET
    @Path("/getFacilitiesBySiteUid")
    public List<FacilitySummary> getFacilitiesBySiteUid(@QueryParam("rpsuid") String rpsuid) {
        return service.getFacilitiesBySiteUid(rpsuid, false);
    }

    @GET
    @Path("/getActiveFacilitiesBySiteUid")
    public List<FacilitySummary> getActiveFacilitiesBySiteUid(@QueryParam("rpsuid") String rpsuid) {
        return service.getActiveFacilitiesBySiteUid(rpsuid, true);
    }
    
    @GET
    @Path("/getFacilitiesBySiteId")
    public List<FacilitySummary> getFacilitiesBySiteId(@QueryParam("siteId") String siteId) {
        return service.getFacilitiesBySiteId(siteId);
    }
    
    @POST
    @Path("/createFacility")
    public Facility createFacility(@QueryParam("siteUid") String siteUid, Facility facility) {
        return service.createFacility(siteUid, facility);
    }

    @POST
    @Path("/updateFacility")
    public Facility updateFacility(Facility facility) {
        return service.updateFacility(facility);
    }


    @GET
    @Path("/setFacilityActive")
    public Facility setFacilityActive(@QueryParam("id") String id, @QueryParam("cascade") Boolean cascade) {
        return service.setFacilityActive(id, cascade);
    }

    @GET
    @Path("/setFacilityInactive")
    public Facility setFacilityInactive(@QueryParam("id") String id) {
        return service.setFacilityInactive(id);
    }

    @POST
    @Path("/updateFacilityAddress")
    public FacilityAddress updateFacilityAddress(FacilityAddress facilityAddress) {
        return service.updateFacilityAddress(facilityAddress);
    }

    @GET
    @Path("/getFacilityChildrenStatusCounts")
    public List<FacilityChildrenStatus> getFacilityChildrenStatusCounts(@QueryParam("id") String id, @QueryParam("isActive") Boolean isActive) {
        return service.getFacilityChildrenStatusCounts(id, isActive);
    }

    @POST
    @Path("/updateFacilityGeoLocation")
    public FacilityGeoLocation updateFacilityGeoLocation(FacilityGeoLocation facilityGeoLocation) {
        return service.updateFacilityGeoLocation(facilityGeoLocation);
    }

    @GET
    @Path("/getFacilityAllocationByFacilityId")
    public List<FacilityAllocation> getFacilityAllocationByFacilityId(@QueryParam("facilityId") String facilityId,
                                                                      @QueryParam("includeDeletedDmisIds") boolean includeDeletedDmisIds) {
        return service.getFacilityAllocationByFacilityId(facilityId, includeDeletedDmisIds);
    }

    @POST
    @Path("/addFacilityAllocation")
    public FacilityAllocation addFacilityAllocation(@QueryParam("isForNewFacility") boolean isForNewFacility,
                                                    FacilityAllocation allocation) {
        return service.addFacilityAllocation(allocation, isForNewFacility);
    }

    @POST
    @Path("/updateFacilityAllocation")
    public FacilityAllocation updateFacilityAllocation(FacilityAllocation allocation) {
        return service.updateFacilityAllocation(allocation);
    }

    @GET
    @Path("/deleteFacilityAllocation")
    public boolean deleteFacilityAllocation(@QueryParam("id") String id) {
        return service.deleteFacilityAllocation(id);
    }

    @GET
    @Path("/getFacilityFunctionByFacilityId")
    public List<FacilityFunction> getFacilityFunctionByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getFacilityFunctionByFacilityId(facilityId);
    }

    @POST
    @Path("addFacilityFunction")
    public FacilityFunction addFacilityFunction(@QueryParam("isForNewFacility") boolean isForNewFacility,
                                                FacilityFunction facilityFunction) {
        return service.addFacilityFunction(facilityFunction);
    }

    @POST
    @Path("updateFacilityFunction")
    public FacilityFunction updateFacilityFunction(FacilityFunction facilityFunction) {
        return service.updateFacilityFunction(facilityFunction);
    }

    @GET
    @Path("deleteFacilityFunction")
    public boolean deleteFacilityFunction(@QueryParam("id") String id) {
        return service.deleteFacilityFunction(id);
    }

    @GET
    @Path("/getFacilityConfigurationByFacilityId")
    public List<FacilityConfiguration> getFacilityConfigurationByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getFacilityConfigurationByFacilityId(facilityId);
    }

    @POST
    @Path("addFacilityConfiguration")
    public FacilityConfiguration addFacilityConfiguration(@QueryParam("isForNewFacility") boolean isForNewFacility,
                                                          FacilityConfiguration facilityConfiguration) {
        return service.addFacilityConfiguration(facilityConfiguration, isForNewFacility);
    }

    @POST
    @Path("updateFacilityConfiguration")
    public FacilityConfiguration updateFacilityConfiguration(FacilityConfiguration facilityConfiguration) {
        return service.updateFacilityConfiguration(facilityConfiguration);
    }

    @GET
    @Path("deleteFacilityConfiguration")
    public boolean deleteFacilityConfiguration(@QueryParam("id") String id) {
        return service.deleteFacilityConfiguration(id);
    }

    @GET
    @Path("/getFacilityMeasurementByFacilityId")
    public List<FacilityMeasurement> getFacilityMeasurementByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getFacilityMeasurementByFacilityId(facilityId);
    }

    @POST
    @Path("/addFacilityMeasurement")
    public FacilityMeasurement addFacilityMeasurement(@QueryParam("isForNewFacility") boolean isForNewFacility,
                                                      FacilityMeasurement measurement) {
        return service.addFacilityMeasurement(measurement);
    }

    @POST
    @Path("/updateFacilityMeasurement")
    public FacilityMeasurement updateFacilityMeasurement(FacilityMeasurement measurement) {
        return service.updateFacilityMeasurement(measurement);
    }

    @GET
    @Path("/deleteFacilityMeasurement")
    public boolean deleteFacilityMeasurement(@QueryParam("id") String id) {
        return service.deleteFacilityMeasurement(id);
    }

    @GET
    @Path("/getFacilityConditionByFacilityId")
    public FacilityCondition getFacilityConditionByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getFacilityConditionByFacilityId(facilityId);
    }


    @POST
    @Path("/updateFacilityCondition")
    public FacilityCondition updateFacilityCondition(FacilityCondition condition) {
        return service.updateFacilityCondition(condition);
    }

    @POST
    @Path("/updateFacilityContacts")
    public List<FacilityBusinessContactDetail> updateFacilityContacts(@NotNull @QueryParam("id") String id, List<FacilityBusinessContact> contacts) {
        return service.updateFacilityContacts(id, contacts);
    }
    @GET
    @Path("/getFacilityNotes")
    public List<Note> getFacilityNotes(@QueryParam("facilityId") String facilityId) {
        return service.getFacilityNotes(facilityId);
    }

    @POST
    @Path("/saveFacilityNote")
    public Facility saveFacilityNote(@QueryParam("facilityId") String facilityId, Note note) {
        return service.saveFacilityNote(facilityId, note);
    }

    @POST
    @Path("/saveFacilityNotes")
    public Facility saveFacilityNotes(@QueryParam("facilityId") String facilityId, List<Note> notes) {
        return service.saveFacilityNotes(facilityId, notes);
    }

    @GET
    @Path("/deleteFacilityNote")
    public Facility deleteFacilityNote(@QueryParam("facilityId") String facilityId, @QueryParam("noteId") String noteId) {
        return service.deleteFacilityNote(facilityId, noteId);
    }

    @POST
    @Path("/deleteFacilityNotes")
    public Facility deleteFacilityNotes(@QueryParam("facilityId") String facilityId, List<String> noteIds) {
        return service.deleteFacilityNotes(facilityId, noteIds);
    }

    @GET
    @Path("/getFacilityOccupancyByFacilityId")
    public List<FacilityOccupancy> getFacilityOccupancyByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getFacilityOccupancyByFacilityId(facilityId);
    }

    @POST
    @Path("/addFacilityOccupancy")
    public FacilityOccupancy addFacilityOccupancy(@QueryParam("isForNewFacility") boolean isForNewFacility,
                                                  FacilityOccupancy occupancy) {
        return service.addFacilityOccupancy(occupancy, isForNewFacility);
    }

    @POST
    @Path("/updateFacilityOccupancy")
    public FacilityOccupancy updateFacilityOccupancy(FacilityOccupancy occupancy) {
        return service.updateFacilityOccupancy(occupancy);
    }

    @GET
    @Path("/deleteFacilityOccupancy")
    public boolean deleteFacilityOccupancy(@QueryParam("id") String id) {
        return service.deleteFacilityOccupancy(id);
    }

    @GET
    @Path("/getFacilityPermitByFacilityId")
    public List<FacilityPermit> getFacilityPermitByFacilityId(@QueryParam("id") String id) {
        return service.getFacilityPermitByFacilityId(id);
    }

    @POST
    @Path("/addFacilityPermit")
    public FacilityPermit addFacilityPermit(@QueryParam("isForNewFacility") boolean isForNewFacility,
                                            FacilityPermit facilityPermit) {
        return service.addFacilityPermit(facilityPermit, isForNewFacility);
    }

    @POST
    @Path("/updateFacilityPermit")
    public FacilityPermit updateFacilityPermit(FacilityPermit facilityPermit) {
        return service.updateFacilityPermit(facilityPermit);
    }

    @GET
    @Path("/deleteFacilityPermit")
    public boolean deleteFacilityPermit(@QueryParam("id") String id) {
        return service.deleteFacilityPermit(id);
    }

    @GET
    @Path("/getFacilityReviewByFacilityId")
    public List<FacilityReview> getFacilityReviewByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getFacilityReviewByFacilityId(facilityId);
    }

    @POST
    @Path("/updateFacilityReview")
    public boolean updateFacilityReview(List<FacilityReview> facilityReviews) {
        return service.updateFacilityReviews(facilityReviews);
    }

    @POST
    @Path("/uploadFile")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Upload a file")
    @ApiImplicitParams(
            {
                    @ApiImplicitParam(value = "Select a file to upload",
                            dataType = "java.io.File", name = "file",
                            paramType = "formData", required = true)
            })
    public FileManager uploadFile(@ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form) {
        byte[] content;

        InputPart inputPart = uploadUtil.getInputPart(form, "file");
        String uploadedFileName = uploadUtil.getFileName(inputPart.getHeaders());

        try {
            InputStream inputStream = inputPart.getBody(InputStream.class, null);
            content = IOUtils.toByteArray(inputStream);
        } catch (IOException ioe) {
            throw new ApplicationException("Unable to upload file " + uploadedFileName);
        }

        Integer maxUploadSize = service.getMaxFacilityAttachmentSize();
        if (content.length > maxUploadSize) {
            throw new ApplicationException(
                    "File size exceeds max size of " + maxUploadSize + " bytes");
        }

        return service.uploadFile(content, uploadedFileName);
    }

    @GET
    @Path("/getMaxUploadSize")
    public Integer getMaxUploadSize() {
        return service.getMaxUploadSize();
    }

    @POST
    @Path("/saveAttachment")
    public Attachment saveAttachment(@QueryParam("facilityId") String facilityId, Attachment attachmentToSave) {
        return service.saveAttachment(facilityId, attachmentToSave);
    }

    @GET
    @Path("/removeAttachment")
    public boolean removeAttachment(@QueryParam("facilityId") String facilityId, @QueryParam("fileId") String fileId) throws IOException, ApplicationException {
        return service.removeAttachment(facilityId, fileId);
    }

    @GET
    @Path("/getFacilityDashboardCounts")
    public FacilityDashboardInfo getFacilityDashboardCounts() {
        return service.getFacilityDashboardCounts();
    }

    @POST
    @Path("/saveAssetReviews")
    public List<FacilityReview> saveAssetReviews(List<FacilityReview> assetReviews) {
        return service.saveAssetReviews(assetReviews);
    }

    @POST
    @Path("/savePermits")
    public List<FacilityPermit> savePermits(List<FacilityPermit> permits) {
        return service.savePermits(permits);
    }

    @GET
    @Path("/getAssetReviewRefs")
    public List<AssetReviewTypeRef> getAssetReviewRefs() {
        return service.getAssetReviewRefs();
    }

    @GET
    @Path("/getPermitTypeRefs")
    public List<PermitTypeRef> getPermitTypeRefs() {
        return service.getPermitTypeRefs();
    }

    @POST
    @Path("/updateFacilityAcquisition")
    public FacilityAcquisition updateFacilityAcquisition(FacilityAcquisition facilityAcquisition) {
        return service.updateFacilityAcquisition(facilityAcquisition);
    }

    @POST
    @Path("/updateFacilityFunding")
    public FacilityFunding updateFacilityFunding(FacilityFunding facilityFunding) {
        return service.updateFacilityFunding(facilityFunding);
    }

    @POST
    @Path("/updateFacilityClassification")
    public FacilityClassification updateFacilityClassification(FacilityClassification facilityClassification) {
        return service.updateFacilityClassification(facilityClassification);
    }

    @POST
    @Path("/updateFacilityStructural")
    public FacilityStructural updateFacilityStructural(FacilityStructural facilityStructural) {
        return service.updateFacilityStructural(facilityStructural);
    }

    @POST
    @Path("/updateFacilityAdditional")
    public FacilityAdditional updateFacilityAdditional(FacilityAdditional facilityAdditional) {
        return service.updateFacilityAdditional(facilityAdditional);
    }

    @POST
    @Path("/saveFacilityMeasurements")
    public List<FacilityMeasurement> saveFacilityMeasurements(@QueryParam("isForNewFacility") boolean isForNewFacility,
                                                              List<FacilityMeasurement> facilityMeasurements) {
        return service.saveFacilityMeasurements(facilityMeasurements, isForNewFacility);
    }

    @POST
    @Path("/saveFacilityOccupancies")
    public List<FacilityOccupancy> saveFacilityOccupancies(@QueryParam("isForNewFacility") boolean isForNewFacility,
                                                           List<FacilityOccupancy> facilityOccupancies) {
        return service.saveFacilityOccupancies(facilityOccupancies, isForNewFacility);
    }

    @POST
    @Path("/updateFacilityHeader")
    public FacilityHeader updateFacilityHeader(FacilityHeader facilityHeader) {
        return service.updateFacilityHeader(facilityHeader);
    }

    @GET
    @Path("/isFacilityRpuidUnique")
    public boolean isFacilityRpuidUnique(@QueryParam("rpuid") String rpuid) {
        return service.isFacilityRpuidUnique(rpuid);
    }

    @GET
    @Path("/getMaxFacilityAttachmentSize")
    public Integer getMaxFacilityAttachmentSize() {
        return service.getMaxFacilityAttachmentSize();
    }

    @POST
    @Path("/processRealPropertyDataSyncResponse")
    public void processRealPropertyDataSyncResponse(RealPropertyDataSyncResponse response) {
        service.processRealPropertyDataSyncResponse(response);
    }

    @POST
    @Path("/sendFacilityInDmlss")
    public Facility sendFacilityInDmlss(@QueryParam("dodaac") String dodaac, @QueryParam("action") String action, Facility facility) {
        return service.sendFacilityToDmlss(facility, dodaac, action);
    }

    @GET
    @Path("/getFailedFacilitiesToDmlssSync")
    public List<FacilityDmlssSync> getFailedFacilitiesToDmlssSync() {
        return service.getFailedFacilitiesToDmlssSync();
    }

    @GET
    @Path("/reSyncFacilityToDmlss")
    public Facility reSyncFacilityToDmlss(@QueryParam("id") String id) {
        return service.reSyncFacilityToDmlss(id);
    }

    @GET
    @Path("/getFacilitiesRequiringHistoricEvaluation")
    public List<FacilitySummary> getFacilitiesRequiringHistoricEvaluation() {
        return service.getFacilitiesRequiringHistoricEvaluation();
    }

    @GET
    @Path("/getFacilitiesWithExpiringPermits")
    public List<FacilitySummary> getFacilitiesWithExpiringPermits() {
        return service.getFacilitiesWithExpiringPermits();
    }

    @GET
    @Path("/getFacilitiesWithExpiredPermits")
    public List<FacilitySummary> getFacilitiesWithExpiredPermits() {
        return service.getFacilitiesWithExpiredPermits();
    }

    @GET
    @Path("/getFacilityGrantsByFacilityId")
    public List<FacilityGrant> getFacilityGrantsByFacilityId(@QueryParam("facilityId") String facilityId) throws ApplicationException {
        return service.getFacilityGrantsByFacilityId(facilityId);
    }

    @GET
    @Path("/getCurrentFacilityGrantById")
    public FacilityGrant getCurrentFacilityGrantById(@QueryParam("grantId") String grantId) throws ApplicationException {
        return service.getCurrentFacilityGrantById(grantId);
    }

    @POST
    @Path("/addFacilityGrant")
    public FacilityGrant addFacilityGrant(FacilityGrant grant) {
        return service.addFacilityGrant(grant);
    }

    @POST
    @Path("/updateFacilityGrant")
    public FacilityGrant updateFacilityGrant(FacilityGrant grant) {
        return service.updateFacilityGrant(grant);
    }

    @POST
    @Path("/updateFacilityGrantAmendments")
    public FacilityGrant updateFacilityGrantAmendments(FacilityGrant grant) {
        return service.updateFacilityGrantAmendments(grant);
    }

    @GET
    @Path("/deleteFacilityGrant")
    public List<FacilityGrant> deleteFacilityGrant(@QueryParam("grantId") String grantId) {
        return service.deleteFacilityGrant(grantId);
    }

    @GET
    @Path("/getDocumentTypes")
    public List<String> getDocumentTypes() {
        return service.getDocumentTypes();
    }

    @POST
    @Path("/bulkUpdateFacilitiesActive")
    public BulkUpdateResult bulkUpdateFacilitiesActive(@QueryParam("cascadeSetActive") boolean cascade, List<String> facilityIds)  {
        return service.bulkUpdateFacilitiesActive(cascade, facilityIds);
    }

    @POST
    @Path("/bulkUpdateFacilitiesInactive")
    public BulkUpdateResult bulkUpdateFacilitiesInactive(List<String> facilityIds)  {
        return service.bulkUpdateFacilitiesInactive(facilityIds);
    }

    @GET
    @Path("/getActiveFacilitiesByRpsuid")
    public List<FacilitySummary> getActiveFacilitiesByRpsuid(@QueryParam("rpsuid") String rpsuid){
        return service.getActiveFacilitiesByRpsuid(rpsuid);
    }

    @GET
    @Path("/getActiveFacilitiesBySiteId")
    public List<FacilitySummary> getActiveFacilitiesBySiteId(@QueryParam("siteId") String siteId) {
        return service.getActiveFacilitiesBySiteId(siteId);
    }
    
    @GET
    @Path("/getBusinessContactRefs")
    public List<BusinessContactRef> getBusinessContactRefs(@QueryParam("isActive") String isActive) {
        return service.getBusinessContactRefs(isActive);
    }

    @POST
    @Path("/getFacilityContactByBusinessContactId")
    public FacilityBusinessContactDetail getFacilityContactByBusinessContactId(String businessContactId) {
        return service.getFacilityContactByBusinessContactId(businessContactId);
    }

    @POST
    @Path("/getFacilityContactsByIds")
    public List<FacilityBusinessContactDetail> getFacilityContactsByIds(List<FacilityBusinessContact> contacts) {
        return service.getFacilityContactsByIds(contacts);
    }

    @GET
    @Path("/getCOBieExportDataByFacilityId")
    public FacilityCOBieExportData getCOBieExportDataByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getCOBieExportDataByFacilityId(facilityId);
    }

    @GET
    @Path("/getFacilitiesBySiteAndOrg")
    public List<Facility> getFacilitiesBySiteAndOrg(@QueryParam("siteId") String siteId, @QueryParam("managedByNodeRefId") String managedByNodeRefId, @QueryParam("selectedStatus") String selectedStatus) {
        return service.getFacilitiesBySiteAndOrg(siteId, managedByNodeRefId, selectedStatus);
    }
    
    @GET
    @Path("/isManagedByNodeRPFuncEnabled")
    public Boolean isManagedByNodeRPFuncEnabled(@QueryParam("nodeId") String nodeId) {
        return service.isManagedByNodeRPFuncEnabled(nodeId);
    }

    @POST
    @Path("/updateFacilityAttributes")
    public Facility updateFacilityAttributes(@NotNull @QueryParam("id") String id, List<FacilityAttributeRef> facilityAttributes) {
        return service.updateFacilityAttributes(id, facilityAttributes);
    }

    @GET
    @Path("/getMarketByAncestry")
    public Organization getMarketByAncestry(@NotNull @QueryParam("ancestry") String ancestry) {
        return service.getMarketByAncestry(ancestry);
    }
}

