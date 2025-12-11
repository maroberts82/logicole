package logicole.gateway.services.communications;

import logicole.apis.communications.IResponseAuditMicroserviceApi;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class ResponseAuditService extends BaseGatewayService<IResponseAuditMicroserviceApi> {

    public ResponseAuditService() {
        super("ResponseAudit");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public ResponseAudit auditMaximo(CommunicationsMaximoResponse response) {
        return microservice.auditMaximo(response);
    }

    public ResponseAudit getResponseAuditById(String id) {
        return microservice.getResponseAuditById(id);
    }

    public List<ResponseAudit> getResponseAuditListByNodeId(String nodeId) {
        return microservice.getResponseAuditListByNodeId(nodeId);
    }

    public ResponseAudit getResponseAuditByRequestUuid(String requestUuid) {
        return microservice.getResponseAuditByRequestUuid(requestUuid);
    }

    public ResponseAudit saveResponseAudit(ResponseAudit responseAudit) {
        return microservice.saveResponseAudit(responseAudit);
    }

    public ResponseAudit auditOrder(PurchaseOrderSubmitRequest request) {
        return microservice.auditOrder(request);
    }

    public List<ResponseAudit> getResponseListForDisplay(Date starDate,
                                                         Date endDate,
                                                         String type,
                                                         String subtype,
                                                         String orgId) {
        return microservice.getResponseListForDisplay(starDate, endDate, type, subtype, orgId);
    }

    public void updateResponseAuditNodeRef(OrganizationRef organizationRef) {
        microservice.updateResponseAuditNodeRef(organizationRef);
    }
}
