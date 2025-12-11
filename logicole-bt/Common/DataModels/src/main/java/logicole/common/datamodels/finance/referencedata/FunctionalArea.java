package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FunctionalArea extends PersistedEntity {

    public String  id;
    public String  name;
    public String  financialSystem;
}
