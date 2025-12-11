package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.management.LicenseRegistry;
import logicole.common.datamodels.asset.management.MedicalEquipmentSoftware;
import logicole.common.datamodels.asset.management.SoftwareLicense;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.organization.OrganizationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class MedicalEquipmentSoftwareValidator {

    @Inject
    OrganizationService organizationService;

    public void validate(@NotNull MedicalEquipmentSoftware software) {
        List<String> errors = new ArrayList<>();
        validateDetails(software, errors);
        validateLicenses(software, errors);
        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    private void validateDetails(MedicalEquipmentSoftware software, List<String> errors) {
        if (software.ownedByNodeRef == null || !isOrganizationValid(software.ownedByNodeRef)) {
            errors.add("Owned-By Organization is required");
        }
        if (software.managedByNodeRef == null || !isOrganizationValid(software.managedByNodeRef)) {
            errors.add("Managed-By Organization is required");
        }
        if (StringUtil.isEmptyOrNull(software.version)) {
            errors.add("Version is Required");
        }
        if (software.softwareCompanyRef == null || StringUtil.isEmptyOrNull(software.softwareCompanyRef.getId())) {
            errors.add("Company is Required");
        }
        if (software.softwareNomenclatureRef == null || StringUtil.isEmptyOrNull(software.softwareNomenclatureRef.getId())) {
            errors.add("Nomenclature is Required");
        }
    }

    private void validateLicenses(MedicalEquipmentSoftware software, List<String> errors) {
        Set<String> uniqueErrors = new HashSet<>();
        for (SoftwareLicense softwareLicense : software.licenses) {
            if (softwareLicense.medium == null) {
                uniqueErrors.add("Medium is Required");
            }
            if (StringUtil.isEmptyOrNull(softwareLicense.licenseNumber)) {
                uniqueErrors.add("License Number is Required");
            }
            if (softwareLicense.totalQuantity == null) {
                uniqueErrors.add("Total Quantity is Required");
            } else {
                if (softwareLicense.registryList != null && softwareLicense.registryList.size() > softwareLicense.totalQuantity) {
                    uniqueErrors.add("Number of licenses registered greater than total quantity");
                }
            }
            Set<String> uniqueECN = new HashSet<>();
            for (LicenseRegistry registry : softwareLicense.registryList) {
                if (StringUtil.isEmptyOrNull(registry.keyValue)) {
                    uniqueErrors.add("Key value is required");
                }
                if (registry.assetRef != null && !StringUtil.isEmptyOrNull(registry.assetRef.getId())) {
                    if (uniqueECN.contains(registry.assetRef.getId())) {
                        uniqueErrors.add("Duplicate ECN: " + registry.assetRef.identifier  + " found for license");
                    } else {
                        uniqueECN.add(registry.assetRef.getId());
                    }
                }
            }
        }

        errors.addAll(uniqueErrors);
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
}
