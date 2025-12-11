import {CustomerContractDTO} from '../../fulfillment/models/customer-contract-dto.model';
import {SellerLocation} from '../../fulfillment/models/seller-location.model';
import {SellerTypeOrderConfiguration} from '../../fulfillment/models/seller-type-order-configuration.model';
import {UserSellerAccount} from '../../fulfillment/models/user-seller-account.model';

export class BuyerSellerAccountDTO {
    public id: any;
    public buyerId: string;
    public sellerId: string;
    public sellerName: string;
    public sellerType: string;
    public sellerTypeDescription: string;
    public sellerTypeOrderConfiguration: SellerTypeOrderConfiguration;
    public organization: string;
    public organizationId: string;
    public autoFulfillmentIndicator: boolean;
    public autoReceiptsIndicator: boolean;
    public isExternalIndicator: boolean;
    public minimumOrderValue: number;
    public maximumOrderValue: number;
    public url: string;
    public login: string;
    public submissionFormType: string;
    public isPurchaseCardEligible: boolean;
    public smallBusinessIndicator: boolean;
    public womanOwnedSmallBusinessIndicator: boolean;
    public smallDisadvantagedBusinessIndicator: boolean;
    public hubzoneSmallBusinessIndicator: boolean;
    public veteranOwnedSmallBusinessIndicator: boolean;
    public serviceDisabledVeteranOwnedSmallBusinessIndicator: boolean;
    public economicallyDisadvantagedWomanOwnedSmallBusinessIndicator: boolean;
    public localContractIndicator: boolean;
    public customerAccountNumber: string;
    public locationId: string;
    public location: SellerLocation;
    public customerContract: CustomerContractDTO;
     public userSellerAccount: UserSellerAccount;

    // constructor();
    // constructor(obj: BuyerSellerAccountDTO);

    constructor(obj?: BuyerSellerAccountDTO) {
        this.id = obj && obj.id || null;
        this.buyerId = obj && obj.buyerId || null;
        this.sellerId = obj && obj.sellerId || null;
        this.sellerName = obj && obj.sellerName || null;
        this.sellerType = obj && obj.sellerType || null;
        this.sellerTypeOrderConfiguration = obj && obj.sellerTypeOrderConfiguration || new SellerTypeOrderConfiguration();
        this.sellerTypeDescription = obj && obj.sellerTypeDescription || null;
        this.organization = obj && obj.organization || null;
        this.organizationId = obj && obj.organizationId || null;
        this.autoFulfillmentIndicator = obj && obj.autoFulfillmentIndicator || false;
        this.autoReceiptsIndicator = obj && obj.autoReceiptsIndicator || true;
        this.isExternalIndicator = obj && obj.isExternalIndicator || false;
        this.minimumOrderValue = obj && obj.minimumOrderValue || null;
        this.maximumOrderValue = obj && obj.maximumOrderValue || null;
        this.url = obj && obj.url || null;
        this.login = obj && obj.login || null;
        this.submissionFormType = obj && obj.submissionFormType || null;

        this.isPurchaseCardEligible = obj && obj.isPurchaseCardEligible || false;
        this.smallBusinessIndicator = obj && obj.smallBusinessIndicator || false;
        this.womanOwnedSmallBusinessIndicator = obj && obj.womanOwnedSmallBusinessIndicator || false;
        this.smallDisadvantagedBusinessIndicator = obj && obj.smallDisadvantagedBusinessIndicator || false;
        this.hubzoneSmallBusinessIndicator = obj && obj.hubzoneSmallBusinessIndicator || false;
        this.veteranOwnedSmallBusinessIndicator = obj && obj.veteranOwnedSmallBusinessIndicator || false;
        this.serviceDisabledVeteranOwnedSmallBusinessIndicator = obj && obj.serviceDisabledVeteranOwnedSmallBusinessIndicator || false;
        this.economicallyDisadvantagedWomanOwnedSmallBusinessIndicator = obj && obj.economicallyDisadvantagedWomanOwnedSmallBusinessIndicator || false;
        this.localContractIndicator = obj && obj.localContractIndicator || false;
        this.customerAccountNumber = obj && obj.customerAccountNumber || null;
        this.locationId = obj && obj.locationId || null;
        this.location = obj && obj.location || null;
        if (obj && obj.customerContract) {
            this.customerContract = new CustomerContractDTO(obj.customerContract);
        } else {
            this.customerContract = null;
        }
       this.userSellerAccount = obj && obj.userSellerAccount || new UserSellerAccount();
    }
}
