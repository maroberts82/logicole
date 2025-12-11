package logicole.common.datamodels.sale.seller;

public class BuyerSellerAccountSaveAttemptResponse {
    public boolean okToSave;
    public CustomerContractDTO customerContract;
    public Seller sellerDetails;
    public BuyerSellerAccountSaveAttemptResponse() {}
    public BuyerSellerAccountSaveAttemptResponse(boolean okToSave, String errorResponse, CustomerContractDTO customerContract, Seller sellerDetails) {
        this.okToSave = okToSave;
        this.customerContract = customerContract;
        this.sellerDetails = sellerDetails;
    }
}
