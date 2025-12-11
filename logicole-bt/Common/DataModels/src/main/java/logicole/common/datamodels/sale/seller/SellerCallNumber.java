package logicole.common.datamodels.sale.seller;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.order.buyer.BuyerRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SellerCallNumber extends PersistedEntity {
    public BuyerRef buyerRef;
    public SellerRef sellerRef;
    public String nextCallNumber;
}