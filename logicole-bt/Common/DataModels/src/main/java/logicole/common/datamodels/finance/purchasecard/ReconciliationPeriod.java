package logicole.common.datamodels.finance.purchasecard;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.user.UserProfileRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReconciliationPeriod extends PersistedEntity implements IReferencedData {
    public PurchaseCardRef purchaseCardRef;
    public Date startDate;
    public Date endDate;
    public UserProfileRef userProfileRef;
    public Date reconciledDate;
    public MonetaryValue statementTotal = new MonetaryValue();
    public MonetaryValue paymentTotal = new MonetaryValue();
    public List<ReconciliationHistory> reconciliationHistories;

    @Override
    @JsonIgnore
    @BsonIgnore
    public ReconciliationPeriodRef getRef() {
        ReconciliationPeriodRef ref = new ReconciliationPeriodRef();
        ref.id = getId();
        ref.endDate = endDate;
        return ref;
    }
}
