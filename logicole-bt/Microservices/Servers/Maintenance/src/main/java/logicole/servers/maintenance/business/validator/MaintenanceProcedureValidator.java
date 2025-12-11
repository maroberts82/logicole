package logicole.servers.maintenance.business.validator;


import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanRef;
import logicole.common.datamodels.maintenance.procedure.CalibrationTask;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureCatalogedPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureGenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureMiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureTestEquipmentSpecialTool;
import logicole.common.datamodels.maintenance.procedure.Task;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.maintenance.dao.MaintenanceProcedureDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class MaintenanceProcedureValidator extends BaseMaintenanceValidator {

    @Inject
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Inject
    private TaskValidator taskValidator;

    private static final String MAINTENANCE_PROCEDURE_ID_NULL = "Maintenance Procedure ID cannot be null";
    private static final String MAINTENANCE_PROCEDURE_CANNOT_BE_NULL = "Maintenance Procedure cannot be null";
    private static final String MAINTENANCE_PROCEDURE_TITLE_CANT_BE_NULL = "Maintenance Procedure Title cannot be null";
    private static final String MAINTENANCE_PROCEDURE_CANT_UPDATE_FINALIZED = "Cannot update a finalized Maintenance Procedure";
    private static final String GENERIC_PART_CANNOT_BE_NULL = "Generic Part cannot be null";
    private static final String GENERIC_PART_REF_CANNOT_BE_NULL = "Generic Part Ref cannot be null";
    private static final String MP_CATALOG_PART_CANNOT_BE_NULL = "Maintenance Procedure Cataloged Part cannot be null";
    private static final String CATALOG_PART_CANNOT_BE_NULL = "Catalog Part cannot be null";
    private static final String MAINTENANCE_INTERVAL_TYPE_CANNOT_BE_NULL = "Maintenance Interval Type cannot be null";
    private static final String DUPLICATE_GENERIC_PART = "There cannot be more than one generic part for a maintenance interval type.";
    private static final String DUPLICATE_CATALOG_PART = "There cannot be more than one catalog part for a maintenance interval type.";
    private static final String QUANTITY_VALUE_INVALID = "The quantity must be between 1 and 9999.";
    private static final String TEST_EQUIPMENT_SPECIAL_TOOL_ID_NULL = "Test Equipment Special Tool cannot be null";
    private static final String MANAGED_BY_REQUIRED = "Managed By is required";
    private static final String DESCRIPTION_REQUIRED = "Description is required";
    private static final String TEST_EQUIPMENT_SPECIAL_TOOL_REQUIRED = "Test Equipment/Special Tool is required";
    private static final String AT_LEAST_ONE_TASK_IS_REQUIRED = "At least one task is required.";
    private static final String CANNOT_INSERT_DUPLICATE_VALUES = "Cannot insert duplicate values.";
    private static final String MISCELLANEOUS_SUPPLY_ID_CANNOT_BE_NULL = "Miscellaneous Supply cannot be null";
    private static final String MISCELLANEOUS_SUPPLY_REQUIRED = "Miscellaneous Supply is required";
    private static final String CALIBRATION_TASK_REQUIRED = "Calibration task is required";
    private static final String CALIBRATION_STATEMENT_REQUIRED = "Calibration task statement is required";
    private static final String CALIBRATION_ACCEPTABLE_VALUE_REQUIRED = "Calibration acceptable value is required";
    private static final String CALIBRATION_TEST_POINT_VALUE_REQUIRED = "Calibration test point value is required";
    private static final String CALIBRATION_TEST_POINT_VALUE_OUT_OF_RANGE = "Calibration test point value can only be 1 - 100";
    private static final String MAINTENANCE_PROCEDURE_MUST_BE_DRAFT = "The maintenance procedure must be a draft.";
    private static final String MAINTENANCE_PROCEDURE_MUST_BE_FINAL = "The maintenance procedure must be in a final status";
    private static final String MAINTENANCE_PROCEDURE_MUST_BE_ACTIVE = "The maintenance procedure must be active";
    private static final String ONE_TASK_STATEMENT_IS_REQUIRED = "At least one task statement is required to finalize a maintenance procedure.";
    private static final String MAINTENANCE_PROCEDURE_ALREADY_INACTIVE = "Maintenance Procedure is already inactive";
    private static final String MAINTENANCE_PLAN_REF_CANNOT_BE_NULL = "MaintenancePlanRef cannot be null";
    private static final String UNABLE_TO_PROMOTE_IF_AT_SAME_SITE = "Maintenance Procedure cannot be promoted from same site";
    private static final String ASSOCIATED_MAINTENANCE_PLANS_FOUND = "One or more Maintenance Plans are associated with this Maintenance Procedure. Action not allowed.";
    private static final String AGENCY_CLONED_PROCEDURE_EXIST = "Agency cloned procedure already exist for your site";
    private static final String SITE_PROMOTED_PROCEDURE_EXIST = "Site promoted procedure already exist for your agency";

    public void validateMaintenanceProcedureDraft(MaintenanceProcedure maintenanceProcedure) {
        throwExceptionIfNull(maintenanceProcedure, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfTitleBlank(maintenanceProcedure);
        this.throwExceptionIfNotDraft(maintenanceProcedure);
    }

    public void validateNewMaintenanceProcedureDraft(MaintenanceProcedure maintenanceProcedure) {
        throwExceptionIfNull(maintenanceProcedure, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfTitleBlank(maintenanceProcedure);
    }

    private void throwExceptionIfTitleBlank(MaintenanceProcedure maintenanceProcedure) {
        throwExceptionIfTrue(StringUtil.isBlankOrNull(maintenanceProcedure.procedureTitle), MAINTENANCE_PROCEDURE_TITLE_CANT_BE_NULL);
    }

    public void validateFinalizeMaintenanceProcedureDraft(MaintenanceProcedure maintenanceProcedure) {
        throwExceptionIfNull(maintenanceProcedure, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfTrue(!maintenanceProcedure.isDraft, MAINTENANCE_PROCEDURE_MUST_BE_DRAFT);
        throwExceptionIfThereIsNotAtLeastOneTaskStatement(maintenanceProcedure);
    }

    private void throwExceptionIfThereIsNotAtLeastOneTaskStatement(MaintenanceProcedure maintenanceProcedure) {
        long numberOfTasks = 0;

        numberOfTasks += getNumberOfTasksWithoutTaskStatement(maintenanceProcedure.inspectionTasks);
        numberOfTasks += getNumberOfTasksWithoutTaskStatement(maintenanceProcedure.preventiveMaintenanceTasks);
        numberOfTasks += getNumberOfTasksWithoutTaskStatement(maintenanceProcedure.calibrationTasks);
        numberOfTasks += getNumberOfTasksWithoutTaskStatement(maintenanceProcedure.scheduledPartsReplacementTasks);
        numberOfTasks += getNumberOfTasksWithoutTaskStatement(maintenanceProcedure.acceptanceCalibrationTasks);
        numberOfTasks += getNumberOfTasksWithoutTaskStatement(maintenanceProcedure.acceptanceInspectionTasks);

        throwExceptionIfTrue(numberOfTasks == 0, ONE_TASK_STATEMENT_IS_REQUIRED);
    }

    private long getNumberOfTasksWithoutTaskStatement(List<? extends Task> tasks) {
        long numberOfTasks = 0;

        if (tasks != null && !tasks.isEmpty()) {
            numberOfTasks = tasks.stream().filter(task -> !StringUtil.isBlankOrNull(task.statement)).count();
        }

        return numberOfTasks;
    }

    public void validateGeneralInformation(MaintenanceProcedure maintenanceProcedure) {
        throwExceptionIfNull(maintenanceProcedure, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfNull(maintenanceProcedure.getId(), MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfHoursAreInvalid(maintenanceProcedure.inspectionHoursRequired, "Inspection Hours must be between 0 and 999.9");
        throwExceptionIfHoursAreInvalid(maintenanceProcedure.preventativeMaintenanceHoursRequired, "Preventative Maintenance Hours must be between 0 and 999.9");
        throwExceptionIfHoursAreInvalid(maintenanceProcedure.calibrationHoursRequired, "Calibration Hours must be between 0 and 999.9");
        throwExceptionIfHoursAreInvalid(maintenanceProcedure.scheduledPartsReplacementHoursRequired, "Scheduled Parts Replacement Hours must be between 0 and 999.9");
    }

    public void validateInactivateMaintenanceProcedure(MaintenanceProcedure maintenanceProcedure, String userOrgNodeId) {
        throwExceptionIfNull(maintenanceProcedure, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfNull(maintenanceProcedure.getId(), MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfNull(maintenanceProcedure.managedByNodeRef, MANAGED_BY_REQUIRED);
        throwExceptionIfMaintenanceProcedureIsAlreadyInactive(maintenanceProcedure);
        throwExceptionIfDraft(maintenanceProcedure);
        throwExceptionIfUserOrgNodeIsNull(userOrgNodeId);
        throwExceptionIfOrgNodeIsDifferent(userOrgNodeId, maintenanceProcedure.managedByNodeRef.getId());
        throwExceptionIfMaintenancePlanRefsExist(maintenanceProcedure);
    }

    private void throwExceptionIfMaintenanceProcedureIsAlreadyInactive(MaintenanceProcedure maintenanceProcedure) {
        if (!maintenanceProcedure.isActive) {
            throw new ValidationException(MAINTENANCE_PROCEDURE_ALREADY_INACTIVE);
        }
    }

    private void throwExceptionIfMaintenancePlanRefsExist(MaintenanceProcedure maintenanceProcedure) {
        if (!ListUtil.isEmpty(maintenanceProcedure.maintenancePlanRefs)) {
            throw new ValidationException(ASSOCIATED_MAINTENANCE_PLANS_FOUND);
        }
    }

    private void throwExceptionIfDraft(MaintenanceProcedure maintenanceProcedure) {
        throwExceptionIfTrue(maintenanceProcedure.isDraft, MAINTENANCE_PROCEDURE_MUST_BE_FINAL);
    }

    public void validateProcedureIsActive(MaintenanceProcedure maintenanceProcedure) {
        throwExceptionIfNotActive(maintenanceProcedure);
    }

    public void validateExistingAgencyClonedProcedure(String procedureIdentifier) {
        throwExceptionIfTrue(maintenanceProcedureDao.isProcedureAlreadyClonedOrPromoted(procedureIdentifier), AGENCY_CLONED_PROCEDURE_EXIST);
    }

    public void validateExistingSitePromotedProcedure(String procedureIdentifier) {
        throwExceptionIfTrue(maintenanceProcedureDao.isProcedureAlreadyClonedOrPromoted(procedureIdentifier), SITE_PROMOTED_PROCEDURE_EXIST);
    }

    private void throwExceptionIfNotActive(MaintenanceProcedure maintenanceProcedure) {
        throwExceptionIfTrue(!maintenanceProcedure.isActive, MAINTENANCE_PROCEDURE_MUST_BE_ACTIVE);
    }

    private void throwExceptionIfNotDraft(MaintenanceProcedure maintenanceProcedure) {
        throwExceptionIfTrue(!maintenanceProcedure.isDraft, MAINTENANCE_PROCEDURE_CANT_UPDATE_FINALIZED);
    }

    private void throwExceptionIfNotDraft(String id) {
        MaintenanceProcedure maintenanceProcedure = maintenanceProcedureDao.findById(id);
        throwExceptionIfNotDraft(maintenanceProcedure);
    }

    public void validateCreateDraftFromProcedure(MaintenanceProcedure maintenanceProcedure, String userSiteOrgNodeId) {
        throwExceptionIfNull(maintenanceProcedure, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfNull(maintenanceProcedure.getId(), MAINTENANCE_PROCEDURE_ID_NULL);
        throwExceptionIfTrue(maintenanceProcedure.isDraft, "A draft cannot be created from a draft.");
        throwExceptionIfNull(maintenanceProcedure.managedByNodeRef, MANAGED_BY_REQUIRED);
        throwExceptionIfUserOrgNodeIsNull(userSiteOrgNodeId);
        throwExceptionIfNotAtSite(userSiteOrgNodeId, maintenanceProcedure.managedByNodeRef.id);
        throwExceptionIfTrue(!maintenanceProcedureDao.isCurrentActiveVersion(maintenanceProcedure.getId()), "A draft can only be created from the current finalized procedure version.");
        throwExceptionIfTrue(maintenanceProcedureDao.isDraftAlreadyCreated(maintenanceProcedure), "A draft already exists for the maintenance procedure.");
    }

    public void validateDelete(MaintenanceProcedure maintenanceProcedure) {
        throwExceptionIfNull(maintenanceProcedure, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfNotDraft(maintenanceProcedure);
    }

    public void validateAddGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        validateGenericPart(id, genericPart);
    }

    private void validateGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        throwExceptionIfNull(id, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfNull(genericPart, GENERIC_PART_CANNOT_BE_NULL);
        throwExceptionIfNull(genericPart.genericPartRef, GENERIC_PART_REF_CANNOT_BE_NULL);
        throwExceptionIfNull(genericPart.maintenanceIntervalType, MAINTENANCE_INTERVAL_TYPE_CANNOT_BE_NULL);
        throwExceptionIfTrue(isDuplicateGenericPart(id, genericPart), DUPLICATE_GENERIC_PART);
        throwExceptionIfTrue(genericPart.quantity > 9999 || genericPart.quantity < 1, QUANTITY_VALUE_INVALID);
    }

    public void validateUpdateGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        validateGenericPart(id, genericPart);
        throwExceptionIfNull(genericPart.genericPartId, GENERIC_PART_CANNOT_BE_NULL);
    }

    public void validateDeleteGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        throwExceptionIfNull(id, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfNull(genericPart, GENERIC_PART_CANNOT_BE_NULL);
        throwExceptionIfNull(genericPart.genericPartId, GENERIC_PART_CANNOT_BE_NULL);
    }

    public boolean isDuplicateGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        MaintenanceProcedure maintenanceProcedure = maintenanceProcedureDao.findById(id);
        return maintenanceProcedure.genericParts.stream()
                .anyMatch(part ->
                        Objects.equals(part.genericPartRef.id, genericPart.genericPartRef.id) &&
                                Objects.equals(part.maintenanceIntervalType, genericPart.maintenanceIntervalType) &&
                                !Objects.equals(part.genericPartId, genericPart.genericPartId));
    }

    public void validateAddTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        throwExceptionIfBlankOrNull(id, MAINTENANCE_PROCEDURE_ID_NULL);
        throwExceptionIfNull(testEquipmentSpecialTool.testEquipmentSpecialToolRef, TEST_EQUIPMENT_SPECIAL_TOOL_REQUIRED);
        throwExceptionIfBlankOrNull(testEquipmentSpecialTool.testEquipmentSpecialToolRef.description, DESCRIPTION_REQUIRED);
        throwExceptionIfNull(testEquipmentSpecialTool.testEquipmentSpecialToolRef.managedByNodeRef, MANAGED_BY_REQUIRED);
        throwExceptionIfMissingAtLeastOneTask(testEquipmentSpecialTool);
        throwExceptionIfDuplicateTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    private void throwExceptionIfMissingAtLeastOneTask(MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        boolean isMissingAtLeastOneTask = !testEquipmentSpecialTool.inspection
                && !testEquipmentSpecialTool.preventativeMaintenance
                && !testEquipmentSpecialTool.calibration
                && !testEquipmentSpecialTool.scheduledPartsReplacement
                && !testEquipmentSpecialTool.acceptance;

        throwExceptionIfTrue(isMissingAtLeastOneTask, AT_LEAST_ONE_TASK_IS_REQUIRED);
    }

    private void throwExceptionIfDuplicateTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        throwExceptionIfTrue(isDuplicateTestEquipmentSpecialTool(id, testEquipmentSpecialTool), CANNOT_INSERT_DUPLICATE_VALUES);
    }

    public boolean isDuplicateTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        MaintenanceProcedure maintenanceProcedure = maintenanceProcedureDao.findById(id);
        return maintenanceProcedure.testEquipmentSpecialTools.stream()
                .anyMatch(tool ->
                        Objects.equals(tool.testEquipmentSpecialToolRef.id, testEquipmentSpecialTool.testEquipmentSpecialToolRef.id) &&
                                !Objects.equals(tool.testEquipmentSpecialToolId, testEquipmentSpecialTool.testEquipmentSpecialToolId));
    }

    public void validateUpdateTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        throwExceptionIfBlankOrNull(id, MAINTENANCE_PROCEDURE_ID_NULL);
        throwExceptionIfNull(testEquipmentSpecialTool.testEquipmentSpecialToolRef, TEST_EQUIPMENT_SPECIAL_TOOL_REQUIRED);
        throwExceptionIfBlankOrNull(testEquipmentSpecialTool.testEquipmentSpecialToolRef.description, DESCRIPTION_REQUIRED);
        throwExceptionIfNull(testEquipmentSpecialTool.testEquipmentSpecialToolRef.managedByNodeRef, MANAGED_BY_REQUIRED);
        throwExceptionIfNull(testEquipmentSpecialTool.testEquipmentSpecialToolId, TEST_EQUIPMENT_SPECIAL_TOOL_ID_NULL);
        throwExceptionIfMissingAtLeastOneTask(testEquipmentSpecialTool);
        throwExceptionIfDuplicateTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    public void validateDeleteTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        throwExceptionIfBlankOrNull(id, MAINTENANCE_PROCEDURE_ID_NULL);
        throwExceptionIfNull(testEquipmentSpecialTool, TEST_EQUIPMENT_SPECIAL_TOOL_ID_NULL);
        throwExceptionIfBlankOrNull(testEquipmentSpecialTool.testEquipmentSpecialToolId, TEST_EQUIPMENT_SPECIAL_TOOL_ID_NULL);
    }

    public void validateAddCatalogPart(String id, MaintenanceProcedureCatalogedPart mpCatalogPart) {
        validateCatalogPart(id, mpCatalogPart);
    }

    private void validateCatalogPart(String id, MaintenanceProcedureCatalogedPart mpCatalogPart) {
        throwExceptionIfNull(id, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfNull(mpCatalogPart, MP_CATALOG_PART_CANNOT_BE_NULL);
        throwExceptionIfNull(mpCatalogPart.catalogedPart, CATALOG_PART_CANNOT_BE_NULL);
        throwExceptionIfNull(mpCatalogPart.maintenanceIntervalType, MAINTENANCE_INTERVAL_TYPE_CANNOT_BE_NULL);
        throwExceptionIfTrue(isDuplicateCatalogPart(id, mpCatalogPart), DUPLICATE_CATALOG_PART);
        throwExceptionIfTrue(mpCatalogPart.quantity > 9999 || mpCatalogPart.quantity < 1, QUANTITY_VALUE_INVALID);
    }

    public boolean isDuplicateCatalogPart(String id, MaintenanceProcedureCatalogedPart mpCatalogPart) {
        MaintenanceProcedure maintenanceProcedure = maintenanceProcedureDao.findById(id);
        return maintenanceProcedure.catalogedParts.stream()
                .anyMatch(part ->
                        Objects.equals(part.catalogedPart.id, mpCatalogPart.catalogedPart.id) &&
                                Objects.equals(part.maintenanceIntervalType, mpCatalogPart.maintenanceIntervalType) &&
                                !Objects.equals(part.catalogedPartId, mpCatalogPart.catalogedPartId));
    }

    public void validateUpdateCatalogPart(String id, MaintenanceProcedureCatalogedPart mpCatalogPart) {
        validateCatalogPart(id, mpCatalogPart);
        throwExceptionIfNull(mpCatalogPart.catalogedPartId, CATALOG_PART_CANNOT_BE_NULL);
    }

    public void validateDeleteCatalogPart(String id, MaintenanceProcedureCatalogedPart mpCatalogPart) {
        throwExceptionIfNull(id, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfNull(mpCatalogPart, MP_CATALOG_PART_CANNOT_BE_NULL);
        throwExceptionIfNull(mpCatalogPart.catalogedPart, CATALOG_PART_CANNOT_BE_NULL);
    }

    public void validateAddMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        throwExceptionIfBlankOrNull(id, MAINTENANCE_PROCEDURE_ID_NULL);
        throwExceptionIfNull(miscellaneousSupply.miscellaneousSupplyRef, MISCELLANEOUS_SUPPLY_ID_CANNOT_BE_NULL);
        throwExceptionIfBlankOrNull(miscellaneousSupply.miscellaneousSupplyRef.description, DESCRIPTION_REQUIRED);
        throwExceptionIfNull(miscellaneousSupply.miscellaneousSupplyRef.managedByNodeRef, MANAGED_BY_REQUIRED);
        throwExceptionIfMissingAtLeastOneTask(miscellaneousSupply);
        throwExceptionIfDuplicateMiscellaneousSupply(id, miscellaneousSupply);
    }

    private void throwExceptionIfMissingAtLeastOneTask(MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        boolean isMissingAtLeastOneTask = !miscellaneousSupply.inspection
                && !miscellaneousSupply.preventativeMaintenance
                && !miscellaneousSupply.calibration
                && !miscellaneousSupply.scheduledPartsReplacement
                && !miscellaneousSupply.acceptance;

        throwExceptionIfTrue(isMissingAtLeastOneTask, AT_LEAST_ONE_TASK_IS_REQUIRED);
    }

    private void throwExceptionIfDuplicateMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        throwExceptionIfTrue(isDuplicateMiscellaneousSupply(id, miscellaneousSupply), CANNOT_INSERT_DUPLICATE_VALUES);
    }

    public boolean isDuplicateMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        MaintenanceProcedure maintenanceProcedure = maintenanceProcedureDao.findById(id);
        return maintenanceProcedure.miscellaneousSupplies.stream()
                .anyMatch(supply ->
                        Objects.equals(supply.miscellaneousSupplyRef.id, miscellaneousSupply.miscellaneousSupplyRef.id) &&
                                !Objects.equals(supply.miscellaneousSupplyId, miscellaneousSupply.miscellaneousSupplyId));
    }

    public void validateUpdateMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        throwExceptionIfBlankOrNull(id, MAINTENANCE_PROCEDURE_ID_NULL);
        throwExceptionIfNull(miscellaneousSupply.miscellaneousSupplyRef, MISCELLANEOUS_SUPPLY_REQUIRED);
        throwExceptionIfBlankOrNull(miscellaneousSupply.miscellaneousSupplyRef.description, DESCRIPTION_REQUIRED);
        throwExceptionIfNull(miscellaneousSupply.miscellaneousSupplyRef.managedByNodeRef, MANAGED_BY_REQUIRED);
        throwExceptionIfNull(miscellaneousSupply.miscellaneousSupplyId, MISCELLANEOUS_SUPPLY_ID_CANNOT_BE_NULL);
        throwExceptionIfMissingAtLeastOneTask(miscellaneousSupply);
        throwExceptionIfDuplicateMiscellaneousSupply(id, miscellaneousSupply);
    }

    public void validateDeleteMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        throwExceptionIfBlankOrNull(id, MAINTENANCE_PROCEDURE_ID_NULL);
        throwExceptionIfNull(miscellaneousSupply, MISCELLANEOUS_SUPPLY_ID_CANNOT_BE_NULL);
        throwExceptionIfBlankOrNull(miscellaneousSupply.miscellaneousSupplyId, MISCELLANEOUS_SUPPLY_ID_CANNOT_BE_NULL);
    }

    public void validateAddCalibrationTask(String id, CalibrationTask calibrationTask) {
        throwExceptionIfBlankOrNull(id, MAINTENANCE_PROCEDURE_ID_NULL);
        throwExceptionIfNull(calibrationTask, CALIBRATION_TASK_REQUIRED);
        throwExceptionIfNotDraft(id);
        throwExceptionIfBlankOrNull(calibrationTask.statement, CALIBRATION_STATEMENT_REQUIRED);
        throwExceptionIfBlankOrNull(calibrationTask.acceptableValuesText, CALIBRATION_ACCEPTABLE_VALUE_REQUIRED);
        throwExceptionIfNull(calibrationTask.testPoint, CALIBRATION_TEST_POINT_VALUE_REQUIRED);
        throwExceptionIfTestPointsOutOfRange(calibrationTask);
    }

    public void throwExceptionIfTestPointsOutOfRange(CalibrationTask calibrationTask) {
        if (calibrationTask.testPoint < 1 || calibrationTask.testPoint > 100) {
            throw new ValidationException(CALIBRATION_TEST_POINT_VALUE_OUT_OF_RANGE);
        }
    }

    public void validateUpdateCalibrationTask(String id, CalibrationTask calibrationTask) {
        validateAddCalibrationTask(id, calibrationTask);
        throwExceptionIfNull(calibrationTask.taskId, CALIBRATION_TASK_REQUIRED);
    }

    public void validateDeleteCalibrationTask(String id, CalibrationTask calibrationTask) {
        throwExceptionIfBlankOrNull(id, MAINTENANCE_PROCEDURE_ID_NULL);
        throwExceptionIfNotDraft(id);
        throwExceptionIfNull(calibrationTask, CALIBRATION_TASK_REQUIRED);
        throwExceptionIfBlankOrNull(calibrationTask.taskId, CALIBRATION_TASK_REQUIRED);
    }

    public void validateAddTask(String id, Task task) {
        throwExceptionIfNotDraft(id);
        taskValidator.validate(task);
    }

    public void validateAssociationOfMaintenancePlan(MaintenanceProcedure maintenanceProcedure, MaintenancePlanRef maintenancePlanRef) {
        throwExceptionIfNull(maintenanceProcedure, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfNull(maintenancePlanRef, MAINTENANCE_PLAN_REF_CANNOT_BE_NULL);
        throwExceptionIfDraft(maintenanceProcedure);
        throwExceptionIfNotActive(maintenanceProcedure);
    }

    public void validateUpdateTask(String id, Task task) {
        validateAddTask(id, task);
    }

    public void validateDeleteTask(String id) {
        throwExceptionIfNotDraft(id);
    }

    public void validateAbleToPromote(MaintenanceProcedure maintenanceProcedure, String userSite) {
        throwExceptionIfNull(maintenanceProcedure, MAINTENANCE_PROCEDURE_CANNOT_BE_NULL);
        throwExceptionIfDraft(maintenanceProcedure);
        throwExceptionIfNotActive(maintenanceProcedure);
        throwExceptionIfTrue(userSite.equals(maintenanceProcedure.managedByNodeRef.id), UNABLE_TO_PROMOTE_IF_AT_SAME_SITE);
    }

    public void validateAttachment(String id, Attachment attachment) {
        throwExceptionIfBlankOrNull(id, MAINTENANCE_PROCEDURE_ID_NULL);
        throwExceptionIfNull(attachment, "Attachment is required");
        throwExceptionIfNull(attachment.fileRef, "Attachment File Ref is required");
        throwExceptionIfNull(attachment.fileRef.fileId, "Attachment File Ref is required");
    }
}
