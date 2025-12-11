package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.classification.EClassificationRequestStatus;
import logicole.common.datamodels.asset.classification.Manufacturer;
import logicole.common.datamodels.asset.classification.ManufacturerRequest;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.organization.OrganizationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ManufacturerRequestValidator {
    @Inject
    AssetClassificationService service;
    @Inject
    OrganizationService organizationService;

    public void validateAccess(@NotNull String id, @NotNull String currentOrganizationId) {
        ManufacturerRequest manufacturerRequest = service.getManufacturerRequestById(id);
        if (!manufacturerRequest.managedByNodeRef.getId().equals(currentOrganizationId)) {
            throw new ValidationException("You do not have access to this Manufacturer Request");
        }
    }

    public void validateManufacturerRequest(@NotNull ManufacturerRequest manufacturerRequest, @NotNull String organizationId) {
        List<String> errors = new ArrayList<>();
        Organization agencyOrg = organizationService.getAncestorOrgOfOrgType(organizationId, OrganizationConstants.AGENCY_ORG_TYPE_ID);

        errors.addAll(this.requiredManufacturerRequestFields(manufacturerRequest));
        errors.addAll(this.uniqueManufacturerRequestManufacturerCodeCheck(manufacturerRequest, agencyOrg.getId()));
        errors.addAll(this.uniqueManufacturerRequestCageCodeCheck(manufacturerRequest, agencyOrg.getId()));
        errors.addAll(this.uniqueManufacturerRequestDunsCodeCheck(manufacturerRequest, agencyOrg.getId()));

        errors.addAll(this.uniqueManufacturerCodeCheck(manufacturerRequest, agencyOrg.getId()));
        errors.addAll(this.uniqueManufacturerCageCodeCheck(manufacturerRequest, agencyOrg.getId()));
        errors.addAll(this.uniqueManufacturerDunsCodeCheck(manufacturerRequest, agencyOrg.getId()));

        this.validate(errors);
    }

    public List<String> requiredManufacturerRequestFields(ManufacturerRequest manufacturerRequest) {
        if (StringUtil.isEmptyOrNull(manufacturerRequest.manufacturerName)) {
            return Arrays.asList("Manufacturer Name is required");
        }
        return Collections.emptyList();
    }

    public List<String> uniqueManufacturerCodeCheck(ManufacturerRequest manufacturerRequest, String organizationId) {
        // Duplicate null/empty Manufacturer Code is okay
        if (!StringUtil.isEmptyOrNull(manufacturerRequest.manufacturerCode)) {
            Manufacturer existingManufacturer = service.getManufacturerByNameCodeAndOrg(
                    manufacturerRequest.manufacturerName, manufacturerRequest.manufacturerCode, organizationId);
            if (existingManufacturer != null && !existingManufacturer.getId().equals(manufacturerRequest.getId())) {
                String errorMsg = String.format("Manufacturer with this Manufacturer Code already exists: %s",
                        this.getJoinedString(" - ", existingManufacturer.manufacturerName, existingManufacturer.manufacturerCode));
                return Arrays.asList(errorMsg);
            }
        }
        return Collections.emptyList();
    }

    public List<String> uniqueManufacturerCageCodeCheck(ManufacturerRequest manufacturerRequest, String organizationId) {
        // Duplicate null/empty CAGE Code is okay
        if (!StringUtil.isEmptyOrNull(manufacturerRequest.cageCode)) {
            Manufacturer existingManufacturer = service.getManufacturerByCageCodeAndOrg(manufacturerRequest.cageCode, organizationId);
            if (existingManufacturer != null && !existingManufacturer.getId().equals(manufacturerRequest.getId())) {
                String errorMsg = String.format("Manufacturer with this CAGE Code already exists: %s",
                        this.getJoinedString(" - ", existingManufacturer.manufacturerName, existingManufacturer.manufacturerCode));
                return Arrays.asList(errorMsg);
            }
        }
        return Collections.emptyList();
    }

    public List<String> uniqueManufacturerDunsCodeCheck(ManufacturerRequest manufacturerRequest, String organizationId) {
        // Duplicate null/empty DUNS Code is okay
        if (!StringUtil.isEmptyOrNull(manufacturerRequest.dunsCode)) {
            Manufacturer existingManufacturer =
                    service.getManufacturerByDunsCodeAndOrg(manufacturerRequest.dunsCode, organizationId);
            if (existingManufacturer != null && !existingManufacturer.getId().equals(manufacturerRequest.getId())) {
                String errorMsg = String.format("Manufacturer with this DUNS Code already exists: %s",
                        this.getJoinedString(" - ", existingManufacturer.manufacturerName, existingManufacturer.manufacturerCode));
                return Arrays.asList(errorMsg);
            }
        }
        return Collections.emptyList();
    }

    public List<String> uniqueManufacturerRequestManufacturerCodeCheck(ManufacturerRequest manufacturerRequest, String organizationId) {
        // Duplicate null/empty Manufacturer Code is okay
        if (!StringUtil.isEmptyOrNull(manufacturerRequest.manufacturerCode)) {
            ManufacturerRequest existingManufacturerRequest
                    = service.getManufacturerRequestByManufacturerCodeAndOrg(manufacturerRequest.manufacturerCode, organizationId);
            if (existingManufacturerRequest != null && !existingManufacturerRequest.getId().equals(manufacturerRequest.getId())) {
                String errorMsg = String.format("Manufacturer Request with this Manufacturer Code already exists: %s",
                        this.getJoinedString(" - ", existingManufacturerRequest.manufacturerName, existingManufacturerRequest.manufacturerCode));
                return Arrays.asList(errorMsg);
            }
        }
        return Collections.emptyList();
    }

    public List<String> uniqueManufacturerRequestCageCodeCheck(ManufacturerRequest manufacturerRequest, String organizationId) {
        // Duplicate null/empty CAGE Code is okay
        if (!StringUtil.isEmptyOrNull(manufacturerRequest.cageCode)) {
            ManufacturerRequest existingManufacturerRequest =
                    service.getManufacturerRequestByCageCodeAndOrg(manufacturerRequest.cageCode, organizationId);
            if (existingManufacturerRequest != null && !existingManufacturerRequest.getId().equals(manufacturerRequest.getId())) {
                String errorMsg = String.format("Manufacturer Request with this CAGE Code already exists: %s",
                        this.getJoinedString(" - ", existingManufacturerRequest.manufacturerName, existingManufacturerRequest.manufacturerCode));
                return Arrays.asList(errorMsg);
            }
        }
        return Collections.emptyList();
    }

    public List<String> uniqueManufacturerRequestDunsCodeCheck(ManufacturerRequest manufacturerRequest, String organizationId) {
        // Duplicate null/empty DUNS Code is okay
        if (!StringUtil.isEmptyOrNull(manufacturerRequest.dunsCode)) {
            ManufacturerRequest existingManufacturerRequest =
                    service.getManufacturerRequestByDunsCodeAndOrg(manufacturerRequest.dunsCode, organizationId);
            if (existingManufacturerRequest != null && !existingManufacturerRequest.getId().equals(manufacturerRequest.getId())) {
                String errorMsg = String.format("Manufacturer Request with this DUNS Code already exists: %s",
                        this.getJoinedString(" - ", existingManufacturerRequest.manufacturerName, existingManufacturerRequest.manufacturerCode));
                return Arrays.asList(errorMsg);
            }
        }
        return Collections.emptyList();
    }

    public void validateReworkStatusAndScope(@NotNull String manufacturerRequestId, @NotNull String currentOrgId) {
        ManufacturerRequest persistedManufacturerRequest = service.getManufacturerRequestById(manufacturerRequestId);
        List<String> errors = new ArrayList<>();

        if (persistedManufacturerRequest.status != EClassificationRequestStatus.REWORK) {
            errors.add("Manufacturer request not in correct status.");
        }

        if (!persistedManufacturerRequest.managedByNodeRef.getId().equals(currentOrgId)) {
            errors.add("No permission for this operation.");
        }

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    private void validate(List<String> errors) {
        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    private String getJoinedString(String delimiter, String... values) {
        return Arrays.asList(values).stream()
                .filter(s -> !StringUtil.isEmptyOrNull(s))
                .collect(Collectors.joining(delimiter));
    }
}
