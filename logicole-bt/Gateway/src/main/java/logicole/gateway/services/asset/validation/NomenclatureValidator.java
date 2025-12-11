package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.AssetClassificationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class NomenclatureValidator {

    @Inject
    AssetClassificationService service;

    public void validate(@NotNull Nomenclature nomenclature, @NotNull String currentOrgId) {
        List<String> errors = new ArrayList<>();

        validateDetails(nomenclature, errors);
        validateUniqueCode(currentOrgId, nomenclature, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    public void validateDetails(@NotNull Nomenclature nomenclature, List<String> errors) {
        if (nomenclature.assetType == null) {
            errors.add("Asset Type is required");
        }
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
        if (nomenclature.accountabilityCode == null) {
            errors.add("Accountability Code is required");
        }
        if (nomenclature.lifeExpectancyYearsQty == null) {
            errors.add("Life Expectancy is required");
        }
        if (nomenclature.lifeExpectancyYearsQty <= 0) {
            errors.add("Life Expectancy must be greater than zero");
        }
    }

    public void validateUniqueCode(@NotNull String currentOrgId, @NotNull Nomenclature nomenclature, List<String> errors) {
        Nomenclature existingNomenclature = service.getNomenclatureByCodeTypeAndOrg(
                nomenclature.nomenclatureCode, nomenclature.assetType.name(), currentOrgId);
        if (existingNomenclature != null && !existingNomenclature.getId().equals(nomenclature.getId())) {
            errors.add("Nomenclature code already exists");
        }
        NomenclatureRef ref = service.getNomenclatureRefByTextAndOrg(nomenclature.nomenclatureText, currentOrgId);
        if (ref != null && !ref.id.equals(nomenclature.getId())) {
            errors.add("Nomenclature text already exists");
        }
    }
}
