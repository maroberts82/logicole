package logicole.common.datamodels.finance.validation;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FinanceValidationGroup extends PersistedEntity {

    public String id;
    public String name;
    public List<FinanceValidationRef> validationItems = new ArrayList<>();

}
