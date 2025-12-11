package logicole.apis.inventory;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.inventory.Excess;
import logicole.common.datamodels.inventory.PotentialExcess;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/excess")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IExcessMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getExcessDetailById")
    Excess getExcessDetailById(@QueryParam("excessId") String excessId);

    @GET
    @Path("/getExcessReportsByOrgId")
    List<Excess> getExcessReportsByOrgId(@QueryParam("reportingOrganizationId") String reportingOrganizationId);

    @GET
    @Path("/getExcessRequestsByOrgId")
    List<Excess> getExcessRequestsByOrgId(@QueryParam("requestingOrganizationId") String requestingOrganizationId);

    @GET
    @Path("/getAllActiveExcessReports")
    List<Excess> getAllActiveExcessReports();

    @GET
    @Path("/getAllExcessRequests")
    List<Excess> getAllExcessRequests();

    @POST
    @Path("/cancelExcessRequest")
    Excess cancelExcessRequest(@QueryParam("excessId") String excessId);

    @GET
    @Path("/getExcessDelinquentLogBayRequests")
    List<Excess> getExcessDelinquentLogBayRequests();

    @GET
    @Path("/getExcessLogBayHistory")
    List<Excess> getExcessLogBayHistory();

    @GET
    @Path("/getExcessLogBayShippingStatus")
    List<Excess> getExcessLogBayShippingStatus();

    @GET
    @Path("/getPotentialExcessByOrgId")
    List<PotentialExcess> getPotentialExcessByOrgId(@QueryParam("orgId") String orgId);

    @GET
    @Path("/getMyExcessReportsWithActiveRequests")
    List<Excess> getMyExcessReportsWithActiveRequests(@QueryParam("myOrganizationId") String myOrganizationId);

    @GET
    @Path("/getActiveExcessRequestsFromCustomers")
    List<Excess> getActiveExcessRequestsFromCustomers(@QueryParam("orgId") String orgId);

    @POST
    @Path("/acceptExcessRequestFromCustomer")
    Excess acceptExcessRequestFromCustomer(Excess excess,
                                           @QueryParam("reportIndex") Integer reportIndex,
                                           @QueryParam("requestIndex") Integer requestIndex);

    @POST
    @Path("/rejectExcessRequestFromCustomer")
    Excess rejectExcessRequestFromCustomer(Excess excess,
                                           @QueryParam("reportIndex") Integer reportIndex,
                                           @QueryParam("requestIndex") Integer requestIndex);

    @GET
    @Path("/searchExcessItems")
    List<Excess> searchExcessItems(@QueryParam("searchString") String searchString,
                                   @QueryParam("hasQuantityAvailable") Boolean hasQuantityAvailable,
                                   @QueryParam("isActive") Boolean isActive,
                                   @QueryParam("requestorsOrganizationId") String requestorsOrganizationId,
                                   @QueryParam("requestorsMilSvcId") String requestorsMilSvcId);

    @POST
    @Path("/reportExcess")
    Excess reportExcess(PotentialExcess potentialExcess,
                        @QueryParam("serviceId") String serviceId);

    @POST
    @Path("/returnToDRMO")
    Excess returnToDRMO(Excess excess);

    @POST
    @Path("/requestExcess")
    Excess requestExcess(Excess excess);

    @POST
    @Path("/adjustExcessQty")
    Excess adjustExcessQty(Excess excess);

}
