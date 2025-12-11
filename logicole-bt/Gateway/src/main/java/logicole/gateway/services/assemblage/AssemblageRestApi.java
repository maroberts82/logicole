package logicole.gateway.services.assemblage;

import io.swagger.annotations.Api;
import logicole.common.datamodels.assemblage.Assemblage;
import logicole.common.datamodels.assemblage.AssemblageBusinessEvent;
import logicole.common.datamodels.assemblage.AssemblageBusinessEventInfo;
import logicole.common.datamodels.assemblage.AssemblageDashboardInfo;
import logicole.common.datamodels.assemblage.AssemblageFinanceData;
import logicole.common.datamodels.assemblage.AssemblageInfo;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.datamodels.finance.FundingNodeBalance;
import logicole.common.datamodels.finance.output.AuthorizedNode;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.inventory.InventoryRecord;
import logicole.common.datamodels.order.CatalogPurchase;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;

@Api(tags = {"Assemblage"})
@ApplicationScoped
@Path("/assemblage")
public class AssemblageRestApi extends ExternalRestApi<AssemblageService> {

    @GET
    @Path("/getCurrentUser")
    public CurrentUser getCurrentUser() {
        return service.getCurrentUser();
    }

    @GET
    @Path("/getCurrentUserOrgMilServiceId")
    @Produces(MediaType.TEXT_PLAIN)
    public String getCurrentUserOrgMilServiceId() {
        return service.getCurrentUserOrgMilServiceId();
    }

    @GET
    @Path("/getAssemblageById")
    public Assemblage getAssemblageById(@QueryParam("id") String id) {
        return service.getAssemblageById(id);
    }

    @GET
    @Path("/getAssemblageItemById")
    public AssemblageItem getAssemblageItemById(@QueryParam("id") String id) {
        return service.getAssemblageItemById(id);
    }

    @GET
    @Path("/getItemsByAssemblageId")
    public List<AssemblageItem> getItemsByAssemblageId(@QueryParam("id") String id) {
        return service.getItemsByAssemblageId(id);
    }

    @GET
    @Path("/getAssemblageTotalCost")
    public float getAssemblageTotalCost(@QueryParam("id") String id) {
        return service.getAssemblageTotalCost(id);
    }

    @GET
    @Path("/getAuthoritativeAssemblageByIdentifierAndIncrement")
    public List<AuthoritativeAssemblage> getAuthoritativeAssemblageByIdentifierAndIncrement(@QueryParam("identifier") String identifier, @QueryParam("increment") String increment) {
        return service.getAuthoritativeAssemblageByIdentifierAndIncrement(identifier, increment);
    }

    @GET
    @Path("/getAuthoritativeAssemblageProductsById")
    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsById(@QueryParam("id") String id) {
        return service.getAuthoritativeAssemblageProductsById(id);
    }

    @GET
    @Path("/getAuthoritativeAssemblageProductsByProductIdentifier")
    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsByProductIdentifier(@QueryParam("productIdentifier") String productIdentifier)
    {
        return service.getAuthoritativeAssemblageProductsByProductIdentifier(productIdentifier);
    }

    @GET
    @Path("/getAssemblages")
    public List<Assemblage> getAssemblages(@QueryParam("identifier") String identifier, @QueryParam("increment") String increment, @QueryParam("subAssemblage") String subAssemblage) {
        return service.getAssemblages(identifier, increment, subAssemblage);
    }

    @POST
    @Path("/getAssemblageSearchResults")
    public SearchResult<Assemblage> getAssemblageSearchResults(@QueryParam("scannerMode") boolean scannerMode, @QueryParam("customerId") String customerId, SearchInput searchInput) {
        return service.getAssemblageSearchResults(searchInput, scannerMode, customerId);
    }

    @GET
    @Path("/getAssemblageDashboardStats")
    public AssemblageDashboardInfo getAssemblageDashboardStats() {
        return service.getAssemblageDashboardStats();
    }

    @POST
    @Path("/getAuthoritativeAssemblageSearchResults")
    public SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageSearchResults(SearchInput searchInput) {
        return service.getAuthoritativeAssemblageSearchResults(searchInput);
    }

    @POST
    @Path("/getAuthoritativeAssemblageSearchResultsForAssemblageCreate")
    public SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageSearchResultsForAssemblageCreate(SearchInput searchInput) {
        return service.getAuthoritativeAssemblageSearchResultsForAssemblageCreate(searchInput);
    }

    @POST
    @Path("/getAssemblageFundSearchResults")
    public SearchResult<Assemblage> getAssemblageFundSearchResults(SearchInput searchInput) {
        return service.getAssemblageFundSearchResults(searchInput);
    }

    @POST
    @Path("/addAssemblage")
    public Assemblage addAssemblage(AssemblageInfo assemblageInfo){
        return service.addAssemblage(assemblageInfo);
    }

