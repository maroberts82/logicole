package logicole.common.datamodels.finance.validation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FinanceValidation extends PersistedEntity implements IReferencedData {
    public String id;
    public String name;
    public String processorName;
    public EFinanceValidationType validationType;

    @Override
    @JsonIgnore
    @BsonIgnore
    public FinanceValidationRef getRef() {
        FinanceValidationRef ref = new FinanceValidationRef();
        ref.id = id;
        ref.name = name;
        ref.processorName = processorName;
        ref.validationType = validationType;
        return ref;
    }
}
