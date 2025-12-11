package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.workorder.NonCatalogPart;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;

public class WorkOrderNonCatalogPartValidator {

    public void validate(NonCatalogPart nonCatalogPart) {
        if (StringUtil.isBlankOrNull(nonCatalogPart.partDescription)) {
            throw new ApplicationException("Part Description is required");
        }

        if (StringUtil.isBlankOrNull(nonCatalogPart.partNumber)) {
            throw new ApplicationException("Part Number is required");
        }

        if (StringUtil.isBlankOrNull(nonCatalogPart.source)) {
            throw new ApplicationException("Source is required");
        }

        if (nonCatalogPart.providedBy == null) {
            throw new ApplicationException("Provided By is required");
        }

        if (nonCatalogPart.unitCost == null) {
            throw new ApplicationException("Unit Cost is required");
        }

        if (nonCatalogPart.quantityUsed == null) {
            throw new ApplicationException("Quantity Used is required");
        }
    }

}
