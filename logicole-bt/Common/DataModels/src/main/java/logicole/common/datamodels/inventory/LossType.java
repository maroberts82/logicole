package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LossType extends PersistedEntity /*implements IReferencedData*/ {
    public String code;
    public String description;
    public String reasonCode;
    public Boolean isReversable;
    public Boolean qtyChangeInd;
}