    @GET
    @Path("/getByEnterpriseProductIdOrDescription")
    public List<AssemblageItem> getByEnterpriseProductIdOrDescription(@QueryParam("id") String nodeId, @QueryParam("searchText") String searchText) {
        return service.getByEnterpriseProductIdOrDescription(nodeId, searchText);
    }

    @GET
    @Path("/getAncestryRecordsByCustomerItemIdentifierOrDescription")
    public List<AssemblageItem> getAncestryRecordsByCustomerItemIdentifierOrDescription(@QueryParam("id") String nodeId, @QueryParam("searchText") String searchText) {
        return service.getAncestryRecordsByCustomerItemIdentifierOrDescription(nodeId, searchText);
    }

    @POST
    @Path("/deleteAssemblageById")
    public void deleteAssemblageById(@QueryParam("assemblageId") String assemblageId) {
        service.deleteAssemblageById(assemblageId);
    }

    @POST
    @Path("/updateAssemblage")
    public Assemblage updateAssemblage(AssemblageInfo assemblageInfo) {
        return service.updateAssemblage(assemblageInfo);
    }

    @POST
    @Path("/updateAuthoritativeAssemblage")
    public AuthoritativeAssemblage updateAuthoritativeAssemblage(AssemblageInfo assemblageInfo) {
        return service.updateAuthoritativeAssemblage(assemblageInfo);
    }

    @POST
    @Path("/updateAssemblages")
    public void updateAssemblages(List<Assemblage> assemblagesToUpdate) {
        service.updateAssemblages(assemblagesToUpdate);
    }

    @POST
    @Path("/addAssemblageItem")
    public AssemblageItem addAssemblageItem(AssemblageItem assemblageItem) {
        return service.addAssemblageItem(assemblageItem);
    }

    @POST
    @Path("/updateAssemblageItem")
    public AssemblageItem updateAssemblageItem(AssemblageItem assemblageItem) {
        return service.updateAssemblageItem(assemblageItem);
    }

    @POST
    @Path("/saveEndItems")
    public void saveEndItems(List<AssemblageItem> assemblageItems) {
        service.saveEndItems(assemblageItems);
    }

    @GET
    @Path("/getCurrentEndItems")
    public List<AssemblageItem> getCurrentEndItems(@QueryParam("id") String id) {
        return service.getCurrentEndItems(id);
    }

    @POST
    @Path("/saveSupportItems")
    public void saveSupportItems(List<AssemblageItem> assemblageItems) {
        service.saveSupportItems(assemblageItems);
    }

    @GET
    @Path("/getCurrentSupportItems")
    public List<AssemblageItem> getCurrentSupportItems(@QueryParam("id") String id) {
        return service.getCurrentSupportItems(id);
    }

    @GET
    @Path("/getCustomersForCurrentUserSite")
    public List<BuyerRef> getCustomersForCurrentUserSite(@QueryParam("customerType") String customerType) {
        return service.getCustomersForCurrentUserSite(customerType);
    }

    @GET
    @Path("/getBuyerAuthorizedNodes")
    public List<AuthorizedNode> getBuyerAuthorizedNodes(@QueryParam("id") String buyerId) {
        return service.getBuyerAuthorizedNodes(buyerId);
    }

    @GET
    @Path("/getNewAuthoritativeAssemblageIndicatorDays")
    @Produces(MediaType.TEXT_PLAIN)
    public int getNewAuthoritativeAssemblageIndicatorDays() {
        return service.getNewAuthoritativeAssemblageIndicatorDays();
    }

    @GET
    @Path("/getItemCountByAssemblageId")
    @Produces(MediaType.TEXT_PLAIN)
    public String getItemCountByAssemblageId(@QueryParam("id") String id) {
        return service.getItemCountByAssemblageId(id);
    }

    @GET
    @Path("/getCriticalItemCountByAssemblageId")
    @Produces(MediaType.TEXT_PLAIN)
    public String getCriticalItemCountByAssemblageId(@QueryParam("id") String id) {
        return service.getCriticalItemCountByAssemblageId(id);
    }

    @POST
    @Path("/updateInventoryCycle")
    public void updateInventoryCycle(Assemblage assemblage) {
        service.updateInventoryCycle(assemblage);
    }

    @GET
    @Path("/getSubAssemblageCount")
    @Produces(MediaType.TEXT_PLAIN)
    public int getSubAssemblageCount(@QueryParam("identifier") String identifier, @QueryParam("increment") String increment, @QueryParam("instance") String instance) {
        return service.getSubAssemblageCount(identifier, increment, instance);
    }

    @POST
    @Path("/savePrimeSubItems")
    public void savePrimeSubItems(List<AssemblageItem> assemblageItems) {
        service.savePrimeSubItems(assemblageItems);
    }

