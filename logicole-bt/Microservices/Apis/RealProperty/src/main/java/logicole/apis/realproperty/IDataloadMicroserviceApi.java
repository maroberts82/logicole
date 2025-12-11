package logicole.apis.realproperty;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.facility.*;
import logicole.common.datamodels.realproperty.staging.*;
import logicole.common.general.exception.ApplicationException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/dataload")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IDataloadMicroserviceApi extends IMicroserviceApi {


    @POST
    @Path("/createInstallationFromStagingRecord")
    Installation createInstallationFromStagingRecord(@QueryParam("code") String code, Organization installationOrg) throws ApplicationException;

    @POST
    @Path("/createSiteFromStagingRecord")
    Site createSiteFromStagingRecord(@QueryParam("siteUid") String siteUid, Organization siteOrg) throws ApplicationException;

    @GET
    @Path("/createFacilityFromStagingById")
    Facility createFacilityFromStagingById(@QueryParam("id") String id) throws ApplicationException;

    @POST
    @Path("/insertStagingInstallation")
    List<StagingInstallation> insertStagingInstallation(List<StagingInstallation> stagingInstallations);

    @POST
    @Path("/insertStagingSite")
    List<StagingSite> insertStagingSite(List<StagingSite> stagingSites);

    @GET
    @Path("/createFacilityMeasurementFromStagingByRpsuid")
    List<FacilityMeasurement> createFacilityMeasurementFromStagingByRpsuid(@QueryParam("rpsuid") String rpsuid) throws ApplicationException;

    @GET
    @Path("/updateSiteLocation")
    Integer updateSiteLocation() throws ApplicationException;

    @POST
    @Path("/createStagingInstallation")
    StagingInstallation createStagingInstallation(StagingInstallation stagingInstallation);

    @POST
    @Path("/createStagingSite")
    StagingSite createStagingSite(StagingSite stagingSite);

    @POST
    @Path("/createFacilityFromStagingList")
    List<Facility> createFacilityFromStagingList(List<StagingFacility> stagingFacilities) throws ApplicationException;

    @POST
    @Path("/createFacilityNoteFromStagingList")
    List<Facility> createFacilityNoteFromStagingList(List<StagingFacilityNote> stagingFacilityNotes);

    @POST
    @Path("/createFacilityAllocationFromStagingList")
    List<FacilityAllocation> createFacilityAllocationFromStagingList(List<StagingFacilityAllocation> stagingFacilityAllocations) throws ApplicationException;

    @POST
    @Path("/createFacilityFunctionFromStagingList")
    List<FacilityFunction> createFacilityFunctionFromStagingList(List<StagingFacilityFunction> stagingFacilityFunctionList) throws ApplicationException;

    @POST
    @Path("/createFacilityConfigurationFromStagingList")
    List<FacilityConfiguration> createFacilityConfigurationFromStagingList(List<StagingFacilityConfiguration> stagingFacilityConfigurationList) throws ApplicationException;

    @POST
    @Path("/createFacilityOccupancyFromStagingList")
    List<FacilityOccupancy> createFacilityOccupancyFromStagingList(List<StagingFacilityOccupancy> stagingFacilityOccupancyList) throws ApplicationException;

    @POST
    @Path("/createFacilityPermitFromStagingList")
    List<FacilityPermit> createFacilityPermitFromStagingList(List<StagingFacilityPermit> stagingFacilityPermitList) throws ApplicationException;

    @POST
    @Path("/createFacilityReviewFromStagingList")
    List<FacilityReview> createFacilityReviewFromStagingList(List<StagingFacilityReview> stagingFacilityReviewList) throws ApplicationException;

    @POST
    @Path("/createFacilityAttachmentsFromStagingList")
    List<Attachment> createFacilityAttachmentsFromStagingList(List<StagingFacilityAttachment> stagingFacilityAttachmentList) throws ApplicationException;


    @POST
    @Path("/insertStagingFacilities")
    List<StagingFacility> insertStagingFacilities(List<StagingFacility> stagingFacilities);

    @POST
    @Path("/insertStagingFacilityNotes")
    List<StagingFacilityNote> insertStagingFacilityNotes(List<StagingFacilityNote> stagingFacilityNotes);

    @POST
    @Path("/insertStagingFacilityAllocations")
    List<StagingFacilityAllocation> insertStagingFacilityAllocations(List<StagingFacilityAllocation> stagingFacilityAllocations);

    @POST
    @Path("/insertStagingFacilityFunctions")
    List<StagingFacilityFunction> insertStagingFacilityFunctions(List<StagingFacilityFunction> stagingFacilityFunctionList);

    @POST
    @Path("/insertStagingFacilityConfigurations")
    List<StagingFacilityConfiguration> insertStagingFacilityConfigurations(List<StagingFacilityConfiguration> stagingFacilityConfigurationList);

    @POST
    @Path("/insertStagingFacilityOccupancies")
    List<StagingFacilityOccupancy> insertStagingFacilityOccupancies(List<StagingFacilityOccupancy> stagingFacilityOccupancyList);

    @POST
    @Path("/insertStagingFacilityPermits")
    List<StagingFacilityPermit> insertStagingFacilityPermits(List<StagingFacilityPermit> stagingFacilityPermitList);

    @POST
    @Path("/insertStagingFacilityReviews")
    List<StagingFacilityReview> insertStagingFacilityReviews(List<StagingFacilityReview> stagingFacilityReviewList);

    @POST
    @Path("/insertStagingFacilityAttachments")
    List<StagingFacilityAttachment> insertStagingFacilityAttachments(List<StagingFacilityAttachment> stagingFacilityAttachmentsList);

    @GET
    @Path("/getStagingFacilityAttachments")
    List<StagingFacilityAttachment> getStagingFacilityAttachments(@QueryParam("siteDodaac") String siteDodaac, @QueryParam("dmlssFacilitySerial") String dmlssFacilitySerial);

    @GET
    @Path("/deleteFacilityDataBeforeload")
    void deleteDataBeforeload(@QueryParam("dodaac") String dodaac, @QueryParam("facilitySerial") String facilitySerial, @QueryParam("facilityMigrationContent") EFacilityMigrationContent facilityMigrationContent);

}
