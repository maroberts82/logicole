package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.general.exception.ValidationException;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MedicalEquipmentWorkOrderGainValidator {
    public void validate(Asset medicalEquipment) {
        if (medicalEquipment == null || medicalEquipment.medicalEquipmentAsset == null) {
            throw new ValidationException("Medical Equipment Gain is required");
        }

        if (!EAssetType.MEDICAL_EQUIPMENT.equals(medicalEquipment.assetType)) {
            throw new ValidationException("Must be a Medical Equipment asset");
        }

        if (medicalEquipment.itemRef == null || medicalEquipment.itemRef.enterpriseProductIdentifier == null) {
            throw new ValidationException("Product Identifier is required");
        }

        if (medicalEquipment.medicalEquipmentAsset.customerRef == null) {
            throw new ValidationException("Customer is required");
        }

        if (medicalEquipment.medicalEquipmentAsset.generalInformation == null) {
            throw new ValidationException("General Information is required");
        }
    }
}
