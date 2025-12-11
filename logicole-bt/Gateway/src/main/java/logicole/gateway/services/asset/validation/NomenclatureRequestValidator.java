package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.classification.EClassificationRequestStatus;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.classification.NomenclatureRequest;
import logicole.common.datamodels.asset.management.EAssetType;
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
import java.util.List;

@ApplicationScoped
public class NomenclatureRequestValidator {
    @Inject
    AssetClassificationService service;
    @Inject
    OrganizationService organizationService;

    public void validate(@NotNull NomenclatureRequest nomenclature, @NotNull String currentOrgId) {
        Organization agencyOrg = organizationService.getAncestorOrgOfOrgType(currentOrgId, OrganizationConstants.AGENCY_ORG_TYPE_ID);
        List<String> errors = new ArrayList<>();

        validateDetails(nomenclature, errors);
        validateUniqueCode(agencyOrg.getId(), nomenclature, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    public void validateAccess(@NotNull String id, @NotNull String currentOrgId) {
        NomenclatureRequest nomenclatureRequest = service.getNomenclatureRequestById(id);
        if (!nomenclatureRequest.managedByNodeRef.getId().equals(currentOrgId)) {
            throw new ValidationException("You do not have access to this Nomenclature Request");
        }
    }

    private void validateDetails(@NotNull NomenclatureRequest nomenclature, List<String> errors) {
        if (StringUtil.isEmptyOrNull(nomenclature.nomenclatureCode)) {
            errors.add("Nomenclature Code is required");
        }
        if (StringUtil.isEmptyOrNull(nomenclature.nomenclatureText)) {
            errors.add("Nomenclature Text is required");
        }
        if (nomenclature.nomenclatureClassNameRef == null || StringUtil.isEmptyOrNull(nomenclature.nomenclatureClassNameRef.getId())) {
            errors.add("Nomenclature Class Name is required");
        }
        if (nomenclature.riskLevel == null) {
            errors.add("Risk Level is required");
        }
        if (nomenclature.accountabilityCode == null || StringUtil.isEmptyOrNull(nomenclature.accountabilityCode)) {
            errors.add("Accountability Code is required");
        }
        if (nomenclature.lifeExpectancyYearsQty == null) {
            errors.add("Life Expectancy is required");
        }
        if (nomenclature.lifeExpectancyYearsQty <= 0) {
            errors.add("Life Expectancy must be greater than zero");
        }
    }

    public void validateUniqueCode(@NotNull String agencyOrgId, @NotNull NomenclatureRequest request, List<String> errors) {
        Nomenclature existingNomenclature = service.getNomenclatureByCodeTypeAndOrg(
                request.nomenclatureCode, EAssetType.MEDICAL_EQUIPMENT.name(), agencyOrgId);
        if (existingNomenclature != null && !existingNomenclature.getId().equals(request.getId())) {
            errors.add("A Nomenclature already exists with this code");
        }
        NomenclatureRef ref = service.getNomenclatureRefByTextAndOrg(request.nomenclatureText, agencyOrgId);
        if (ref != null && !ref.id.equals(request.getId())) {
            errors.add("A Nomenclature already exists with this text");
        }

        NomenclatureRequest existingRequest = service.getNomenclatureRequestByCode(request.nomenclatureCode);
        if (existingRequest != null && !existingRequest.getId().equals(request.getId())) {
            errors.add("A Nomenclature request already exists with this code");
        }
        existingRequest = service.getNomenclatureRequestByText(request.nomenclatureText);
        if (existingRequest != null && !existingRequest.getId().equals(request.getId())) {
            errors.add("A Nomenclature request already exists with this text");
        }
    }

    public void validateReworkStatusAndScope(@NotNull String nomenclatureRequestId, @NotNull String currentOrgId) {
        NomenclatureRequest persistedNomenclatureRequest = service.getNomenclatureRequestById(nomenclatureRequestId);
        List<String> errors = new ArrayList<>();

        if (persistedNomenclatureRequest.status != EClassificationRequestStatus.REWORK) {
            errors.add("Nomenclature request not in correct status.");
        }

        if (!persistedNomenclatureRequest.managedByNodeRef.getId().equals(currentOrgId)) {
            errors.add("No permission for this operation.");
        }

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }
}
