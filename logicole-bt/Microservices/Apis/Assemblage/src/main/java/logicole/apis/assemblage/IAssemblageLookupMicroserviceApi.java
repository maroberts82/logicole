package logicole.apis.assemblage;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.assemblage.*;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/lookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAssemblageLookupMicroserviceApi  extends IMicroserviceApi {

    @POST
    @Path("/getCommingledCodes")
    List<CommingledCode> getCommingledCodes(OrganizationRef currentNodRef);

    @POST
    @Path("/createCommingledCode")
    List<CommingledCode> createCommingledCode(CommingledCode commingledCode);

    @POST
    @Path("/updateCommingledCode")
    List<CommingledCode> updateCommingledCode(CommingledCode commingledCode);

    @POST
    @Path("/deleteCommingledCode")
    List<CommingledCode> deleteCommingledCode(CommingledCode commingledCode);

    @POST
    @Path("/getCriticalCodes")
    List<CriticalCode> getCriticalCodes(OrganizationRef currentNodRef);

    @POST
    @Path("/createCriticalCode")
    List<CriticalCode> createCriticalCode(CriticalCode criticalCode);

    @POST
    @Path("/updateCriticalCode")
    List<CriticalCode> updateCriticalCode(CriticalCode criticalCode);

    @POST
    @Path("/deleteCriticalCode")
    List<CriticalCode> deleteCriticalCode(CriticalCode criticalCode);

    @POST
    @Path("/getDeferredCodes")
    List<DeferredCode> getDeferredCodes(OrganizationRef currentNodRef);

    @POST
    @Path("/createDeferredCode")
    List<DeferredCode> createDeferredCode(DeferredCode deferredCode);

    @POST
    @Path("/updateDeferredCode")
    List<DeferredCode> updateDeferredCode(DeferredCode deferredCode);

    @POST
    @Path("/deleteDeferredCode")
    List<DeferredCode> deleteDeferredCode(DeferredCode deferredCode);

    @GET
    @Path("/getOperationalStatuses")
    List<OperationalStatus> getOperationalStatuses();

    @GET
    @Path("/getEquipmentReportingCodes")
    List<EquipmentReportingCode> getEquipmentReportingCodes();

    @GET
    @Path("/getScopes")
    List<Scope> getScopes();

    @GET
    @Path("/getManaged")
    List<Managed> getManaged();

    @GET
    @Path("/getCustomers")
    List<Customer> getCustomers();

    @GET
    @Path("/getExpenseCenters")
    List<ExpenseCenter> getExpenseCenters();

    @POST
    @Path("/getEquipmentReportingCodesAll")
    List<EquipmentReportingCode> getEquipmentReportingCodesAll(OrganizationRef currentNodRef);

    @GET
    @Path("/getEquipmentReportingCodeByCode")
    EquipmentReportingCode getEquipmentReportingCodeByCode(@QueryParam("equipmentReportingCode") String equipmentReportingCode);

    @POST
    @Path("/createEquipmentReportingCode")
    List<EquipmentReportingCode> createEquipmentReportingCode(EquipmentReportingCode equipmentReportingCode);

    @POST
    @Path("/updateEquipmentReportingCode")
    List<EquipmentReportingCode> updateEquipmentReportingCode(EquipmentReportingCode equipmentReportingCode);

    @POST
    @Path("/deleteEquipmentReportingCode")
    List<EquipmentReportingCode> deleteEquipmentReportingCode(EquipmentReportingCode equipmentReportingCode);

    @GET
    @Path("/getAssociatedOrganizationTextByCode")
    AssociatedOrganization getAssociatedOrganizationByCode(@QueryParam("associatedOrganizationCode") String associatedOrganizationCode);

    @GET
    @Path("/getAssociatedOrganizationRefs")
    List<AssociatedOrganizationRef> getAssociatedOrganizationRefs();

    @GET
    @Path("/getPriorityOptions")
    List<Priority> getPriorityOptions();

    @GET
    @Path("/getShipperOptions")
    List<Shipper> getShipperOptions();

    @GET
    @Path("/getStatusOptions")
    List<Status> getStatusOptions();

    @GET
    @Path("/getCapabilityOptions")
    List<Capability> getCapabilityOptions();

    @GET
    @Path("/getRoleOfCareOptions")
    List<RoleOfCare> getRoleOfCareOptions();

    @GET
    @Path("/getAssemblageTypeOptions")
    List<AssemblageType> getAssemblageTypeOptions();

    @GET
    @Path("/getPackTypeOptions")
    List<PackType> getPackTypeOptions();
}
