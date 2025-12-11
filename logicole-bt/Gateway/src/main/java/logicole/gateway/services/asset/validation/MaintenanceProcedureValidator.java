package logicole.gateway.services.asset.validation;

import com.google.common.base.Objects;
import logicole.common.datamodels.asset.maintenance.procedure.EProcedureOccupancyType;
import logicole.common.datamodels.asset.maintenance.procedure.EProcedureType;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedure;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class MaintenanceProcedureValidator {

    protected static final float LABOR_HOURS_MAX = 999.99f;
    protected static final float LABOR_HOURS_MIN = 0.01f;
    protected static final float MATERIAL_COST_MAX = 99999.99f;

    public void validate(MaintenanceProcedure maintenanceProcedure, boolean procedureIdentifierExists) {
        List<String> errors = new ArrayList<>();
        validateDetails(maintenanceProcedure, errors, procedureIdentifierExists);
        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    private void validateDetails(MaintenanceProcedure maintenanceProcedure, List<String> errors,
                                 boolean procedureIdentifierExists) {
        if (maintenanceProcedure == null) {
            errors.add("Maintenance Procedure is required");
            return;
        }

        if (procedureIdentifierExists) {
            errors.add("Procedure Identifier already exists");
        }

        if (StringUtil.isBlankOrNull(maintenanceProcedure.procedureIdentifier)) {
            errors.add("Procedure Identifier is required");
        }

        if (!isRegulatoryCompliance(maintenanceProcedure)
                && (maintenanceProcedure.nomenclatureRef == null
                || StringUtil.isBlankOrNull(maintenanceProcedure.nomenclatureRef.id))) {
            errors.add("Nomenclature is required");
        }

        if (!isRegulatoryCompliance(maintenanceProcedure)
                && (maintenanceProcedure.facilitySystemRef == null
                || StringUtil.isBlankOrNull(maintenanceProcedure.facilitySystemRef.id))) {
            errors.add("Facility System is required");
        }

        if (!isRegulatoryCompliance(maintenanceProcedure)
                && (maintenanceProcedure.facilitySubsystemRef == null
                || StringUtil.isBlankOrNull(maintenanceProcedure.facilitySubsystemRef.id))) {
            errors.add("Facility Subsystem is required");
        }

        if (!isRegulatoryCompliance(maintenanceProcedure)
                && (maintenanceProcedure.assemblyCategoryRef == null
                || StringUtil.isBlankOrNull(maintenanceProcedure.assemblyCategoryRef.id))) {
            errors.add("Assembly Category is required");
        }

        if (maintenanceProcedure.frequencyRef == null
                || maintenanceProcedure.frequencyRef.id == null) {
            errors.add("Frequency is required");
        }

        if (maintenanceProcedure.skillRef == null || maintenanceProcedure.skillRef.id == null) {
            errors.add("Skill is required");
        }

        if (StringUtil.isBlankOrNull(maintenanceProcedure.procedureType)) {
            errors.add("Procedure Type is required");
        }

        if (maintenanceProcedure.estimatedLaborHours != null &&
                maintenanceProcedure.estimatedLaborHours > LABOR_HOURS_MAX) {
            errors.add(String
                    .format("Estimated Labor Hours must be less than or equal to %s", LABOR_HOURS_MAX));
        }

        if (null != maintenanceProcedure.estimatedLaborHours) {
            int val = Float.compare(maintenanceProcedure.estimatedLaborHours, LABOR_HOURS_MIN);
            if (val < 0) {
                errors.add(String
                        .format("Estimated Labor Hours must be greater than %s", 0.00f));
            }
        }

        if (maintenanceProcedure.estimatedMaterialCost != null &&
                maintenanceProcedure.estimatedMaterialCost.getFloatVal() > MATERIAL_COST_MAX) {
            errors.add(String
                    .format("Estimated Material Cost must be less than or equal to %s",
                            MATERIAL_COST_MAX));
        }

        validateRegulatoryComplianceFields(maintenanceProcedure, errors);
        validateEProcedureOccupancyTypes(maintenanceProcedure, errors);
    }

    private void validateRegulatoryComplianceFields(MaintenanceProcedure maintenanceProcedure,
                                                    List<String> errors) {
        if (isRegulatoryCompliance(maintenanceProcedure)) {
            if (StringUtil.isBlankOrNull(maintenanceProcedure.itemRecipient)) {
                errors.add("Item Recipient is required");
            }

            if (StringUtil.isBlankOrNull(maintenanceProcedure.regulatoryComplianceSubject)) {
                errors.add("Regulatory Compliance Subject is required");
            }

            if (maintenanceProcedure.regulatoryComplianceActionRef == null
                    || maintenanceProcedure.regulatoryComplianceActionRef.name == null) {
                errors.add("Regulatory Compliance Action is required");
            }

            if (maintenanceProcedure.regulatoryComplianceCodeRef == null
                    || maintenanceProcedure.regulatoryComplianceCodeRef.name == null) {
                errors.add("Regulatory Compliance Code is required");
            }
        }
    }

    private boolean isRegulatoryCompliance(MaintenanceProcedure maintenanceProcedure) {
        return Objects.equal(maintenanceProcedure.procedureType, EProcedureType.REGULATORY_COMPLIANCE.displayText);
    }

    private void validateEProcedureOccupancyTypes(MaintenanceProcedure maintenanceProcedure, List<String> errors) {
        if (!ListUtil.isEmpty(maintenanceProcedure.eProcedureOccupancyTypes)) {
            List<EProcedureOccupancyType> occTypes = maintenanceProcedure.eProcedureOccupancyTypes;
            if (occTypes.contains(EProcedureOccupancyType.NONE) && occTypes.size() > 1) {
                errors.add("Cannot select more than one occupancy type if one of them is 'None'");
            }
        }
    }
}
