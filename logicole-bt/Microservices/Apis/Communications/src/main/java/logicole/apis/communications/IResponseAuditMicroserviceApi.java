package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;

@Path("/responseAudit")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IResponseAuditMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/auditMaximo")
    ResponseAudit auditMaximo(CommunicationsMaximoResponse response);

    @GET
    @Path("/getResponseAuditById")
    ResponseAudit getResponseAuditById(@QueryParam("id") String id);

    @GET
    @Path("/getResponseAuditListByNodeId")
    List<ResponseAudit> getResponseAuditListByNodeId(@QueryParam("nodeId") String nodeId);

    @GET
    @Path("/getResponseAuditByRequestUuid")
    ResponseAudit getResponseAuditByRequestUuid(@QueryParam("requestUuid") String requestUuid);

    @POST
    @Path("/saveResponseAudit")
    ResponseAudit saveResponseAudit(ResponseAudit responseAudit);

    @POST
    @Path("/auditOrder")
    ResponseAudit auditOrder(PurchaseOrderSubmitRequest request);

    @POST
    @Path("/auditObligation")
    ResponseAudit auditObligation(ObligationSubmitRequest request);

    @POST
    @Path("/getResponseListForDisplay")
    List<ResponseAudit> getResponseListForDisplay(@QueryParam("startDate") Date startDate,
                                                  @QueryParam("endDate") Date endDate,
                                                  @QueryParam("type") String type,
                                                  @QueryParam("subtype") String subtype,
                                                  @QueryParam("orgId") String orgId);

    @POST
    @Path("/updateResponseAuditNodeRef")
    void updateResponseAuditNodeRef(OrganizationRef organizationRef);
}
