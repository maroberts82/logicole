package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.LocationInformation;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.AssetService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.realproperty.FacilityService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class AssetValidator {
    @Inject
    AssetService assetService;
    @Inject
    FacilityService facilityService;
    @Inject
    OrganizationService organizationService;

    public void validate(@NotNull Asset asset) {
        List<String> errors = new ArrayList<>();

        validateDetails(asset, errors);
        validateIndex(asset, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    public void validateFacilityAndOrganization(@NotNull Asset asset) {
        List<String> errors = new ArrayList<>();

        validateFacility(asset.locationInformation.facilityRef, errors);
        validateOrganization(asset.managedByNodeRef, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    private void validateFacility(FacilityRef facilityRef, List<String> errors) {
        if (facilityRef == null || StringUtil.isEmptyOrNull(facilityRef.getId())) {
            errors.add("Facility is required for Asset");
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
                errors.add("Managed-By organization is not valid");
            }
        }
    }

    private void validateIndex(Asset asset, List<String> errors) {
        try {
            assetService.validateUniqueIndex(asset);
        } catch (ApplicationException ex) {
            errors.add(ex.getMessage());
        }
    }

    private void validateLocationInformation(LocationInformation locationInformation, List<String> errors) {
        if (locationInformation == null) {
            errors.add("Location Information is required for Asset");
            return;
        }

        if (locationInformation.installationRef == null || StringUtil.isEmptyOrNull(locationInformation.installationRef.getId())) {
            errors.add("Installation is required for Asset");
        }

        if (locationInformation.installationSiteRef == null || StringUtil.isEmptyOrNull(locationInformation.installationSiteRef.getId())) {
            errors.add("Installation Site is required for Asset");
        }

        if (locationInformation.facilityRef == null || StringUtil.isEmptyOrNull(locationInformation.facilityRef.getId())) {
            errors.add("Facility is required for Asset");
        }

        if (locationInformation.otherLocation == null && locationInformation.spaceRef == null) {
            errors.add("Other Location is required if Space/Room is missing in Asset.LocationInformation");
        }
    }

    private void validateDetails(Asset asset, List<String> errors) {
        validateLocationInformation(asset.locationInformation, errors);

        if (asset.managedByNodeRef == null || StringUtil.isEmptyOrNull(asset.managedByNodeRef.getId())) {
            errors.add("Managed-by organization is required for AssetGroup");
        }

        if (asset.nomenclatureRef == null || StringUtil.isEmptyOrNull(asset.nomenclatureRef.getId())) {
            errors.add("Nomenclature is required for Asset");
        }

        if (StringUtil.isEmptyOrNull(asset.identifier)) {
            errors.add("Identifier is required for Asset");
        }

        if (asset.additionalInformation.riskFactor == null) {
            errors.add("Risk Factor is required in Asset.AdditionalInformation");
        }

        if (asset.assetType == null) {
            errors.add("Asset Type is required for Asset");
        }

    }
}
