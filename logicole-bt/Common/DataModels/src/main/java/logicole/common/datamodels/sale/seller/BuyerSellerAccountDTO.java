package logicole.common.datamodels.sale.seller;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.general.Contact;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BuyerSellerAccountDTO {
    public String id;
    public String buyerId;
    public String sellerId;
    public String sellerName;
    public String sellerType;
    public String sellerTypeDescription;
    public String organization;
    public String organizationId;
    public boolean autoFulfillmentIndicator;
    public boolean autoReceiptsIndicator;
    public boolean isExternalIndicator;
    public MonetaryValue minimumOrderValue;
    public MonetaryValue maximumOrderValue;
    public boolean economicallyDisadvantagedWomanOwnedSmallBusinessIndicator;
    public boolean isPurchaseCardEligible;
    public boolean smallBusinessIndicator;
    public boolean womanOwnedSmallBusinessIndicator;
    public boolean smallDisadvantagedBusinessIndicator;
    public boolean hubzoneSmallBusinessIndicator;
    public boolean veteranOwnedSmallBusinessIndicator;
    public boolean serviceDisabledVeteranOwnedSmallBusinessIndicator;
    public String customerAccountNumber;
    public CustomerContractDTO customerContract;
    public String locationId;
    public SellerLocation location;
    public List<Contact> contact = new ArrayList<>();
    public String url;
    public String login;
    public String submissionFormType;
    public SellerTypeOrderConfiguration sellerTypeOrderConfiguration;
    public UserSellerAccount userSellerAccount;
    public boolean reviewSubmittedOrders;

    public BuyerSellerAccountDTO() {}
    public BuyerSellerAccountDTO(String id, BuyerSellerAccount buyerSellerAccount, Seller seller, CustomerContract customerContract,
                                 String sellerTypeDescription, SellerTypeOrderConfiguration sellerTypeOrderConfiguration) {
        this.buyerId = buyerSellerAccount.buyerId;
        this.id = id;
        this.autoFulfillmentIndicator = buyerSellerAccount.autoFulfillmentIndicator;
        this.autoReceiptsIndicator = buyerSellerAccount.autoReceiptsIndicator;
        this.isExternalIndicator = seller.isExternal;
        this.economicallyDisadvantagedWomanOwnedSmallBusinessIndicator = seller.isEconomicallyDisadvantagedWomanOwnedSmallBusiness;
        this.isPurchaseCardEligible = seller.isPurchaseCardEligible;
        this.smallBusinessIndicator = seller.isSmallBusiness;
        this.womanOwnedSmallBusinessIndicator = seller.isWomanOwnedSmallBusiness;
        this.smallDisadvantagedBusinessIndicator = seller.isSmallDisadvantagedBusiness;
        this.hubzoneSmallBusinessIndicator = seller.isHubzoneSmallBusiness;
        this.veteranOwnedSmallBusinessIndicator = seller.isVeteranOwnedSmallBusiness;
        this.serviceDisabledVeteranOwnedSmallBusinessIndicator = seller.isServiceDisabledVeteranOwnedSmallBusiness;
        this.sellerId = seller.getId();
        this.sellerName = seller.sellerName;
        this.sellerType = seller.sellerTypeRef.sellerType;
        this.sellerTypeDescription = sellerTypeDescription;
        this.minimumOrderValue = ((buyerSellerAccount.minimumOrderValue != null) ? buyerSellerAccount.minimumOrderValue : seller.minimumOrderValue);
        this.maximumOrderValue = ((buyerSellerAccount.maximumOrderValue != null) ? buyerSellerAccount.maximumOrderValue : seller.maximumOrderValue);
        this.customerAccountNumber = buyerSellerAccount.customerAccountNumber;
        this.customerContract = (customerContract == null ? null : new CustomerContractDTO(customerContract));
        this.locationId = buyerSellerAccount.locationId;
        this.url = buyerSellerAccount.url;
        this.login = buyerSellerAccount.login;
        this.submissionFormType = buyerSellerAccount.submissionFormType;
        if (this.locationId != null && seller.locations.size() > 0) {
            List<SellerLocation> found = seller.locations.stream().filter(location -> location.getId().equals(this.locationId)).collect(Collectors.toList());
            if (found.size() > 0) {
                this.location = found.get(0);
            }
        }
        this.sellerTypeOrderConfiguration = sellerTypeOrderConfiguration;
        //this.userSellerAccount = userSellerAccount;
        this.reviewSubmittedOrders = seller.reviewSubmittedOrders;
    }
}
