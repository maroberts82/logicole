package logicole.servers.equipment.business;

import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.workflow.process.WorkflowHistory;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;

@ApplicationScoped
public class WorkflowHistoryManager extends BaseManager {

    @Inject
    private WorkflowProcessingManager workflowProcessingManager;


    public void addHistory(EquipmentRequest request, String levelName, String appSection, String action) {
        WorkflowHistory historyItem = createHistory(appSection, action, levelName);
        if (null != request.workflowProcessingRef.id) {
            WorkflowProcessing workflowProcessing = workflowProcessingManager.getWorkflowProcessById(request.workflowProcessingRef.id);
            workflowProcessing.history.add(historyItem);
        }
    }

    WorkflowHistory createHistory(String appSection, String action, String levelName) {
        WorkflowHistory historyItem = new WorkflowHistory();
        historyItem.id = Long.toString(new Date().getTime());
        historyItem.action = action;
        historyItem.section = appSection;
        historyItem.level = levelName;
        historyItem.user = getCurrentUser().fullName;
        historyItem.when = new Date();
        return historyItem;
    }


}
