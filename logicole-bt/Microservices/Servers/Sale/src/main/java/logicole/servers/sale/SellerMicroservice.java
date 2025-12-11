package logicole.servers.sale;


import logicole.apis.sale.ISellerMicroserviceApi;
import logicole.common.datamodels.VersionInformation;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.sale.fulfillment.Fulfillment;
import logicole.common.datamodels.sale.seller.*;
import logicole.common.servers.servers.Microservice;
import logicole.servers.sale.business.SellerManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;


@ApplicationScoped
public class SellerMicroservice extends Microservice implements ISellerMicroserviceApi {

    @Inject
    private SellerManager sellerManager;

    public SellerMicroservice() {
        super("Sale Seller");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = sellerManager;
    }

    @Override
    public VersionInformation getVersionInformation() {
        return null;
    }

    @Override
    public List<Seller> getAllSellers() {
        return sellerManager.getAllSellers();
    }

    @Override
    public List<Seller> getSellersForNewAccount(String buyerId) {
        return sellerManager.getSellersForNewAccount(buyerId);
    }

    @Override
    public List<Seller> getSellerList(boolean externalIndicator) {
        return sellerManager.getSellerList(externalIndicator);
    }

    @Override
    public List<Seller> getSellerListByType(String sellerType) {
        return sellerManager.getSellerListByType(sellerType);
    }

    @Override
    public List<Seller> getSellerListByTypes(List<String> sellerTypes) {
        return sellerManager.getSellerListByTypes(sellerTypes);
    }

    @Override
    public Seller getSellerById(String sellerId) {
        return sellerManager.getSellerById(sellerId);
    }

    @Override
    public List<SellerLocation> saveSellerLocation(SellerLocation location) {
        return sellerManager.saveSellerLocation(location);
    }

    @Override
    public List<SellerLocation> getSellerLocationsBySellerId(String sellerId) {
        return sellerManager.getSellerLocationsBySellerId(sellerId);
    }

    @Override
    public List<SellerLocation> deleteSellerLocation(String sellerId) {
        return sellerManager.deleteSellerLocation(sellerId);
    }

    @Override
    public Seller getSellerByName(String sellerName) {
        return sellerManager.getSellerByName(sellerName);
    }

    @Override
    public Seller saveSeller(Seller seller) {
        return sellerManager.saveSeller(seller);
    }

    @Override
    public Seller deleteSeller(String sellerId) {
        return sellerManager.deleteSeller(sellerId);
    }

    @Override
    public String getSellerIdByName(String name) {
        return sellerManager.getSellerIdByName(name);
    }

    @Override
    public Seller getSellerForOrganizationIdentifier(String organizationId) {
        return sellerManager.getSellerForOrganizationIdentifier(organizationId);
    }

    @Override
    public List<Fulfillment> acceptOrder(OrderDTO order) {
        return sellerManager.acceptOrder(order);
    }

    @Override
    public List<Seller> getInternalSellerList() {
        return sellerManager.getInternalSellerList();
    }

    @Override
    public SellerCallNumber getCallNumber(String managedByOrgNodeId, String sellerId) {
        return sellerManager.getCallNumber(managedByOrgNodeId, sellerId);
    }

    @Override
    public void updateCallNumber(SellerCallNumber updatedCallNumber) {
        sellerManager.updateCallNumber(updatedCallNumber);
    }

    @Override
    public List<CustomerContract> getCustomerContractList() {
        return sellerManager.getCustomerContractList();
    }

    @Override
    public CustomerContract getCustomerContractById(String customerContractId) {
        return sellerManager.getCustomerContractById(customerContractId);
    }

    @Override
    public List<CustomerContract> getCustomerContractListByOrderingCustomerId(String orderingCustomerId) {
        return sellerManager.getCustomerContractListByOrderingCustomerId(orderingCustomerId);
    }

    @Override
    public List<CustomerContract> getCustomerContractListByCustomer(String customerOrganization, String orderingCustomerId) {
        return sellerManager.getCustomerContractListByCustomer(customerOrganization, orderingCustomerId);
    }

