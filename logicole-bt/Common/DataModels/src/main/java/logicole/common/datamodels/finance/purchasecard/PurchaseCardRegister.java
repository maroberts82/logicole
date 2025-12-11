package logicole.common.datamodels.finance.purchasecard;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.order.AuthorizedSupplier;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.sale.seller.SellerRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseCardRegister extends PersistedEntity implements IReferencedData {
    public EReconciliationState reconciliationState;
    public OrderInformationRef orderInformationRef;
     public EPurchaseCardRegisterOrderTypeCode orderTypeCode;
    // Links to a purchase card
    public PurchaseCardRef purchaseCardRef;
    public String callNumber;
    public String purchaseType;
    public Date reconciledDate;
    public String contractNumber;
    public AuthorizedSupplier supplierRef;
    public SellerRef sellerRef;
    public Date dfasTxDate;
    public Date voidedDate;
    // Dollar amount reconciled against bank
    public MonetaryValue reconciledTotal = new MonetaryValue();
    public MonetaryValue outstandingTotal = new MonetaryValue();
    public MonetaryValue orderAdjustment = new MonetaryValue();
    public Date orderDate;
    public List<ReconciliationPeriodRef> reconciliationPeriodRefs = new ArrayList();

    @Override
    @JsonIgnore
    @BsonIgnore
    public PurchaseCardRegisterRef getRef() {
        PurchaseCardRegisterRef ref = new PurchaseCardRegisterRef();
        ref.id = getId();
        return ref;
    }
}
