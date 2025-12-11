package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.datamodels.communications.transmitproperty.DmlssHostRef;
import logicole.common.datamodels.dmlss.*;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.equipment.request.SiteNerCustomer;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.staging.*;
import logicole.common.general.exception.ApplicationException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;

@Path("/dmlss")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IDmlssCommunicationsMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/getCustomerOrgData")
    EhrSiteCustomerResponseWrapper getCustomerOrgData(DmlssHost dmlssHost);

    @POST
    @Path("/getOrgData")
    List<DmlssOrg> getOrgData(DmlssHost dmlssHost);

    ///////////////////////////////////////////////
    // GET DMLSS Real PropertyData into Staging....
    ///////////////////////////////////////////////
    @POST
    @Path("/getDmlssInstallation")
    List<StagingInstallation> getDmlssInstallation(DmlssHost dmlssHost);

    @POST
    @Path("/getDmlssInstallationSite")
    List<StagingSite> getDmlssInstallationSite(DmlssHost hostForDodaac)throws ApplicationException;

    @POST
    @Path("/getDmlssFacility")
    List<StagingFacility> getDmlssFacility(DmlssHost hostForDodaac);

    @POST
    @Path("/getDmlssFacilityNotes")
    List<StagingFacilityNote> getDmlssFacilityNotes(DmlssHost hostForDodaac)throws ApplicationException;

    @POST
    @Path("/getDmlssFacilityAllocation")
    List<StagingFacilityAllocation> getDmlssFacilityAllocation(DmlssHost hostForDodaac);

    @POST
    @Path("/getDmlssFacilityFunction")
    List<StagingFacilityFunction> getDmlssFacilityFunction(DmlssHost hostForDodaac) ;

    @POST
    @Path("/getDmlssFacilityConfiguration")
    List<StagingFacilityConfiguration> getDmlssFacilityConfiguration(DmlssHost hostForDodaac);

    @POST
    @Path("/getDmlssFacilityConfigurationByFacilityId")
    List<StagingFacilityConfiguration> getDmlssFacilityConfigurationByFacilityId(DmlssHost hostForDodaac,
                                                                                 @QueryParam("facilitySerial") Integer facilitySerial);

    @POST
    @Path("/getDmlssFacilityOccupancy")
    List<StagingFacilityOccupancy> getDmlssFacilityOccupancy(DmlssHost hostForDodaac);

    @POST
    @Path("/getDmlssFacilityOccupancyById")
    List<StagingFacilityOccupancy> getFacilityOccupancyByFacilityId(DmlssHost hostForDodaac,
                                                                    @QueryParam("facilitySerial") Integer facilitySerial);

    @POST
    @Path("/getDmlssFacilityPermit")
    List<StagingFacilityPermit> getDmlssFacilityPermit(DmlssHost hostForDodaac);

    @POST
    @Path("/getDmlssFacilityPermitsById")
    List<StagingFacilityPermit> getDmlssFacilityPermitsById(DmlssHost hostForDodaac, @QueryParam("facilitySerial") Integer facilitySerial);

    @POST
    @Path("/getDmlssFacilityReview")
    List<StagingFacilityReview> getDmlssFacilityReview(DmlssHost hostForDodaac);

    @POST
    @Path("/getDmlssFacilityAttachments")
    List<StagingFacilityAttachment> getDmlssFacilityAttachments(DmlssHost hostForDodaac, @QueryParam("facilitySerial")  String facilitySerial);

    @GET
    @Path("/findActiveHosts")
    List<CommunicationsDmlssHost> findActiveHosts();

    @GET
    @Path("/getCommsDmlssHostByDodaac")
    CommunicationsDmlssHost getCommsDmlssHostByDodaac(@QueryParam("dodaac") String dodaac);

    @POST
    @Path("/saveHost")
    CommunicationsDmlssHost saveHost(CommunicationsDmlssHost host);

    @POST
    @Path("/deleteHost")
    void deleteHost(CommunicationsDmlssHost host);

    @GET
    @Path("/getCommsDmlssHostById")
    CommunicationsDmlssHost getCommsDmlssHostById(@QueryParam("id") String id);

    @GET
    @Path("/getCommsDmlssHostsByOrgId")
    List<CommunicationsDmlssHost> getCommsDmlssHostsByOrgId(@QueryParam("orgId") String orgId);

    @POST
    @Path("/getDmlssEquipmentRecords")
    List<EquipmentRecord> getDmlssEquipmentRecords(@QueryParam("equipmentLastSyncTime") Date equipmentLastSyncTime,
                                                   @QueryParam("timeoutInMinutes") Integer timeoutInMinutes,
                                                   DmlssServerRef dmlssServerRef);

    @POST
    @Path("/getCriticalInventoryItemsFromDmlss")
    List<DmlssInventoryRecord> getCriticalInventoryItemsFromDmlss(DmlssServerCriticalItemRequest dmlssServerCriticalItemRequest);

    @POST
    @Path("/testDmlssServerConnectivity")
    DmlssServerConnectivityResult testDmlssServerConnectivity(DmlssServerRef dmlssServerRef);

    @POST
    @Path("/getDmlssFacilityRecord")
    List<StagingFacility> getDmlssFacilityRecord(DmlssHost hostForDodaac, @QueryParam("facilitySerial") Integer facilitySerial);

    @POST
    @Path("/getDmlssFacilityAllocationRecord")
    List<StagingFacilityAllocation> getDmlssFacilityAllocationRecord(DmlssHost dmlssHost,@QueryParam("allocSerial") Integer allocSerial);

    @POST
    @Path("/getDmlssFacilityAllocationByFacilityId")
    List<StagingFacilityAllocation> getDmlssFacilityAllocationByFacilityId(DmlssHost dmlssHost,@QueryParam("facilitySerial") Integer facilitySerial);

    @POST
    @Path("/getDmlssFacilityConfigurationRecord")
    List<StagingFacilityConfiguration> getDmlssFacilityConfigurationRecord(DmlssHost dmlssHost, @QueryParam("configSerial") Integer configSerial);

    @POST
    @Path("/getDmlssFacilityOccupancyRecord")
    List<StagingFacilityOccupancy> getDmlssFacilityOccupancyRecord(DmlssHost dmlssHost, @QueryParam("occupancySerial") Integer occupancySerial) ;

    @POST
    @Path("/getDmlssFacilityPermitRecord")
    List<StagingFacilityPermit> getDmlssFacilityPermitRecord(DmlssHost dmlssHost, @QueryParam("facilitySerial") Integer facilitySerial, @QueryParam("permitNumber") String permitNumber) ;

    @POST
    @Path("/getDmlssFacilityReviewRecord")
    List<StagingFacilityReview> getDmlssFacilityReviewRecord(DmlssHost dmlssHost, @QueryParam("facilitySerial") Integer facilitySerial, @QueryParam("eventTypeCode") String eventTypeCode);

    @POST
    @Path("/getDmlssFacilityReviewRecordByDesc")
    List<StagingFacilityReview> getDmlssFacilityReviewRecordByDesc(DmlssHost dmlssHost, @QueryParam("facilitySerial") Integer facilitySerial, @QueryParam("eventTypeDesc") String eventTypeDesc);

    @POST
    @Path("/getDmlssFacilityReviewRecordsByFacilityId")
    List<StagingFacilityReview> getDmlssFacilityReviewRecordsByFacilityId(DmlssHost dmlssHost, @QueryParam("facilitySerial") Integer facilitySerial);

    @POST
    @Path("/doesPermitAlreadyExist")
    boolean doesPermitAlreadyExist(DmlssHost hostForDodaac, @QueryParam("facilitySerial") Integer facilitySerial, @QueryParam("permitNumber") String permitNumber);

    @POST
    @Path("/getSiteNerCustomer")
    List<SiteNerCustomer> getSiteNerCustomer(DmlssHost dmlssHost);

    @POST
    @Path("/getDmlssDodaac")
    String getDmlssDodaac(DmlssHost dmlssHost);

    @POST
    @Path("/getDmlssFacilityAttachmentBytes")
    byte[] getDmlssFacilityAttachmentBytes(DmlssHost dmlssHost, @QueryParam("facilitySerial") String facilitySerial, @QueryParam("facilityFileSerial") String facilityFileSerial);

    @POST
    @Path("/updateCommunicationsDmlssHostRef")
    void updateCommunicationsDmlssHostRef(DmlssHostRef dmlssHostRef);

    @POST
    @Path("updateCommunicationsDmlssHostRefNodeRef")
    void updateCommunicationsDmlssHostRefNodeRef(OrganizationRef nodeRef);
}
