package logicole.common.datamodels.sale.seller;


import logicole.common.general.util.string.StringUtil;

public class SellerDTO {
    public Seller seller;
    public String sellerTypeDescription;

    public String sellerQualifiers;
    public SellerDTO() {}
    public SellerDTO(Seller seller, String sellerTypeDescription) {
        this.seller = seller;
        this.sellerTypeDescription = sellerTypeDescription;
        this.sellerQualifiers = setQualifiers(this.seller);
    }

    private String setQualifiers(Seller seller) {
      /*  String value = seller.externalIndicator.equals("Y") ? "External" : "Internal";
        if (!StringUtil.isEmptyOrNull(seller.purchaseCardIndicator) &&
                seller.purchaseCardIndicator.equals("Y")) {
            value += " - Accepts Purchase Card";
        }
        if (!StringUtil.isEmptyOrNull(seller.minorityOwnedIndicator) &&
                seller.minorityOwnedIndicator.equals("Y")) {
            value += " - Minority-owned";
        }
        if (!StringUtil.isEmptyOrNull(seller.smallBusinessIndicator) &&
                seller.smallBusinessIndicator.equals("Y")) {
            value +=  " - Small Business";
        }
        if (!StringUtil.isEmptyOrNull(seller.womanOwnedIndicator) &&
                seller.womanOwnedIndicator.equals("Y")) {
            value += " - Woman-owned";
        }
        if (!StringUtil.isEmptyOrNull(seller.localContractIndicator) &&
                seller.localContractIndicator.equals("Y")) {
            value +=  " - Accepts local contracts";
        }
        return value;*/
        return "";
    }


}
