package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionReason extends PersistedEntity implements IReferencedData {
    public String reasonCode;
    public String reasonText;
    public String transactionCode;
    public boolean isReversible;
    public boolean isActive;

    @Override
    @BsonIgnore
    @JsonIgnore
    public TransactionReasonRef getRef() {
        TransactionReasonRef ref = new TransactionReasonRef();
        ref.id = getId();
        ref.reasonCode = reasonCode;
        ref.reasonText = reasonText;
        ref.transactionCode = transactionCode;
        ref.isReversible = isReversible;
        return ref;
    }
}
