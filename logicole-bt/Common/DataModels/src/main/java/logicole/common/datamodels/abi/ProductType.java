package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductType extends PersistedEntity {

    public String productType;
}
