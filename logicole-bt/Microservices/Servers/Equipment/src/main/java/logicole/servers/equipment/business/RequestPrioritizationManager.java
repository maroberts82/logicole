package logicole.servers.equipment.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.equipment.request.EEquipmentForwardType;
import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.request.RequestPrioritization;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowLevelDefinition;
import logicole.common.datamodels.equipment.workflow.process.WorkflowLevelProcessing;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.equipment.dao.RequestPrioritizationDao;
import logicole.servers.equipment.datamodel.ERequestApprovalAction;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class RequestPrioritizationManager extends BaseManager {

    @Inject
    private RequestPrioritizationDao requestPrioritizationDao;

    public RequestPrioritization getRequestPrioritizationById(String id) {
        return requestPrioritizationDao.findById(id);
    }

    public List<RequestPrioritization> getRequestPrioritizationsByIds(List<String> ids) {
        return requestPrioritizationDao.findByIds(ids);
    }

    public boolean isMarkedForPrioritization(WorkflowProcessing workflowProcessing, WorkflowDefinition workflowDefinition) {
        WorkflowLevelProcessing levelProcessing = workflowProcessing.getCurrentLevel();
        int levelId = levelProcessing.levelId;
        WorkflowLevelDefinition definition = workflowDefinition.getLevel(levelId);
        return ERequestApprovalAction.SEND_TO_PRIORITIZATION.toString().equals(definition.postApprovalAction);
    }

    public void createRequestPrioritization(EquipmentRequest request, OrganizationRef orgRef) {
        RequestPrioritization rp = new RequestPrioritization();
        rp.equipmentRequestId = request.getId();
        rp.equipmentRequestTitle = request.requestInformation.requestTitle;
        rp.equipmentRequestNumber = request.requestInformation.requestNumber;
        rp.nomenclature = request.requestInformation.equipment.nomenclature;
        rp.customer = request.requestInformation.customer.customerId + " - " + request.requestInformation.customer.customerName;
        rp.criticalCode = request.requestInformation.criticalCode;
        rp.requestTotal = new MonetaryValue(request.totalRequisitionCost);
        rp.submittedByOrgId = orgRef.id;
        requestPrioritizationDao.insert(rp);
    }

    public void setSiteApprovedEquipmentRequestPrioritizationFields(EquipmentRequest request, OrganizationRef orgRef) {
        RequestPrioritization persistedRequestPrioritization = requestPrioritizationDao.getRequestPrioritizationByRequestId(request.getId());

        if (persistedRequestPrioritization == null) {
            RequestPrioritization rp = new RequestPrioritization();
            rp.equipmentRequestId = request.getId();
            rp.equipmentRequestTitle = request.requestInformation.requestTitle;
            rp.equipmentRequestNumber = request.requestInformation.requestNumber;
            rp.nomenclature = request.requestInformation.equipment.nomenclature;
            rp.customer = request.requestInformation.customer.customerId + " - " + request.requestInformation.customer.customerName;
            rp.criticalCode = request.requestInformation.criticalCode;
            rp.requestTotal = new MonetaryValue(request.totalRequisitionCost);
            rp.sentForProcurementDate = new Date();
            rp.equipmentForwardType = EEquipmentForwardType.PRIORITIZATION.toString();
            rp.submittedByOrgId = orgRef.id;
            rp.approvedOrgId = orgRef.id;
            requestPrioritizationDao.insert(rp);
        } else {
            persistedRequestPrioritization.sentForProcurementDate = new Date();
            persistedRequestPrioritization.equipmentForwardType = EEquipmentForwardType.PRIORITIZATION.toString();
            persistedRequestPrioritization.approvedOrgId = orgRef.id;
            requestPrioritizationDao.update(persistedRequestPrioritization);
        }
    }
}
