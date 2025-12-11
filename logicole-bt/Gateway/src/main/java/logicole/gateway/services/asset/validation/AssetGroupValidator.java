package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.management.AssetGroup;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.AssetGroupService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.realproperty.FacilityService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class AssetGroupValidator {
    @Inject
    private AssetGroupService assetGroupService;
    @Inject
    private FacilityService facilityService;
    @Inject
    private OrganizationService organizationService;

    public void validate(@NotNull AssetGroup assetGroup) {
        List<String> errors = new ArrayList<>();

        validateDetails(assetGroup, errors);
        validateIndex(assetGroup, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    public void validateFacilityAndOrganization(@NotNull AssetGroup assetGroup) {
        List<String> errors = new ArrayList<>();

        validateFacility(assetGroup.facilityRef, errors);
        validateOrganization(assetGroup.managedByNodeRef, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }


    private void validateFacility(FacilityRef facilityRef, List<String> errors) {
        if (facilityRef == null || StringUtil.isEmptyOrNull(facilityRef.getId())) {
            errors.add("Facility is required for AssetGroup");
        } else {
            Facility facility = facilityService.getFacilityById(facilityRef.getId());
            if (facility == null || StringUtil.isEmptyOrNull(facility.getId())) {
                errors.add("Facility is not valid");
            }
        }
    }

    private void validateOrganization(OrganizationRef orgRef, List<String> errors) {
        if (orgRef != null && !StringUtil.isEmptyOrNull(orgRef.getId())) {
            Organization org = organizationService.getOrganization(orgRef.getId());
            if (org == null || StringUtil.isEmptyOrNull(org.getId())) {
                errors.add("Managed-by organization is not valid");
            }
        }
    }

    private void validateIndex(AssetGroup assetGroup, List<String> errors) {
        try {
            assetGroupService.validateUniqueIndex(assetGroup);
        } catch (ApplicationException ex) {
            errors.add(ex.getMessage());
        }
    }

    private void validateDetails(AssetGroup assetGroup, List<String> errors) {
        if (StringUtil.isEmptyOrNull(assetGroup.assetGroupName)) {
            errors.add("Name is required for AssetGroup");
        }

        if (assetGroup.managedByNodeRef == null || StringUtil.isEmptyOrNull(assetGroup.managedByNodeRef.getId())) {
            errors.add("Managed-by organization is required for AssetGroup");
        }

        if (assetGroup.nomenclatureRef == null || StringUtil.isEmptyOrNull(assetGroup.nomenclatureRef.getId())) {
            errors.add("Nomenclature is required for AssetGroup");
        }

        if (assetGroup.facilityRef == null || StringUtil.isEmptyOrNull(assetGroup.facilityRef.getId())) {
            errors.add("Facility is required for AssetGroup");
        }

        if (assetGroup.riskFactor == null) {
            errors.add("Risk Factor is required for AssetGroup");
        }

        if (assetGroup.assetType == null) {
            errors.add("Asset Type is required for AssetGroup");
        }

        if (assetGroup.installationRef == null || StringUtil.isEmptyOrNull(assetGroup.installationRef.getId())) {
            errors.add("Installation is required for AssetGroup");
        }

        if (assetGroup.installationSiteRef == null || StringUtil.isEmptyOrNull(assetGroup.installationSiteRef.getId())) {
            errors.add("Installation Site is required for AssetGroup");
        }
    }
}
