package logicole.common.datamodels.sale.seller;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BuyerSellerAccount extends PersistedEntity {
    public String buyerId;
    public String sellerId;
    public boolean autoFulfillmentIndicator;
    public boolean autoReceiptsIndicator;
    public String contractId;
    public MonetaryValue minimumOrderValue;
    public MonetaryValue maximumOrderValue;
    public String url;
    public String login;
    public String submissionFormType;

    public String customerAccountNumber;
    public String locationId;

   /* public BuyerSellerAccount() {}
    public BuyerSellerAccount(BuyerSellerAccountDTO buyerSellerDTO) {
        this.id = buyerSellerDTO.id;
        this.setId((buyerSellerDTO.id));
        this.buyerId = buyerSellerDTO.buyerId;
        this.sellerId = buyerSellerDTO.sellerId;
        this.autoFulfillmentIndicator = buyerSellerDTO.autoFulfillmentIndicator;
        this.autoReceiptsIndicator = buyerSellerDTO.autoReceiptsIndicator;
        this.contractId = (buyerSellerDTO.customerContract == null ? null : buyerSellerDTO.customerContract.id);
        this.minimumOrderValue = buyerSellerDTO.minimumOrderValue;
        this.maximumOrderValue = buyerSellerDTO.maximumOrderValue;
        this.customerAccountNumber = buyerSellerDTO.customerAccountNumber;
    }*/
}
