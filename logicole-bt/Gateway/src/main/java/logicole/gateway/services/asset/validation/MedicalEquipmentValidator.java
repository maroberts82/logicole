package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.asset.management.MedicalEquipmentGeneralInformation;
import logicole.common.datamodels.asset.management.TransactionReasonRef;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.MedicalEquipmentService;
import logicole.gateway.services.abi.item.ItemService;
import logicole.gateway.services.organization.OrganizationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class MedicalEquipmentValidator {

    private static final MonetaryValue CAPITAL_THRESHOLD = new MonetaryValue(250000);

    @Inject
    ItemService itemService;
    @Inject
    OrganizationService organizationService;
    @Inject
    MedicalEquipmentService medicalEquipmentService;

    private static final String IS_REQUIRED = " is required";
    private static final String duplicateSerialError = "Serial Number duplicated for the Manufacturer and Nameplate Model";

    public void validateAll(@NotNull Asset asset, boolean isGain, TransactionReasonRef transactionReasonRef) {
        List<String> errors = new ArrayList<>();
        validateGeneralInformation(asset, errors);
        validateAcquisitionInformation(asset, errors, transactionReasonRef);
        validateCustomer(asset, errors);
        validateItem(asset, errors);
        if (!isGain) {
            validateECN(asset, errors);
        }
        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    public void validateGeneralInformation(@NotNull Asset asset) {
        List<String> errors = new ArrayList<>();
        validateGeneralInformation(asset, errors);
        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    private void validateGeneralInformation(Asset asset, List<String> errors) {
        if (asset.medicalEquipmentAsset != null && asset.medicalEquipmentAsset.generalInformation != null) {
            if (StringUtil.isEmptyOrNull(asset.medicalEquipmentAsset.generalInformation.manufacturerSerial)) {
                errors.add("Manufacturer Serial" + IS_REQUIRED);
            } else {
                validateSerialNumber(asset);
            }
            if (asset.medicalEquipmentAsset.generalInformation.manufacturerRef == null
                    || StringUtil.isEmptyOrNull(asset.medicalEquipmentAsset.generalInformation.manufacturerRef.getId())) {
                errors.add("Manufacturer" + IS_REQUIRED);
            }
            if (asset.medicalEquipmentAsset.generalInformation.commodityCodeRef == null
                    || StringUtil.isEmptyOrNull(asset.medicalEquipmentAsset.generalInformation.commodityCodeRef.getId())) {
                errors.add("Commodity Code" + IS_REQUIRED);
            }
            if (asset.medicalEquipmentAsset.generalInformation.acquisitionFundCodeRef == null
                    || StringUtil.isEmptyOrNull(asset.medicalEquipmentAsset.generalInformation.acquisitionFundCodeRef.getId())) {
                errors.add("Acquisition Fund Code" + IS_REQUIRED);
            }
        } else {
            errors.add("Manufacturer Serial" + IS_REQUIRED);
            errors.add("Manufacturer" + IS_REQUIRED);
            errors.add("Commodity Code" + IS_REQUIRED);
            errors.add("Acquisition Fund Code" + IS_REQUIRED);
        }
    }

    private void validateCustomer(Asset asset, List<String> errors) {
        if (asset.medicalEquipmentAsset != null) {
            if (!isOrganizationValid(asset.medicalEquipmentAsset.customerRef)) {
                errors.add("Customer" + IS_REQUIRED);
            }
        } else {
            errors.add("Customer" + IS_REQUIRED);
        }
    }

    private void validateAcquisitionInformation(Asset asset, List<String> errors, TransactionReasonRef transactionReasonRef) {
        if (asset.acquisitionInformation != null) {
            if (asset.acquisitionInformation.acquisitionCost == null) {
                errors.add("Acquisition Cost" + IS_REQUIRED);
            } else {
                if (asset.medicalEquipmentAsset.generalInformation.commodityCodeRef.commodityClassName.contains("Capital")
                        && asset.acquisitionInformation.acquisitionCost.compareTo(CAPITAL_THRESHOLD) < 0) {
                    errors.add("Acquisition Cost for Capital Equipment must be at least $" + CAPITAL_THRESHOLD.getStringVal());
                } else if ((transactionReasonRef != null && "IOM".equalsIgnoreCase(transactionReasonRef.reasonCode))
                        && asset.medicalEquipmentAsset.generalInformation.commodityCodeRef.commodityClassName.contains("Expense")
                        && (CAPITAL_THRESHOLD.compareTo(asset.acquisitionInformation.acquisitionCost) <= 0)) {
                    // This validation will need to be removed once we start working on Equipment gained with IOM
                    // and acquisition cost is greater than $250,000
                    errors.add("Acquisition Cost must be less than $" + CAPITAL_THRESHOLD.getStringVal());
                }
            }
            if (asset.acquisitionInformation.accumulatedDepreciation != null
                    && asset.acquisitionInformation.accumulatedDepreciation.compareTo(asset.acquisitionInformation.acquisitionCost) > 0) {
                errors.add("Accumulated Depreciation cannot exceed Acquisition Cost");
            }
            if (asset.acquisitionInformation.acquisitionDate.after(new Date())) {
                errors.add("Acquisition Date cannot be after today's date");
            }
        } else {
            errors.add("Acquisition Cost" + IS_REQUIRED);
        }
    }

    private void validateItem(Asset asset, List<String> errors) {
        if (asset.itemRef == null || StringUtil.isEmptyOrNull(asset.itemRef.getId())) {
            errors.add("Product" + IS_REQUIRED);
        } else {
            Item item = itemService.getItemById(asset.itemRef.getId());
            if (item == null || StringUtil.isEmptyOrNull(item.getId())) {
                errors.add("Product is not valid");
            }
        }
    }

    private void validateSerialNumber(Asset asset) {
        // Find existing Asset with same serialNumber, manufacturer and nameplate model
        Asset existingAsset = medicalEquipmentService.getMedicalEquipmentBySerial(asset.medicalEquipmentAsset.generalInformation.manufacturerSerial,
                asset.medicalEquipmentAsset.generalInformation.nameplateModelNumber,
                asset.medicalEquipmentAsset.generalInformation.manufacturerRef.getId());
        if (existingAsset != null && !existingAsset.getId().equals(asset.getId())) {
            throw new ValidationException(duplicateSerialError);
        }
    }

    public void validateGainSerialNumbers(List<Asset> assets) {
        assets.forEach(asset -> {
            validateSerialNumber(asset);
        });
        // Check if any duplicates within all ECNs gained
        for (int i = 0; i < assets.size(); i ++) {
            MedicalEquipmentGeneralInformation curr = assets.get(i).medicalEquipmentAsset.generalInformation;
            for (int j = i + 1; j < assets.size(); j ++) {
                MedicalEquipmentGeneralInformation next = assets.get(j).medicalEquipmentAsset.generalInformation;
                if (curr.manufacturerSerial.equals(next.manufacturerSerial)) {
                    if (curr.nameplateModelNumber.equals(next.nameplateModelNumber)
                    && curr.manufacturerRef.getId().equals(next.manufacturerRef.getId())) {
                        throw new ValidationException(duplicateSerialError);
                    }
                }
            }
        }
    }

    private boolean isOrganizationValid(OrganizationRef organizationRef) {
        boolean isValid = false;
        if (organizationRef != null && !StringUtil.isEmptyOrNull(organizationRef.getId())) {
            Organization org = organizationService.getOrganization(organizationRef.getId());
            if (org != null && !StringUtil.isEmptyOrNull(org.getId())) {
                isValid = true;
            }
        }
        return isValid;
    }

    private void validateECN(Asset asset, List<String> errors) {
        if (StringUtil.isEmptyOrNull(asset.identifier)) {
            errors.add("ECN" + IS_REQUIRED);
        } else {
            Asset existingECN = medicalEquipmentService.getMedicalEquipmentByECN(asset.identifier);
            if (existingECN != null && !existingECN.getId().equals(asset.getId())) {
                errors.add("ECN is not unique for site " + asset.managedByNodeRef.name);
            }
        }
    }
}
