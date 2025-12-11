package logicole.common.datamodels.finance.output;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Obligation extends PersistedEntity implements IReferencedData {
    public BuyerRef buyerRef;
    public String sellerType;
    public FundingNodeRef fundingNodeRef;
    public String fundingNodeChildName;
    public FundingSourceRef fundingSourceRef;
    public String businessEventType;
    public Boolean isDebit;
    public String documentIdentifier;
    public String contractIdentifier;
    public Date requestedDeliveryDate;
    public Date createdDate;
    public MonetaryValue totalAmount;
    public Integer quantity;
    public String enterpriseProductIdentifier;
    public String longItemDescription;
    public String packageUnit;
    public String commodityClassName;
    public String commodityCode;

    @Override
    @BsonIgnore
    @JsonIgnore
    public ObligationRef getRef() {
        ObligationRef ref = new ObligationRef();
        ref.id = getId();
        return ref;
    }

}