    @Override
    public BuyerSellerAccount getBuyerSellerAccountById(String buyerSellerAccountId) {
        return sellerManager.getBuyerSellerAccountById(buyerSellerAccountId);
    }

    @Override
    public List<BuyerSellerAccountDTO> getBuyerSellerAccountListByBuyerId(String buyerId) {
        return sellerManager.getBuyerSellerAccountListByBuyerId(buyerId);
    }

    @Override
    public List<BuyerSellerAccountDTO> getBuyerSellerAccountListBySellerId(String sellerId) {
        return sellerManager.getBuyerSellerAccountListBySellerId(sellerId);
    }

    @Override
    public BuyerSellerAccountDTO saveBuyerSellerAccount(BuyerSellerAccountDTO buyerSellerAccount) {
        return sellerManager.saveBuyerSellerAccount(buyerSellerAccount);
    }

    @Override
    public List<BuyerSellerAccountDTO> deleteBuyerSellerAccount(BuyerSellerAccountDTO buyerSellerAccount) {
        return sellerManager.deleteBuyerSellerAccount(buyerSellerAccount);
    }

    @Override
    public List<CustomerContract> getCustomerContractListForPrimeVendorSeller(String sellerId, String customer, String orderingCustomer) {
        return sellerManager.getCustomerContractListForPrimeVendorSeller(sellerId, customer, orderingCustomer);
    }

    @Override
    public String getAndAdvanceNextCallNumberForCustomerContract(String contractId) {
        return sellerManager.getAndAdvanceNextCallNumberForCustomerContract(contractId);
    }

    @Override
    public BuyerSellerAccount getBuyerSellerAccountBySellerAndBuyerId(String buyerId, String sellerId) {
        return sellerManager.getBuyerSellerAccount(buyerId, sellerId);
    }

    @Override
    public List<SellerType> getSellerTypes() {
        return sellerManager.getSellerTypes();
    }

    @Override
    public SellerType getSellerTypeByType(String type) {
        return sellerManager.getSellerTypeByType(type);
    }

    @Override
    public SellerTypeOrderConfiguration getSellerTypeOrderConfiguration(String type) {
        return sellerManager.getSellerTypeOrderConfiguration(type);
    }

    @Override
    public CustomerContractDTO getCurrentCustomerContract(String custDodaac, String orderingCustId, String sosCd, String contractPriorityCd) {
        return sellerManager.getCurrentCustomerContract(custDodaac, orderingCustId, sosCd, contractPriorityCd);
    }

    @Override
    public SellerCallNumber saveSellerCallNumber(SellerCallNumber sellerCallNumber) {
        return sellerManager.saveSellerCallNumber(sellerCallNumber);
    }

    @Override
    public OrganizationSellerAccountNumber getOrganizationSellerAccountNumber(String managedByOrgNodeId, String sellerId){
        return sellerManager.getOrganizationSellerAccountNumber(managedByOrgNodeId, sellerId);
    }

    @Override
    public OrganizationSellerAccountNumber saveOrganizationSellerAccountNumber(OrganizationSellerAccountNumber organizationSellerAccountNumber){
        return sellerManager.saveOrganizationSellerAccountNumber(organizationSellerAccountNumber);
    }

    @Override
    public SellerLocation getSellerLocationById(String id) {
        return sellerManager.getSellerLocationById(id);
    }

    @Override
    public UserSellerAccount getUserSellerAccountById(String id) {
        return sellerManager.getUserSellerAccountById(id);
    }

    @Override
    public UserSellerAccount getUserSellerAccountNumber(String buyerId, String sellerId) {
        return sellerManager.getUserSellerAccountNumber(buyerId, sellerId);
    }

    @Override
    public UserSellerAccount saveUserSellerAccount(UserSellerAccount userSellerAccount) {
        return sellerManager.saveUserSellerAccount(userSellerAccount);
    }
}
