package logicole.servers.realpropertyproject.mapper;

import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.lookupdata.*;
import logicole.common.datamodels.workorder.Assignment;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.enterprise.context.ApplicationScoped;
import java.util.Date;

@ApplicationScoped
public class WorkOrderToRequirementMapper {

    public Requirement map(WorkOrder workOrder) {
        Requirement requirement = new Requirement();
        requirement.title = workOrder.subject;
        requirement.siteRef = workOrder.siteRef;
        requirement.facilityRef = workOrder.facilityRef;
        requirement.facilityTypeRef = workOrder.facilityTypeRef;
        requirement.spaceRefList = workOrder.spaceRefs;
        requirement.otherLocation = workOrder.otherLocation;
        requirement.zoneRefList = workOrder.zoneRefs;
        requirement.requesterPhoneNumber = workOrder.requesterContactNumber;
        requirement.requestDate = workOrder.requestDate;
        requirement.requesterName = workOrder.requesterName;
        requirement.justification = workOrder.justification;
        requirement.requirementClass = ERequirementClass.CONDITION;
        requirement.priority = ERequirementPriority.PRIORITY_3;
        requirement.criticality = ERequirementCriticality.MODERATE;
        requirement.estimateSourceType = ERequirementEstimateSourceType.LOCAL;
        requirement.estimateDate = getLatestAssignmentEstimatedDate(workOrder);
        requirement.estimateWorkAmt = workOrder.estimatedCostSummary.total;
        requirement.assetRefList = workOrder.assetRefs;
        requirement.sectionRefList = workOrder.sectionRefs;
        requirement.isRecordActive = true;
        requirement.programFiscalYear = workOrder.fundingFiscalYear;
        requirement.tagRefList = null; // TODO - needs to be added once DSE-8421 is completed
        requirement.customFieldValues = workOrder.customFieldValues;
        requirement.managedByNodeRef = workOrder.managedByOrganizationRef;
        requirement.designStatus = ERequirementProgramDesignStatus.NONE;
        
        return requirement;
    }

    private Date getLatestAssignmentEstimatedDate(WorkOrder workOrder) {
        Date latestDate = null;

        if (workOrder.assignments != null && !workOrder.assignments.isEmpty()) {
            for (Assignment assignment : workOrder.assignments) {
                if (assignment.assignedDate != null
                        && (latestDate == null || assignment.assignedDate.compareTo(latestDate) > 0)) {
                    latestDate = assignment.assignedDate;
                }
            }
        }

        return latestDate;
    }

}

