package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.Custodian;
import logicole.common.datamodels.asset.management.ECustodianType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;

@Path("/custodian")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICustodianMicroserviceApi extends IMicroserviceApi {
    @GET
    @Path("/getCustodianRecordById")
    Custodian getCustodianRecordById(@QueryParam("id") String id);

    @GET
    @Path("/getCustodiansBySiteId")
    List<Custodian> getCustodiansBySiteId(@QueryParam("siteId") String siteId);

    @POST
    @Path("/createCustodian")
    Custodian createCustodian(Custodian custodian);

    @POST
    @Path("/getCustodianByOrgAndCustomer")
    Custodian getCustodianByOrgAndCustomer(@QueryParam("customerId") String customerId,
                                           @QueryParam("currentNodeRefId") String currentNodeRefId,
                                           ECustodianType custodianType);

    @POST
    @Path("/saveCustodianInformation")
    Custodian saveCustodianInformation(Custodian custodian);

    @POST
    @Path("/saveInventoryInformation")
    Custodian saveInventoryInformation(@QueryParam("id") String id, Date nextInventoryDate);

    @POST
    @Path("/removeCustodianNote")
    Custodian removeCustodianNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/saveCustodianNote")
    Custodian saveCustodianNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/updateUserProfileRefs")
    int updateUserProfileRefs(UserProfileRef userProfileRef);

    @POST
    @Path("/updateManagedByNodeRefs")
    int updateManagedByNodeRefs(OrganizationRef organizationRef);

    @POST
    @Path("/updateCustomerRefs")
    int updateCustomerRefs(OrganizationRef organizationRef);

    @GET
    @Path("/removeCustodian")
    boolean removeCustodian(@QueryParam("id") String id);

    @GET
    @Path("/removeSubcustodian")
    boolean removeSubcustodian(@QueryParam("id") String id);

    @POST
    @Path("/saveSubcustodian")
    Custodian saveSubcustodian(Custodian custodian);

    @GET
    @Path("/checkIfSubcustodianAssignedToCustomer")
    boolean checkIfSubcustodianAssignedToCustomer(@QueryParam("id") String id);

    @GET
    @Path("/removeAllSubcustodiansAtCustomer")
    boolean removeAllSubcustodiansAtCustomer(@QueryParam("id") String id);

    @GET
    @Path("/getSubCustodiansByCustomerId")
    List<Custodian> getSubCustodiansByCustomerId(@QueryParam("customerId") String customerId);

    @GET
    @Path("/getAssignedEquipmentForSubcustodian")
    List<Asset> getAssignedEquipmentForSubcustodian(@QueryParam("subcustodianId") String subcustodianId);

    @GET
    @Path("/getAssignableEquipmentByCustomerId")
    List<Asset> getAssignableEquipmentByCustomerId(@QueryParam("customerId") String customerId);

    @POST
    @Path("/saveAssignedEquipmentForSubcustodian")
    List<Asset> saveAssignedEquipmentForSubcustodian(List<String> ids, @QueryParam("subcustodianId") String subcustodianId);

}
