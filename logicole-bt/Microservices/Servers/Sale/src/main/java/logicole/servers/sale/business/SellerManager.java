package logicole.servers.sale.business;

import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.sale.fulfillment.Fulfillment;
import logicole.common.datamodels.sale.seller.*;
import logicole.common.general.exception.VerificationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.sale.dao.*;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class SellerManager extends BaseManager {

    @Inject
    private SellerDao sellerDao;
    @Inject
    private SellerLocationDao sellerLocationDao;
    @Inject
    private SellerTypeDao sellerTypeDao;
    @Inject
    private BuyerSellerAccountDao buyerSellerAccountDao;
    @Inject
    private CustomerContractDao customerContractDao;
    @Inject
    private SellerCallNumberDao sellerCallNumberDao;
    @Inject
    private CallNumRangeDao callNumRangeDao;
    @Inject
    private SellerTypeOrderConfigurationDao sellerTypeOrderConfigurationDao;
    @Inject
    private OrganizationSellerAccountNumberDao organizationSellerAccountNumberDao;
    @Inject
    private UserSellerAccountDao userSellerAccountDao;

    public List<Seller> getAllSellers() {
        return sellerDao.findAll();
    }

    public List<Seller> getSellersForNewAccount(String buyerId) {
        List<Seller> sellerList = sellerDao.findAll();
        List<BuyerSellerAccount> bsList = buyerSellerAccountDao.findListByBuyerId(buyerId);

        List<Seller> filteredList = sellerList.stream()
                .filter(seller -> bsList.stream()
                        .noneMatch(  (bs -> bs.buyerId.equals(buyerId) && bs.sellerId.equals(seller._id.toString()) )))
                .collect(Collectors.toList());

        return  filteredList;
    }

    public List<Seller> getSellerList(boolean externalIndicator) {
        List<Seller> sellerlist = sellerDao.getSellerList(externalIndicator);
        return sellerlist;
    }

    public List<Seller> getSellerListByType(String sellerType) {
        return sellerDao.getSellerByType(sellerType);
    }

    public List<Seller> getSellerListByTypes(List<String> sellerTypes) {
        return sellerDao.getSellerByTypes(sellerTypes);
    }

    public Seller getSellerById(String sellerId) {
        Seller seller = sellerDao.findById(sellerId);
        List<SellerType> sellerTypeList = sellerTypeDao.getSellerTypeList();
        Map<String, String> sellerTypeMap = new HashMap<>();
        for (SellerType sellerType : sellerTypeList) {
            sellerTypeMap.putIfAbsent(sellerType.sellerType, sellerType.sellerTypeDescription);
        }
        if (seller != null && seller.sellerTypeRef != null) {
            seller.sellerTypeOrderConfiguration = getSellerTypeOrderConfiguration(seller.sellerTypeRef.sellerType);
            var sellerType = sellerTypeDao.getSellerTypeByType(seller.sellerTypeRef.sellerType);
            if (sellerType != null)
                seller.sellerTypeRef = sellerType.getRef();
            seller.locations = getSellerLocationsBySellerId(sellerId);
        }
        return seller;
    }

    public List<SellerLocation> saveSellerLocation(SellerLocation location) {
        sellerLocationDao.save(location);
        return sellerLocationDao.getSellerLocationsBySellerId(location.sellerRef.id);
    }

    public List<SellerLocation> getSellerLocationsBySellerId(String sellerId) {
        return sellerLocationDao.getSellerLocationsBySellerId(sellerId);
    }

    public List<SellerLocation> deleteSellerLocation(String locationId) {
        SellerLocation sellerLocation = sellerLocationDao.findById(locationId);
        sellerLocationDao.delete(sellerLocation);
        return sellerLocationDao.getSellerLocationsBySellerId(sellerLocation.sellerRef.id);
    }

    public Seller getSellerByName(String sellerName) {
        return sellerDao.getSellerByName(sellerName);
    }

    public Seller saveSeller(Seller seller) {
        if (verifyRoutingIdentifier(seller)) {
            seller = sellerDao.save(seller);
        } else {
            throw new VerificationException("Routing Identifier Code already in use. Please enter a unique code. ");
        }
        if(Objects.nonNull(seller) && Objects.nonNull(seller.sellerTypeRef)){
            seller.sellerTypeOrderConfiguration = getSellerTypeOrderConfiguration(seller.sellerTypeRef.sellerType);
        }
        return seller;
    }

    public Boolean verifyRoutingIdentifier(Seller seller) {
        Boolean isRicGood = true;
        if (Objects.nonNull(seller.routingIdentifierCode)) {
            Seller sellerWithRIC = sellerDao.getSellerByRoutingIdentifier(seller.routingIdentifierCode);
            if (Objects.nonNull(sellerWithRIC)) {
                if (Objects.nonNull(seller._id)) {
                    if (!seller._id.equals(sellerWithRIC._id)) {
                        isRicGood = false; // Seller with that RIC already exists
                    }
                } else {
                    isRicGood = false; // Seller with that RIC already exists
                }
            }
        }
        return isRicGood;
    }

    public Seller deleteSeller(String sellerId) {
        Seller sellerToDelete = sellerDao.findById(sellerId);
        sellerToDelete.set_isDeleted(true);
        return sellerDao.update(sellerToDelete);
    }

    public String getSellerIdByName(String name) {
        return sellerDao.getSellerIdByName(name);
    }

    public Seller getSellerForOrganizationIdentifier(String organizationId) {
        Seller seller = sellerDao.getSellerForOrganizationIdentifier(organizationId);
        if(Objects.nonNull(seller) && Objects.nonNull(seller.sellerTypeRef)){
            seller.sellerTypeOrderConfiguration = getSellerTypeOrderConfiguration(seller.sellerTypeRef.sellerType);
        }
        return seller;
    }

    public List<Fulfillment> acceptOrder(OrderDTO order) {
        //TODO: Need to add code to store Incoming Orders.
        List<Fulfillment> fulfillmentList = new ArrayList<>();
        return fulfillmentList;
    }

    public List<Seller> getInternalSellerList() {
        List<Seller> sellerlist = sellerDao.getInternalSellerList();
        return (List<Seller>) sellerlist;
    }

    public SellerCallNumber getCallNumber(String managedByOrgNodeId, String sellerId){
        return sellerCallNumberDao.getCallNumber(managedByOrgNodeId, sellerId);
    }

    public void updateCallNumber(SellerCallNumber updatedCallNumber){
        sellerCallNumberDao.update(updatedCallNumber);
    }


    public List<CustomerContract> getCustomerContractList() {
        return (List<CustomerContract>) customerContractDao.getCustomerContractList();
    }

    public CustomerContract getCustomerContractById(String customerContractId) {
        return customerContractDao.findById(customerContractId);
    }

    public List<CustomerContract> getCustomerContractListByOrderingCustomerId(String orderingCustomerId) {
        return (List<CustomerContract>) customerContractDao.findByOrderingCustomerId(orderingCustomerId);
    }

    public List<CustomerContract> getCustomerContractListByCustomer(String customerOrganization, String orderingCustomerId) {
        return (List<CustomerContract>) customerContractDao.findByCustomer(customerOrganization, orderingCustomerId);
    }

    public List<CustomerContract> getCustomerContractListForPrimeVendorSeller(String sellerId, String customer, String orderingCustomer) {
        List<CustomerContract> contractList = new ArrayList<>();
        Seller seller = sellerDao.getSellerByPrimeVendorCode(sellerId);
        if (seller != null && seller.sellerTypeRef.sellerType.equals("DPV")) {
            contractList = (List<CustomerContract>) customerContractDao.findListForPrimeVendorSeller(seller.primeVendorCd, customer, orderingCustomer);
        }
        return contractList;
    }

    public BuyerSellerAccount getBuyerSellerAccountById(String buyerSellerAccountId) {
        return buyerSellerAccountDao.findById(buyerSellerAccountId);
    }

    public List<BuyerSellerAccountDTO> getBuyerSellerAccountListByBuyerId(String buyerId) {
        List<BuyerSellerAccount> buyerAccountlist = buyerSellerAccountDao.findListByBuyerId(buyerId);
        Map<String, String> sellerTypeMap = getSellerTypeMap();
        List<BuyerSellerAccountDTO> buyerAccountDTOs = new ArrayList<>();
        for (BuyerSellerAccount buyerAccount : buyerAccountlist) {
            if (buyerAccount.sellerId != null) {
                Seller seller = sellerDao.findById(buyerAccount.sellerId);
                if (seller != null) {
                    buyerAccountDTOs.add(createBuyerSellerAccountDTO(buyerAccount, sellerTypeMap.get(seller.sellerTypeRef.sellerType)));
                }
            }
        }
        return buyerAccountDTOs;
    }

    public List<BuyerSellerAccountDTO> getBuyerSellerAccountListBySellerId(String sellerId) {
        List<BuyerSellerAccount> buyerAccountlist = buyerSellerAccountDao.findListBySellerId(sellerId);
        Seller seller = sellerDao.findById(sellerId);
        Map<String, String> sellerTypeMap = getSellerTypeMap();
        List<BuyerSellerAccountDTO> buyerAccountDTOs = new ArrayList<>();
        if (seller != null) {
            for (BuyerSellerAccount buyerAccount : buyerAccountlist) {
                buyerAccountDTOs.add(createBuyerSellerAccountDTO(buyerAccount, sellerTypeMap.get(seller.sellerTypeRef.sellerType)));
            }
        }
        return buyerAccountDTOs;
    }

    public BuyerSellerAccountDTO saveBuyerSellerAccount(BuyerSellerAccountDTO buyerSellerAccount) {
        BuyerSellerAccount buySellAccount = new BuyerSellerAccount();
        buySellAccount.setId(buyerSellerAccount.id);
        buySellAccount.buyerId = buyerSellerAccount.buyerId;
        buySellAccount.sellerId = buyerSellerAccount.sellerId;
        buySellAccount.autoFulfillmentIndicator = buyerSellerAccount.autoFulfillmentIndicator;
        buySellAccount.minimumOrderValue = buyerSellerAccount.minimumOrderValue;
        buySellAccount.maximumOrderValue = buyerSellerAccount.maximumOrderValue;
        buySellAccount.url = buyerSellerAccount.url;
        buySellAccount.login = buyerSellerAccount.login;
        buySellAccount.submissionFormType = buyerSellerAccount.submissionFormType;

        buySellAccount.autoReceiptsIndicator = buyerSellerAccount.autoReceiptsIndicator;
        buySellAccount.locationId = buyerSellerAccount.locationId;
        buySellAccount.customerAccountNumber = buyerSellerAccount.customerAccountNumber;
        BuyerSellerAccount saved = buyerSellerAccountDao.save(buySellAccount);
        return createBuyerSellerAccountDTO(saved, buyerSellerAccount.sellerTypeDescription);

    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "BuyerRef":
                BuyerRef buyerRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), BuyerRef.class);
                sellerCallNumberDao.updateBuyerRef(buyerRef);
                userSellerAccountDao.updateBuyerRef(buyerRef);
                break;
            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                organizationSellerAccountNumberDao.updateOrganizationRef(organizationRef);
                sellerCallNumberDao.updateBuyerOrganizationRef(organizationRef);
                userSellerAccountDao.updateBuyerOrganizationRef(organizationRef);
            case "SellerRef":
                SellerRef sellerRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), SellerRef.class);
                // sellerDao.updateSellerRefs(sellerRef);
                sellerLocationDao.updateSellerRefs(sellerRef);
                userSellerAccountDao.updateSellerRef(sellerRef);
                organizationSellerAccountNumberDao.updateSellerRef(sellerRef);
                sellerCallNumberDao.updateSellerRef(sellerRef);
                break;
            default:
                break;
        }
    }

    public List<BuyerSellerAccountDTO> deleteBuyerSellerAccount(BuyerSellerAccountDTO buyerSellerAccount) {
        buyerSellerAccountDao.deleteById(buyerSellerAccount.id);
        return getBuyerSellerAccountListByBuyerId(buyerSellerAccount.buyerId);
    }

    public String getAndAdvanceNextCallNumberForCustomerContract(String contractId) {
        String returnCallNumber = "";
        CustomerContract contract = customerContractDao.findById(contractId);
        if (contract != null) {
            CallNumRange callNumRange = callNumRangeDao.findByCallNumber(contract.lastCallNum);
            if (callNumRange != null) {
                CallNumRange nextCallNumRange = callNumRangeDao.findBySequenceNumber(callNumRange.sequenceNumber + 1);
                if (nextCallNumRange != null) {
                    contract.lastCallNum = nextCallNumRange.callNumber;
                    customerContractDao.update(contract);
                    returnCallNumber = contract.lastCallNum;
                }
            }
        }
        return returnCallNumber;
    }

    private BuyerSellerAccountDTO createBuyerSellerAccountDTO(BuyerSellerAccount buySellAccount, String sellerTypeDescription) {
        Seller seller = sellerDao.findById(buySellAccount.sellerId);
        seller.setId(buySellAccount.sellerId);
        seller.locations = getSellerLocationsBySellerId(buySellAccount.sellerId);
        CustomerContract cContract = null;
        SellerTypeOrderConfiguration sellerTypeOrderConfiguration = getSellerTypeOrderConfiguration(seller.sellerTypeRef.sellerType);
        if (buySellAccount.contractId != null) {
            cContract = customerContractDao.findById(buySellAccount.contractId);
            cContract.setId(buySellAccount.contractId);
        }
        return new BuyerSellerAccountDTO(((BuyerSellerAccount) buySellAccount).getId(), buySellAccount,
                seller,
                cContract,
                sellerTypeDescription,
                sellerTypeOrderConfiguration);
    }

    private Map<String, String> getSellerTypeMap() {
        List<SellerType> sellerTypeList = sellerTypeDao.getSellerTypeList();
        Map<String, String> sellerTypeMap = new HashMap<>();
        for (SellerType sellerType : sellerTypeList) {
            sellerTypeMap.putIfAbsent(sellerType.sellerType, sellerType.sellerTypeDescription);
        }
        return sellerTypeMap;
    }

    public BuyerSellerAccount getBuyerSellerAccount(String buyerId, String sellerId) {
        return buyerSellerAccountDao.getBuyerSellerAccount(buyerId, sellerId);
    }

    public List<SellerType> getSellerTypes() {
        return sellerTypeDao.getSellerTypeList();
    }

    public SellerType getSellerTypeByType(String type) {
        return sellerTypeDao.getSellerTypeByType(type);
    }

    public SellerTypeOrderConfiguration getSellerTypeOrderConfiguration(String type) {
        SellerTypeOrderConfiguration sellerTypeOrderConfiguration = sellerTypeOrderConfigurationDao.getSellerTypeOrderConfiguration(type);
        if (sellerTypeOrderConfiguration == null) {
            sellerTypeOrderConfiguration = new SellerTypeOrderConfiguration();
        }
        return sellerTypeOrderConfiguration;
    }

    public CustomerContractDTO getCurrentCustomerContract(String custDodaac, String orderingCustId, String sosCd, String contractPriorityCd) {
        CustomerContract customerContract = customerContractDao.getCurrentCustomerContract(custDodaac, orderingCustId, sosCd, contractPriorityCd);
        return new CustomerContractDTO(customerContract);
    }

    public SellerCallNumber saveSellerCallNumber(SellerCallNumber sellerCallNumber){
        sellerCallNumber = sellerCallNumberDao.save(sellerCallNumber);
        return sellerCallNumber;
    }

    public OrganizationSellerAccountNumber getOrganizationSellerAccountNumber(String managedByOrgNodeId, String sellerId) {
        return organizationSellerAccountNumberDao.getOrganizationSellerAccountNumber(managedByOrgNodeId, sellerId);
    }

    public OrganizationSellerAccountNumber saveOrganizationSellerAccountNumber(OrganizationSellerAccountNumber organizationSellerAccountNumber){
        Seller seller = sellerDao.findById(organizationSellerAccountNumber.sellerRef.id);
        if (Objects.nonNull(seller)){
            organizationSellerAccountNumber.sellerRef = seller.getRef();
        }
        return organizationSellerAccountNumberDao.save(organizationSellerAccountNumber);
    }

    public SellerLocation getSellerLocationById (String id) {
        return sellerLocationDao.findById(id);
    }
    public UserSellerAccount getUserSellerAccountById(String id) {
        return userSellerAccountDao.findById(id);
    }

    public UserSellerAccount getUserSellerAccountNumber(String buyerId, String sellerId) {
        return userSellerAccountDao.getUserSellerAccountNumber(getCurrentUser().pkiDn, buyerId, sellerId);
    }

    public UserSellerAccount saveUserSellerAccount(UserSellerAccount userSellerAccount) {
        userSellerAccount.sellerRef = sellerDao.findById(userSellerAccount.sellerRef.id).getRef();
        userSellerAccount.userRef = getCurrentUser();
        return userSellerAccountDao.save(userSellerAccount);
    }
}