    @GET
    @Path("/getAssemblageItemsByPrimeItemId")
    public List<AssemblageItem> getAssemblageItemsByPrimeItemId(@QueryParam("id") String id) {
        return service.getAssemblageItemsByPrimeItemId(id);
    }

    @GET
    @Path("/getItemsAvailableForPrimeSub")
    public List<AssemblageItem> getItemsAvailableForPrimeSub(@QueryParam("id") String id) {
        return service.getItemsAvailableForPrimeSub(id);
    }

    @POST
    @Path("/saveBusinessEventHistory")
    public AssemblageBusinessEvent saveBusinessEventHistory(AssemblageBusinessEventInfo assemblageBusinessEventInfo) {
        return service.saveBusinessEventHistory(assemblageBusinessEventInfo);
    }

    @POST
    @Path("/saveBusinessEventsHistory")
    public void saveBusinessEventsHistory(List<AssemblageBusinessEventInfo> assemblageBusinessEventInfo) {
        service.saveBusinessEventsHistory(assemblageBusinessEventInfo);
    }


    @GET
    @Path("/getAssemblageFinanceData")
    public List<AssemblageFinanceData> getAssemblageFinanceData(@QueryParam("organizationId") String organizationId,
                                                                @QueryParam("isLog") boolean isLog) {
        return service.getAssemblageFinanceData(organizationId, isLog);
    }

    @GET
    @Path("/getAssemblageReplenishmentItems")
    public SearchResult<CatalogPurchase> getAssemblageReplenishmentItems(@QueryParam("id") String id, @QueryParam("showDeferredItems") boolean showDeferredItems, @QueryParam("showCriticalItems") boolean showCriticalItems, @QueryParam("showDatedOnlyItems") boolean showDatedOnlyItems,
                                                                         @QueryParam("critical") int critical, @QueryParam("nonCritical") int nonCritical, @QueryParam("targetAmount") Double targetAmount) {
        return service.getAssemblageReplenishmentItems(id, showDeferredItems, showCriticalItems, showDatedOnlyItems, critical, nonCritical, targetAmount);
    }

    @GET
    @Path("/getAssemblageReplenishmentItemsByExpirationDate")
    public SearchResult<CatalogPurchase> getAssemblageReplenishmentItemsByExpirationDate(@QueryParam("id") String id, @QueryParam("includeShortages") boolean includeShortages,
                                                                                         @QueryParam("expirationDateStart") Date expirationDateStart, @QueryParam("expirationDateEnd") Date expirationDateEnd) {
        return service.getAssemblageReplenishmentItemsByExpirationDate(id, includeShortages, expirationDateStart, expirationDateEnd);
    }

    @GET
    @Path("/getCustomerOwnedFundBalances")
    public List<FundingNodeBalance> getCustomerOwnedFundBalances(@QueryParam("id") String id) {
        return service.getCustomerOwnedFundBalances(id);
    }

    @GET
    @Path("/getLogOwnedFundBalances")
    public List<FundingNodeBalance> getLogOwnedFundBalances(@QueryParam("directId") String directId, @QueryParam("salesId") String salesId) {
        return service.getLogOwnedFundBalances(directId, salesId);
    }

    @GET
    @Path("/getMaxFundingAvailableBalance")
    @Produces(MediaType.TEXT_PLAIN)
    public double getMaxFundingAvailableBalance(@QueryParam("directId") String directId, @QueryParam("salesId") String salesId, @QueryParam("expenseCenter") String expenseCenter) {
        return service.getMaxFundingAvailableBalance(directId, salesId, expenseCenter);
    }

    @GET
    @Path("/getAssemblageItemsByItemIdForInternalTransfer")
    public List<InventoryRecord> getAssemblageItemsByItemIdForInternalTransfer(@QueryParam("id") String id, @QueryParam("assemblageId") String assemblageId) {
        return service.getAssemblageItemsByItemIdForInternalTransfer(id, assemblageId);
    }

    @GET
    @Path("/getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId")
    public List<AssemblageItem> getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId(@QueryParam("assemblageId") String assemblageId,@QueryParam("customerItemId") String customerItemId,
                                                                                                       @QueryParam("enterpriseProductId") String enterpriseProductId) {
        return service.getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId(assemblageId, customerItemId, enterpriseProductId);
    }

    @POST
    @Path("/deleteAssemblageItem")
    public void deleteAssemblageItem(AssemblageItem assemblageItem) {
        service.deleteAssemblageItem(assemblageItem);
    }

    @GET
    @Path("/getParentOrganization")
    public Organization getParentOrganization(@QueryParam("organizationId") String organizationId) {
        return service.getParentOrganization(organizationId);
    }

    @POST
    @Path("/deleteAssemblages")
    public void deleteAssemblages(List<Assemblage> assemblges) {
        service.deleteAssemblages(assemblges);
    }

}