package logicole.common.datamodels.finance.output;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.order.OrderInformationRef;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Commitment extends PersistedEntity {
    public BuyerRef buyerRef;
    public String externalCoordinationId;
    public FundingParentChild fundingNodes;
    public FundingSourceRef fundingSourceRef;
    public boolean isDebit;
    public boolean isUpdate;
    //public SellerRef sellerRef; not needed if in the offer
    public Catalog catalog;
    public OrderInformationRef orderInformationRef;
    public Integer quantity;
    //public Double price; not needed if in the offer
    public Date requestedDelivery;

}
