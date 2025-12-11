package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.classification.Manufacturer;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.AssetClassificationService;
import org.apache.commons.lang3.BooleanUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ManufacturerValidator {

    @Inject
    AssetClassificationService service;

    public void validate(@NotNull Manufacturer manufacturer, @NotNull String currentOrgId) {
        List<String> errors = new ArrayList<>();

        validateDetails(manufacturer, errors);
        validateUnique(currentOrgId, manufacturer, errors);
        validateActive(manufacturer, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    private void validateDetails(Manufacturer manufacturer, List<String> errors) {
        if (StringUtil.isEmptyOrNull(manufacturer.manufacturerName)) {
            errors.add("Manufacturer Name is required");
        }
    }

    private void validateUnique(String currentOrgId, Manufacturer manufacturer, List<String> errors) {
        Manufacturer findManufacturer = service.getManufacturerByNameCodeAndOrg(manufacturer.manufacturerName,
                manufacturer.manufacturerCode, currentOrgId);
        if (findManufacturer != null && !findManufacturer.getId().equals(manufacturer.getId())) {
            errors.add("Manufacturer already exists");
        }

        // Duplicate null/empty CAGE Code is okay
        Manufacturer mfrWithCageCode = service.getManufacturerByCageCodeAndOrg(manufacturer.cageCode, currentOrgId);
        if (mfrWithCageCode != null && !StringUtil.isEmptyOrNull(mfrWithCageCode.cageCode)
                && !mfrWithCageCode.getId().equals(manufacturer.getId())) {
            String msgStr = !StringUtil.isEmptyOrNull(mfrWithCageCode.manufacturerCode) ? " - " + mfrWithCageCode.manufacturerCode : "";
            errors.add("Manufacturer with this CAGE Code already exists: "
                    + mfrWithCageCode.manufacturerName + msgStr);
        }

        // Duplicate null/empty DUNS Code is okay
        Manufacturer mfrWithDunsCode = service.getManufacturerByDunsCodeAndOrg(manufacturer.dunsCode, currentOrgId);
        if (mfrWithDunsCode != null && !StringUtil.isEmptyOrNull(mfrWithDunsCode.dunsCode)
                && !mfrWithDunsCode.getId().equals(manufacturer.getId())) {
            String msgStr = !StringUtil.isEmptyOrNull(mfrWithDunsCode.manufacturerCode) ? " - " + mfrWithDunsCode.manufacturerCode : "";
            errors.add("Manufacturer with this DUNS Code already exists: "
                    + mfrWithDunsCode.manufacturerName + msgStr);
        }
    }

    private void validateActive(Manufacturer manufacturer, List<String> errors) {
        if (BooleanUtils.isNotTrue(manufacturer.isActive)) {
            errors.add("No permission for this operation");
        }
    }

}
