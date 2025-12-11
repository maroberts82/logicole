package logicole.common.datamodels.inventory.Return;

import logicole.common.datamodels.sale.seller.SellerRef;

public class ReturnPrimeVendor {
    public SellerRef primeVendorRef = new SellerRef();
    public String creditAccount;
    public Float creditAmount;
    public String comments;
}
