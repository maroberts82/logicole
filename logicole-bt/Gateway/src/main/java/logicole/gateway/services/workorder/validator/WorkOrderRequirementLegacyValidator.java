package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderRequirementMigrationResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class WorkOrderRequirementLegacyValidator {

    public static final String STATUS_SUCCESS = "Success";
    public static final String STATUS_WARNING = "Warning";

    public WorkOrderRequirementMigrationResult initializeMigrationResult(String siteDodaac, WorkOrder workOrder, Requirement requirement) {
        WorkOrderRequirementMigrationResult result = new WorkOrderRequirementMigrationResult();
        result.siteDodaac = siteDodaac;
        result.id = workOrder.getId();
        result.dmlssWorkRequestSerial = workOrder.dmlssWorkRequestSerial;
        result.dmlssWorkRequestNumber = workOrder.dmlssWorkRequestNumber;
        result.requirementId = requirement.getId();
        result.dmlssRequirementSerial = requirement.dmlssRequirementSerial;
        result.dmlssRequirementNumber = requirement.dmlssRequirementNumber;
        return result;
    }

    public void validateRequiredFields(String siteDodaac,
                                       Integer dmlssWorkRequestSerial,
                                       String dmlssRequirementNumber,
                                       Integer dmlssRequirementSerial) {
        if (StringUtil.isBlankOrNull(siteDodaac) ||
                dmlssWorkRequestSerial == null ||
                (StringUtil.isBlankOrNull(dmlssRequirementNumber) && dmlssRequirementSerial == null)) {
            throw new ApplicationException(
                    "Must provide siteDoddac, dmlssWorkRequestSerial and (dmlssRequirementSerial OR dmlssRequirementNumber)");
        }
    }

    public EScenario determineScenario(String dmlssRequirementNumber, Integer dmlssRequirementSerial) {
        if (dmlssRequirementSerial != null) {
            return EScenario.REQUIREMENT_CONVERTED_TO_WORK_REQUEST;
        } else if (!StringUtil.isBlankOrNull(dmlssRequirementNumber)) {
            return EScenario.WORK_REQUEST_CONVERTED_TO_REQUIREMENT;
        } else {
            throw new ApplicationException("Unable to determine Scenario");
        }
    }

    public void validateFacilityAgreement(WorkOrder workOrder, Requirement requirement) {
        List<String> errors = new ArrayList<>();

        if (workOrder.facilityRef == null || workOrder.facilityRef.getId() == null) {
            errors.add("Unable to determine WorkOrder Facility");
        }

        if (requirement.facilityRef == null || requirement.facilityRef.getId() == null) {
            errors.add("Unable to determine Requirement Facility");
        }

        if (ListUtil.isEmpty(errors) &&
                !StringUtil.safeEquals(workOrder.facilityRef.getId(), requirement.facilityRef.getId())) {
            errors.add(
                    String.format("WorkOrder and Requirement must be associated with the same Facility " +
                                    "(WorkOrder %s assoc. with facility %s, Requirement %s assoc. with facility %s)",
                            workOrder.getId(), workOrder.facilityRef.getId(), requirement.getId(), requirement.facilityRef.getId()));
        }

        if (!ListUtil.isEmpty(errors)) {
            throw new ApplicationException(errors.stream()
                    .collect(Collectors.joining(" ... ", "[", "]")));
        }
    }

    public EExistingAssociation determinePreExistingAssociation(WorkOrder workOrder,
                                                                Requirement requirement,
                                                                List<WorkOrder> otherWorkOrdersAssocToThisRequirement,
                                                                List<Requirement> otherRequirementsAssocToThisWO) {
        EExistingAssociation eExistingAssociation;

        List<String> otherWorkOrderIdsAssocToThisRequirement =
                otherWorkOrdersAssocToThisRequirement.stream().map(WorkOrder::getId).collect(Collectors.toList());

        List<String> otherRequirementIdsAssocToThisWO =
                otherRequirementsAssocToThisWO.stream().map(Requirement::getId).collect(Collectors.toList());

        if (noAssociationFound(workOrder, requirement, otherWorkOrderIdsAssocToThisRequirement, otherRequirementIdsAssocToThisWO)) {
            eExistingAssociation = EExistingAssociation.ASSOCIATION_NONE_FOUND;
        } else if (associationFoundButIsTheSame(workOrder, requirement, otherWorkOrderIdsAssocToThisRequirement, otherRequirementIdsAssocToThisWO)) {
            eExistingAssociation = EExistingAssociation.ASSOCIATION_FOUND_BUT_IS_THE_SAME;
        } else {
            eExistingAssociation = EExistingAssociation.ASSOCATION_FOUND_AND_IS_DIFFERENT;
        }

        return eExistingAssociation;
    }

    private boolean noAssociationFound(WorkOrder workOrder,
                                       Requirement requirement,
                                       List<String> otherWorkOrderIdsAssocWithThisRqmt,
                                       List<String> otherRqmtIdsAssocWithThisWO) {
        return ((workOrder.requirementRef == null || StringUtil.isBlankOrNull(workOrder.requirementRef.getId())) &&
                (requirement.workOrderRef == null || StringUtil.isBlankOrNull(requirement.workOrderRef.getId())) &&
                ListUtil.isEmpty(otherWorkOrderIdsAssocWithThisRqmt) &&
                ListUtil.isEmpty(otherRqmtIdsAssocWithThisWO));
    }

    private boolean associationFoundButIsTheSame(WorkOrder workOrder,
                                                 Requirement requirement,
                                                 List<String> otherWorkOrderIdsAssocWithThisRqmt,
                                                 List<String> otherRqmtIdsAssocWithThisWO) {

        if (!ListUtil.isEmpty(otherWorkOrderIdsAssocWithThisRqmt) ||
                !ListUtil.isEmpty(otherRqmtIdsAssocWithThisWO)) {
            return false;
        }

        if (workOrder.requirementRef != null &&
                !StringUtil.isBlankOrNull(workOrder.requirementRef.getId()) &&
                !workOrder.requirementRef.getId().equals(requirement.getId())) {
            return false;
        }

        if (requirement.workOrderRef != null &&
                !StringUtil.isBlankOrNull(requirement.workOrderRef.getId()) &&
                !requirement.workOrderRef.getId().equals(workOrder.getId())) {
            return false;
        }

        return true;
    }


    public enum EScenario {
        REQUIREMENT_CONVERTED_TO_WORK_REQUEST("Requirement converted to Work Request (Populate Requirement.workOrderRef)."),
        WORK_REQUEST_CONVERTED_TO_REQUIREMENT("Work Request converted to Requirement (Populate WorkOrder.requirementRef).");

        private final String displayText;

        EScenario(String displayText) {
            this.displayText = displayText;
        }

        public String getDisplayText() {
            return displayText;
        }
    }

    public enum EExistingAssociation {
        ASSOCIATION_NONE_FOUND("This Work Order and Requirement are not previously associated."),
        ASSOCIATION_FOUND_BUT_IS_THE_SAME("This Work Order and Requirement are already associated with each other (no action needed)."),
        ASSOCATION_FOUND_AND_IS_DIFFERENT("This Work Order is already associated with a different Requirement, or vice versa. " +
                "All relevant associations are being removed.");

        private final String displayText;

        EExistingAssociation(String displayText) {
            this.displayText = displayText;
        }

        public String getDisplayText() {
            return displayText;
        }
    }

}
