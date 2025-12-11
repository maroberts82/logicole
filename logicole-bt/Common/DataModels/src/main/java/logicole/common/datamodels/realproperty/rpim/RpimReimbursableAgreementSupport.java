package logicole.common.datamodels.realproperty.rpim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpimReimbursableAgreementSupport extends PersistedEntity {
    public String code;
    public String description;
    public String supportPercentage;
}
