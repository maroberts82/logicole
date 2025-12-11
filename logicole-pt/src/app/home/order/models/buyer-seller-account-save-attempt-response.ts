import {CustomerContractDTO} from '../../fulfillment/models/customer-contract-dto.model';
import {Seller} from '@lc-seller-models';
export class BuyerSellerAccountSaveAttemptResponse {
    public okToSave: boolean;
    public customerContract: CustomerContractDTO;
    public sellerDetails: Seller;

    constructor(obj?: BuyerSellerAccountSaveAttemptResponse) {
        this.okToSave = obj && obj.okToSave || false;
        if (obj && obj.customerContract) {
            this.customerContract = new CustomerContractDTO(obj.customerContract);
        } else {
            this.customerContract = null;
        }
      this.sellerDetails = obj && obj.sellerDetails || null;

    }

}
