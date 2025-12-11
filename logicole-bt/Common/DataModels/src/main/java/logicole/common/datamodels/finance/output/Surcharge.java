package logicole.common.datamodels.finance.output;

import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.order.OrderInformationRef;

import java.util.Date;

public class Surcharge {
    public String externalCoordinationId;
    public boolean isUpdate;
    //public SellerRef sellerRef; not needed if in the offer
    public Catalog catalog;
    public Integer quantity;
    //public Double price; not needed if in the offer
    public Date requestedDelivery;
    public OrderInformationRef orderInformationRef;
    public FundingSourceRef fundingSourceRef;
    public BuyerRef buyerRef;
    public boolean isDebit;

}
