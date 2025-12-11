package logicole.apis.assemblage;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.assemblage.Assemblage;
import logicole.common.datamodels.assemblage.AssemblageBusinessEvent;
import logicole.common.datamodels.assemblage.AssemblageBusinessEventInfo;
import logicole.common.datamodels.assemblage.AssemblageDashboardInfo;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/assemblage")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAssemblageMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getAssemblageById")
    Assemblage getAssemblageById(@QueryParam("id") String id);

    @GET
    @Path("getAssemblageSearchEngine")
    ESearchEngine getAssemblageSearchEngine();

    @POST
    @Path("/getAssemblageSearchResults")
    SearchResult<Assemblage> getAssemblageSearchResults(SearchInput searchInput,
                                                        @QueryParam("customerId") String customerId,
                                                        @QueryParam("currentNodeName") String currentNodeName,
                                                        @QueryParam("currentNodeAncestry") String currentNodeAncestry);

    @POST
    @Path("/getAssemblageDashboardStats")
    AssemblageDashboardInfo getAssemblageDashboardStats(
            @QueryParam("currentNodeName") String currentNodeName,
            @QueryParam("currentNodeAncestry") String currentNodeAncestryy);

    @GET
    @Path("/getAuthoritativeAssemblageByIdentifierAndIncrement")
    List<AuthoritativeAssemblage> getAuthoritativeAssemblageByIdentifierAndIncrement(@QueryParam("identifier") String identifier, @QueryParam("increment") String increment);

    @GET
    @Path("/getAssemblages")
    List<Assemblage> getAssemblages(@QueryParam("identifier") String identifier, @QueryParam("increment") String increment, @QueryParam("subAssemblage") String subAssemblage);

    @GET
    @Path("/getSubAssemblages")
    List<Assemblage> getSubAssemblages(@QueryParam("identifier") String identifier, @QueryParam("increment") String increment, @QueryParam("instance") String instance);

    @GET
    @Path("getAuthoritativeAssemblageSearchEngine")
    ESearchEngine getAuthoritativeAssemblageSearchEngine();

    @GET
    @Path("/getItemsByAssemblageId")
    List<AssemblageItem> getItemsByAssemblageId(@QueryParam("id") String id);

    @GET
    @Path("/getItemsByAssemblageItemIds")
    List<AssemblageItem> getItemsByAssemblageItemIds(@QueryParam("ids") List<String> ids);

    @GET
    @Path("/getAssemblageItemsByItemId")
    List<AssemblageItem> getAssemblageItemsByItemId(@QueryParam("id") String id);

    @GET
    @Path("/getAssemblageTotalCost")
    public float getAssemblageTotalCost(@QueryParam("id") String id);

    @POST
    @Path("/getAuthoritativeAssemblageSearchResults")
    SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageSearchResults(SearchInput searchInput, @QueryParam("currentNodeId") String currentNodeId, @QueryParam("currentNodeAncestry") String currentNodeAncestry);

    @POST
    @Path("/getAuthoritativeAssemblageSearchResultsForAssemblageCreate")
    SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageSearchResultsForAssemblageCreate(SearchInput searchInput, @QueryParam("currentNodeId") String currentNodeId, @QueryParam("currentNodeAncestry") String currentNodeAncestry);

    @POST
    @Path("/getAssemblageFundSearchResults")
    SearchResult<Assemblage> getAssemblageFundSearchResults(SearchInput searchInput,
                                                            @QueryParam("currentNodeName") String currentNodeName,
                                                            @QueryParam("currentNodeAncestry") String currentNodeAncestry);

    @GET
    @Path("/getAuthoritativeAssemblageProductsById")
    List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsById(@QueryParam("id") String id);

    @GET
    @Path("/getAuthoritativeAssemblageProductsByProductIdentifier")
    List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsByProductIdentifier(@QueryParam("productIdentifier") String productIdentifier);

    @POST
    @Path("/getAuthoritativeAssemblagesByKeyFields")
    List<AuthoritativeAssemblage> getAuthoritativeAssemblagesByKeyFields(List<AuthoritativeAssemblage> assemblagesToSearchFor);

    @POST
    @Path("/addAssemblage")
    Assemblage addAssemblage(Assemblage assemblage);

    @GET
    @Path("/getLastInstanceForIdentifierIncrementSubAssemblage")
    int getLastInstanceForIdentifierIncrementSubAssemblage(@QueryParam("identifier") String identifier, @QueryParam("increment") String increment, @QueryParam("subAssemblage") String subAssemblage);

    @POST
    @Path("/deleteAssemblageById")
    void deleteAssemblageById(@QueryParam("assemblageId") String assemblageId);

    @POST
    @Path("/updateAssemblage")
    Assemblage updateAssemblage(Assemblage assemblage);

    @POST
    @Path("/updateAuthoritativeAssemblage")
    AuthoritativeAssemblage updateAuthoritativeAssemblage(AuthoritativeAssemblage authoritativeAssemblage);

    @POST
    @Path("/addAssemblageItem")
    AssemblageItem addAssemblageItem(AssemblageItem assemblageItem);

    @POST
    @Path("/updateAssemblageItem")
    AssemblageItem updateAssemblageItem(AssemblageItem assemblageItem);

    @POST
    @Path("/saveEndItems")
    void saveEndItems(List<AssemblageItem> assemblageItems);

    @GET
    @Path("/getCurrentEndItems")
    List<AssemblageItem> getCurrentEndItems(@QueryParam("id") String id);

    @POST
    @Path("/saveSupportItems")
    void saveSupportItems(List<AssemblageItem> assemblageItems);

    @GET
    @Path("/getCurrentSupportItems")
    List<AssemblageItem> getCurrentSupportItems(@QueryParam("id") String id);

    @POST
    @Path("/addAssemblageItems")
    int addAssemblageItems(List<AssemblageItem> assemblageItem);

    @GET
    @Path("/getNewAuthoritativeAssemblageIndicatorDays")
    int getNewAuthoritativeAssemblageIndicatorDays();

    @GET
    @Path("/getProductsByAuthAssemblageRefIdAndProductId")
    List<AuthoritativeAssemblageProduct> getProductsByAuthAssemblageRefIdAndProductId(@QueryParam("authAssemblageRefId") String authAssemblageRefId, @QueryParam("productIdentifier") String productIdentifier);
    @GET
    @Path("/getItemCountByAssemblageId")
    String getItemCountByAssemblageId(@QueryParam("id") String id);

    @GET
    @Path("/getCriticalItemCountByAssemblageId")
    String getCriticalItemCountByAssemblageId(@QueryParam("id") String id);

    @POST
    @Path("/updateInventoryCycle")
    void updateInventoryCycle(Assemblage assemblage);

    @POST
    @Path("/savePrimeSubItems")
    void savePrimeSubItems(List<AssemblageItem> assemblageItems);

    @GET
    @Path("/getAssemblageItemsByPrimeItemId")
    List<AssemblageItem> getAssemblageItemsByPrimeItemId(@QueryParam("id") String id);

    @GET
    @Path("/getItemsAvailableForPrimeSub")
    List<AssemblageItem> getItemsAvailableForPrimeSub(@QueryParam("id") String id);

    @POST
    @Path("/getAssemblageItemById")
    AssemblageItem getAssemblageItemById(String id);

    @POST
    @Path("/updateOnHandQuantity")
    AssemblageItem updateOnHandQuantity(@QueryParam("assemblageId") String assemblageId, @QueryParam("itemId") String itemId, Integer onHandQuantity);

    @POST
    @Path("/saveBusinessEventHistory")
    AssemblageBusinessEvent saveBusinessEventHistory(AssemblageBusinessEventInfo assemblageBusinessEventInfo);

    @POST
    @Path("/saveBusinessEventsHistory")
    void saveBusinessEventsHistory(List<AssemblageBusinessEventInfo> assemblageBusinessEventInfo);

    @GET
    @Path("/getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId")
    List<AssemblageItem> getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId(@QueryParam("assemblageId") String assemblageId, @QueryParam("customerItemId") String customerItemId,
                                                                                                @QueryParam("enterpriseProductId") String enterpriseProductId);
    @POST
    @Path("/deleteAssemblageItem")
    void deleteAssemblageItem(AssemblageItem assemblageItem);

    @POST
    @Path("/deleteAssemblages")
    void deleteAssemblages(List<Assemblage> assemblages);

    @GET
    @Path("/getItemsByAssemblageIds")
    List<AssemblageItem> getItemsByAssemblageIds(@QueryParam("ids") List<String> ids);
}
