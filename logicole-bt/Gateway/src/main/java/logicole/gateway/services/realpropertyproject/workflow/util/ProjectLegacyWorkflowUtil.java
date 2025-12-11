package logicole.gateway.services.realpropertyproject.workflow.util;

import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectContractType;
import logicole.common.datamodels.realpropertyproject.project.ProjectComment;
import logicole.common.datamodels.realpropertyproject.project.ProjectContract;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class ProjectLegacyWorkflowUtil {

    private static final String LEGACY_CANCELLED_COMMENT = RealPropertyProject.LEGACY_CANCELLED_COMMENT;
    private static final String LEGACY_COMPLETED_COMMENT = RealPropertyProject.LEGACY_COMPLETED_COMMENT;

    public ELegacyStatus getProjectStatus(RealPropertyProject project) {
        ELegacyStatus status;
        boolean projectActive = isProjectActive(project);
        ECancelledOrCompleted cancelledOrCompleted = getCancelledOrCompletedStatus(project);

        if (ECancelledOrCompleted.CANCELLED.equals(cancelledOrCompleted)) {
            status = (projectActive ? ELegacyStatus.CANCELLED : ELegacyStatus.CANCELLED_INACTIVE);
        } else if (ECancelledOrCompleted.COMPLETED.equals(cancelledOrCompleted)) {
            status = (projectActive ? ELegacyStatus.COMPLETED : ELegacyStatus.COMPLETED_INACTIVE);
        } else {
            status = (projectActive ? getInProgressStatus(project) : ELegacyStatus.COMPLETED_INACTIVE);
        }
        return status;
    }

    private boolean isProjectActive(RealPropertyProject project) {
        return (project.isRecordActive == null || Boolean.TRUE.equals(project.isRecordActive));
    }

    private ECancelledOrCompleted getCancelledOrCompletedStatus(RealPropertyProject project) {
        Date latestCancelledDate = getLatestMilestoneCommentDate(project, LEGACY_CANCELLED_COMMENT);
        Date latestCompletedDate = getLatestMilestoneCommentDate(project, LEGACY_COMPLETED_COMMENT);

        if (latestCancelledDate != null &&
                (latestCompletedDate == null || latestCompletedDate.compareTo(latestCancelledDate) <= 0)) {
            return ECancelledOrCompleted.CANCELLED;
        } else if (latestCompletedDate != null &&
                (latestCancelledDate == null || latestCancelledDate.compareTo(latestCompletedDate) < 0)) {
            return ECancelledOrCompleted.COMPLETED;
        }
        return ECancelledOrCompleted.NEITHER_CANCELLED_NOR_COMPLETED;
    }

    private ELegacyStatus getInProgressStatus(RealPropertyProject project) {
        ELegacyStatus status = ELegacyStatus.CREATED;
        List<ProjectContract> contracts = project.projectContractList;
        if (!ListUtil.isEmpty(contracts)) {
            for (ProjectContract contract : contracts) {
                if (EProjectContractType.CONSTRUCTION.equals(contract.contractType)) {
                    status = ELegacyStatus.IN_PROGRESS;
                    break;
                }
            }
        }
        return status;
    }

    private Date getLatestMilestoneCommentDate(RealPropertyProject project, String milestone) {
        Date latestDate = null;
        if ( !ListUtil.isEmpty(project.comments)) {
	        for (ProjectComment comment : project.comments) {
	            if (StringUtil.safeEqualsIgnoreCase(comment.text, milestone) &&
	                    DateUtil.safeDateCompare(comment.created, latestDate) > 0) {
	                latestDate = comment.created;
	            }
	        }
        }
        return latestDate;
    }

    private enum ECancelledOrCompleted {
        CANCELLED,
        COMPLETED,
        NEITHER_CANCELLED_NOR_COMPLETED
    }

    public enum ELegacyStatus {
        CREATED("Created"),
        IN_PROGRESS("In Progress"),
        COMPLETED("Completed"),
        COMPLETED_INACTIVE("Completed (Inactive)"),
        CANCELLED("Cancelled"),
        CANCELLED_INACTIVE("Cancelled (Inactive)");

        private final String displayText;

        ELegacyStatus(String displayText) {
            this.displayText = displayText;
        }

        public String getDisplayText() {
            return displayText;
        }
    }

}
