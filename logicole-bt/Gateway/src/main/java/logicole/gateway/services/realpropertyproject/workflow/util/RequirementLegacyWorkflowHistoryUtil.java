package logicole.gateway.services.realpropertyproject.workflow.util;

import logicole.common.datamodels.realpropertyproject.RequirementLegacyWorkflowHistory;
import logicole.common.datamodels.realpropertyproject.workflow.ERequirementWorkflowStepName;
import logicole.common.general.util.string.StringUtil;
import org.apache.commons.lang3.builder.CompareToBuilder;

import javax.enterprise.context.ApplicationScoped;
import java.util.*;

@ApplicationScoped
public class RequirementLegacyWorkflowHistoryUtil {

    public static final String LEGACY_STATUS_OPEN = "OPEN";

    public static final String LEGACY_STATUS_ASSIGNED_TO_PACKAGE = "ASSIGNED TO PACKAGE";
    public static final String LEGACY_STATUS_UNASSOCIATED_FROM_PACKAGE = "UNASSOCIATED FROM PACKAGE";

    public static final String LEGACY_STATUS_UNASSOCIATED_FROM_PROJECT = "UNASSOCIATED FROM PROJECT";
    public static final String LEGACY_STATUS_UNASSOCIATED_FROM_WORK_REQUEST = "UNASSOCIATED FROM WORK REQUEST";
    public static final String LEGACY_STATUS_UNASSOCIATED_FROM_WR = "UNASSOCIATED FROM WR";

    public static final String LEGACY_STATUS_ASSIGNED_TO_PROJECT = "ASSIGNED TO PROJECT";
    public static final String LEGACY_STATUS_ASSIGNED_TO_WORK_REQUEST = "ASSIGNED TO WORK REQUEST";
    public static final String LEGACY_STATUS_ASSIGNED_TO_WR = "ASSIGNED TO WR";

    public static final String LEGACY_STATUS_CLOSED = "CLOSED";
    public static final String LEGACY_STATUS_CANCELLED = "CANCELLED";

    private static final Map<String, ERequirementWorkflowStepName> statusToCurrentWorkflowStepMap = new HashMap<>();

    static {
        statusToCurrentWorkflowStepMap.put("", ERequirementWorkflowStepName.CREATION);
        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_OPEN, ERequirementWorkflowStepName.CREATION);

        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_ASSIGNED_TO_PACKAGE, ERequirementWorkflowStepName.SITE);
        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_UNASSOCIATED_FROM_PACKAGE, ERequirementWorkflowStepName.SITE);

        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_UNASSOCIATED_FROM_PROJECT, ERequirementWorkflowStepName.APPROVED);
        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_UNASSOCIATED_FROM_WORK_REQUEST, ERequirementWorkflowStepName.APPROVED);
        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_UNASSOCIATED_FROM_WR, ERequirementWorkflowStepName.APPROVED);

        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_ASSIGNED_TO_PROJECT, ERequirementWorkflowStepName.ASSIGNED);
        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_ASSIGNED_TO_WORK_REQUEST, ERequirementWorkflowStepName.ASSIGNED);
        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_ASSIGNED_TO_WR, ERequirementWorkflowStepName.ASSIGNED);

        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_CLOSED, ERequirementWorkflowStepName.CLOSED);
        statusToCurrentWorkflowStepMap.put(LEGACY_STATUS_CANCELLED, ERequirementWorkflowStepName.CLOSED);
    }

    public String getHistoryStatus(RequirementLegacyWorkflowHistory history) {
        if (!StringUtil.isBlankOrNull(history.status)) {
            return history.status.trim().toUpperCase();
        } else {
            return "";
        }
    }

    public ERequirementWorkflowStepName getCurrentWorkflowStateFromHistory(RequirementLegacyWorkflowHistory history) {
        ERequirementWorkflowStepName retVal = ERequirementWorkflowStepName.CREATION;
        String status = getHistoryStatus(history);
        if (statusToCurrentWorkflowStepMap.containsKey(status)) {
            retVal = statusToCurrentWorkflowStepMap.get(status);
        }
        return retVal;
    }

    public boolean legacyRequirementAssociatedWithWorkRequest(List<RequirementLegacyWorkflowHistory> histories) {
        for (RequirementLegacyWorkflowHistory history : histories) {
            String status = getHistoryStatus(history);
            if (status.equals(LEGACY_STATUS_ASSIGNED_TO_WORK_REQUEST) ||
                    status.equals(LEGACY_STATUS_ASSIGNED_TO_WR) ||
                    status.equals(LEGACY_STATUS_UNASSOCIATED_FROM_WORK_REQUEST) ||
                    status.equals(LEGACY_STATUS_UNASSOCIATED_FROM_WR)) {
                return true;
            }
        }
        return false;
    }

    public boolean legacyRequirementAssociatedWithProject(List<RequirementLegacyWorkflowHistory> histories) {
        for (RequirementLegacyWorkflowHistory history : histories) {
            String status = getHistoryStatus(history);
            if (status.equals(LEGACY_STATUS_ASSIGNED_TO_PROJECT) ||
                    status.equals(LEGACY_STATUS_UNASSOCIATED_FROM_PROJECT)) {
                return true;
            }
        }
        return false;
    }

    public boolean legacyRequirementAssociatedWithPackage(List<RequirementLegacyWorkflowHistory> histories) {
        for (RequirementLegacyWorkflowHistory history : histories) {
            String status = getHistoryStatus(history);
            if (status.equals(LEGACY_STATUS_ASSIGNED_TO_PACKAGE) ||
                    status.equals(LEGACY_STATUS_UNASSOCIATED_FROM_PACKAGE)) {
                return true;
            }
        }
        return false;
    }

    public boolean legacyRequirementAssocWithWorkRequestOrProjectOrPackage(List<RequirementLegacyWorkflowHistory> histories) {
        return (legacyRequirementAssociatedWithWorkRequest(histories)
                || legacyRequirementAssociatedWithProject(histories)
                || legacyRequirementAssociatedWithPackage(histories));
    }

    public boolean legacyRequirementWasCancelled(List<RequirementLegacyWorkflowHistory> histories, String latestStatus) {
        boolean retVal = false;
        if (latestStatus.equals(LEGACY_STATUS_CANCELLED)) {
            retVal = true;
        } else {
            for (RequirementLegacyWorkflowHistory history : histories) {
                String status = getHistoryStatus(history);
                if (status.equals(LEGACY_STATUS_CANCELLED)) {
                    retVal = true;
                    break;
                }
            }
        }
        return retVal;
    }

}
