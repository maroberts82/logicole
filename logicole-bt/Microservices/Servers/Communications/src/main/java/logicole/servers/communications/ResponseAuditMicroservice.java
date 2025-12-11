package logicole.servers.communications;

import logicole.apis.communications.IResponseAuditMicroserviceApi;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.ResponseAuditManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class ResponseAuditMicroservice extends Microservice implements IResponseAuditMicroserviceApi {

    @Inject
    private ResponseAuditManager responseAuditManager;

    public ResponseAuditMicroservice() {
        super("Communications Response Audit");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = responseAuditManager;
    }

    @Override
    public ResponseAudit auditMaximo(CommunicationsMaximoResponse response) {
        return responseAuditManager.auditMaximo(response);
    }

    @Override
    public ResponseAudit getResponseAuditById(String id) {
        return responseAuditManager.getResponseAuditById(id);
    }

    @Override
    public List<ResponseAudit> getResponseAuditListByNodeId(String nodeId) {
        return responseAuditManager.getResponseAuditListByNodeId(nodeId);
    }

    @Override
    public ResponseAudit getResponseAuditByRequestUuid(String requestUuid) {
        return responseAuditManager.getResponseAuditByRequestUuid(requestUuid);
    }

    @Override
    public ResponseAudit saveResponseAudit(ResponseAudit responseAudit) {
        return responseAuditManager.saveResponseAudit(responseAudit);
    }

    @Override
    public ResponseAudit auditOrder(PurchaseOrderSubmitRequest request) {
        return responseAuditManager.auditOrder(request);
    }

    @Override
    public ResponseAudit auditObligation(ObligationSubmitRequest request) {
        return responseAuditManager.auditObligation(request);
    }

    @Override
    public List<ResponseAudit> getResponseListForDisplay(Date startDate,
                                                         Date endDate,
                                                         String type,
                                                         String subtype,
                                                         String orgId) {
        return responseAuditManager.getResponseListForDisplay(startDate, endDate, type, subtype, orgId);
    }

    @Override
    public void updateResponseAuditNodeRef(OrganizationRef organizationRef) {
        responseAuditManager.updateResponseAuditNodeRef(organizationRef);
    }
}
