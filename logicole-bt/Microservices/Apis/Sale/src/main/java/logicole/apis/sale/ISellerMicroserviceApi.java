package logicole.apis.sale;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.sale.fulfillment.Fulfillment;
import logicole.common.datamodels.sale.seller.*;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/seller")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ISellerMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getAllSellers")
    List<Seller> getAllSellers();

    @GET
    @Path("/getSellersForNewAccount")
    List<Seller> getSellersForNewAccount(@QueryParam("buyerId") String buyerId);

    @GET
    @Path("/getSellerList")
     List<Seller> getSellerList(@QueryParam("externalIndicator") boolean externalIndicator);

    @GET
    @Path("/getSellerListByType")
    List<Seller> getSellerListByType(@QueryParam("sellerType") String sellerType);

    @POST
    @Path("/getSellerListByTypes")
    List<Seller> getSellerListByTypes(List<String> sellerTypes);

    @GET
    @Path("/getSellerById")
    Seller getSellerById(@QueryParam("sellerId") String sellerId);

    @GET
    @Path("/getSellerLocationsBySellerId")
    List<SellerLocation> getSellerLocationsBySellerId(@QueryParam("sellerId") String sellerId);

    @POST
    @Path("/saveSellerLocation")
    List<SellerLocation> saveSellerLocation(SellerLocation location);

    @GET
    @Path("/deleteSellerLocation")
    List<SellerLocation> deleteSellerLocation(@QueryParam("sellerId") String sellerId);

    @GET
    @Path("/getSellerByName")
    Seller getSellerByName(@QueryParam("sellerName") String sellerName);

    @POST
    @Path("/saveSeller")
    Seller saveSeller(Seller seller);

    @GET
    @Path("/deleteSeller")
    Seller deleteSeller(@QueryParam("sellerId") String sellerId);

    @GET
    @Path("/getSellerIdByName")
    String getSellerIdByName(@QueryParam("name") String name);

    @GET
    @Path("/getSellerForOrganizationIdentifier")
    Seller getSellerForOrganizationIdentifier(@QueryParam("organizationId") String organizationId);

    @POST
    @Path("/acceptOrder")
    List<Fulfillment> acceptOrder(OrderDTO order);

    @GET
    @Path("/getInternalSellerList")
    List<Seller> getInternalSellerList();

    @GET
    @Path("/getCallNumber")
    SellerCallNumber getCallNumber(@QueryParam("managedByOrgNodeId") String managedByOrgNodeId, @QueryParam("sellerId") String sellerId);

    @POST
    @Path("/updateCallNumber")
    void updateCallNumber(SellerCallNumber updatedCallNumber);

    @GET
    @Path("/getCustomerContractList")
    List<CustomerContract> getCustomerContractList();

    @GET
    @Path("/getCustomerContractById")
    CustomerContract getCustomerContractById(@QueryParam("Id") String customerContractId);

    @GET
    @Path("/getCustomerContractListByOrderingCustomerId")
    List<CustomerContract> getCustomerContractListByOrderingCustomerId(@QueryParam("Id") String orderingCustomerId);

    @GET
    @Path("/getCustomerContractListByCustomer")
    List<CustomerContract> getCustomerContractListByCustomer(@QueryParam("CustomerOrganization") String customerOrganization, @QueryParam("OrderingCustomerId") String orderingCustomerId);

    @GET
    @Path("/getBuyerSellerAccountById")
    BuyerSellerAccount getBuyerSellerAccountById(@QueryParam("Id") String buyerSellerAccountId);

    @GET
    @Path("/getBuyerSellerAccountListByBuyerId")
    List<BuyerSellerAccountDTO> getBuyerSellerAccountListByBuyerId(@QueryParam("Id") String buyerId);

    @GET
    @Path("/getBuyerSellerAccountListBySellerId")
    List<BuyerSellerAccountDTO> getBuyerSellerAccountListBySellerId(@QueryParam("Id") String sellerId);

    @POST
    @Path("/saveBuyerSellerAccount")
    BuyerSellerAccountDTO saveBuyerSellerAccount(BuyerSellerAccountDTO buyerSellerAccount);

    @POST
    @Path("/deleteBuyerSellerAccount")
    List<BuyerSellerAccountDTO> deleteBuyerSellerAccount(BuyerSellerAccountDTO buyerSellerAccount);

    @GET
    @Path("/getCustomerContractListForPrimeVendorSeller")
    List<CustomerContract> getCustomerContractListForPrimeVendorSeller(@QueryParam("sellerId") String sellerId, @QueryParam("customer") String customer, @QueryParam("orderingCustomer") String orderingCustomer);

    @GET
    @Path("/getAndAdvanceNextCallNumberForCustomerContract")
    @Produces(MediaType.TEXT_PLAIN)
    String getAndAdvanceNextCallNumberForCustomerContract(@QueryParam("contractId") String contractId);

    @GET
    @Path("/getBuyerSellerAccount")
    BuyerSellerAccount getBuyerSellerAccountBySellerAndBuyerId(@QueryParam("buyerId") String buyerId, @QueryParam("sellerId")  String sellerId);

    @GET
    @Path("/getSellerTypes")
    List<SellerType> getSellerTypes();

    @GET
    @Path("/getSellerTypeByType")
    SellerType getSellerTypeByType(@QueryParam("type")  String type);

    @GET
    @Path("/getSellerTypeOrderConfiguration")
    SellerTypeOrderConfiguration getSellerTypeOrderConfiguration(@QueryParam("type")  String type);

    @GET
    @Path("/getCurrentCustomerContract")
    CustomerContractDTO getCurrentCustomerContract(@QueryParam("custDodaac") String custDodaac, @QueryParam("orderingCustId") String orderingCustId, @QueryParam("sosCd") String sosCd, @QueryParam("contractPriorityCd") String contractPriorityCd);

    @POST
    @Path("/saveSellerCallNumber")
    SellerCallNumber saveSellerCallNumber(SellerCallNumber sellerCallNumber);

    @GET
    @Path("/getOrganizationSellerAccountNumber")
    OrganizationSellerAccountNumber getOrganizationSellerAccountNumber(@QueryParam("managedByOrgNodeId") String managedByOrgNodeId, @QueryParam("sellerId")  String sellerId);

    @POST
    @Path("/saveOrganizationSellerAccountNumber")
    OrganizationSellerAccountNumber saveOrganizationSellerAccountNumber(OrganizationSellerAccountNumber organizationSellerAccountNumber);


    @GET
    @Path ("/getSellerLocationById")
    SellerLocation getSellerLocationById (@QueryParam("id") String id);

    @GET
    @Path("/getUserSellerAccountById")
    UserSellerAccount getUserSellerAccountById(@QueryParam("id") String id);

    @GET
    @Path("/getUserSellerAccountNumber")
    UserSellerAccount getUserSellerAccountNumber(@QueryParam("buyerId") String buyerId, @QueryParam("sellerId") String sellerId);

    @POST
    @Path("/saveUserSellerAccount")
    UserSellerAccount saveUserSellerAccount(UserSellerAccount userSellerAccount);
}
