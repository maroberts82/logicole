package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.workorder.Standards;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;


@ApplicationScoped
public class StandardsValidator {
    public void validate(@NotNull Standards standards ) {
        if (standards.regulatoryComplianceCodeRef == null || StringUtil.isEmptyOrNull(standards.regulatoryComplianceCodeRef.getId())) {
            throw new ValidationException("Regulatory Compliance Code Standard is required");
        } else if (StringUtil.isEmptyOrNull(standards.regulatoryComplianceSubject)) {
            throw new ValidationException("Regulatory Compliance Subject is required");
        }
    }
}
