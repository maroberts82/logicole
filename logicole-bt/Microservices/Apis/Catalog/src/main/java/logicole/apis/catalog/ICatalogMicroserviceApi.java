package logicole.apis.catalog;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.catalog.*;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.ItemSearchCriteria;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.Map;

@Path("/catalog")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICatalogMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getById")
    Catalog getById(@QueryParam("id") String id);

    @POST
    @Path("/saveCatalogRecord")
    Catalog saveCatalogRecord(Catalog catalog);

    @POST
    @Path("/updateCatalogRecord")
    Catalog updateCatalogRecord(Catalog catalog);

    @POST
    @Path("/saveCatalogRecords")
    List<Catalog> saveCatalogRecords(List<Catalog> catalog);

    @GET
    @Path("getCatalogSearchEngine")
    ESearchEngine getCatalogSearchEngine();

    @POST
    @Path("/getCatalogSearchResults")
    SearchResult<CatalogDTO> getCatalogSearchResults(SearchInput searchInput);

    @POST
    @Path("/getScopedCatalogSearchResults")
    SearchResult<CatalogDTO> getScopedCatalogSearchResults(@QueryParam("scope") String scope, SearchInput searchInput);

    @GET
    @Path("/getPreferredSourcesByEnterpriseProductIdentifier")
    List<Catalog> getPreferredSourcesByEnterpriseProductIdentifier(@QueryParam("buyerId") String buyerId, @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/getRecordsByCustomerItemIdentifier")
    List<Catalog> getRecordsByCustomerItemIdentifier(@QueryParam("buyerId") String buyerId, @QueryParam("itemIdentifier") String itemIdentifier);

    @GET
    @Path("/getRecordsByCustomerItemIdentifierOrDescription")
    List<Catalog> getRecordsByCustomerItemIdentifierOrDescription(@QueryParam("buyerId") String buyerId, @QueryParam("searchText") String searchText);

    @GET
    @Path("/getAncestryRecordsByCustomerItemIdentifierOrDescription")
    List<Catalog> getAncestryRecordsByCustomerItemIdentifierOrDescription(@QueryParam("buyerId") String buyerId, @QueryParam("searchText") String searchText);

    @POST
    @Path("/doesCatalogRecordExist")
    List<Catalog> doesCatalogRecordExist(Catalog catalog);

    @GET
    @Path("/getMedicalEquipmentRepairParts")
    List<Catalog> getMedicalEquipmentRepairParts(@NotNull @QueryParam("managedByNodeId") String managedByNodeId);

    @GET
    @Path("/getDefaultRecordsByEnterpriseProductIdentifier")
    List<Catalog> getDefaultRecordsByEnterpriseProductIdentifier(@QueryParam("buyerId") String buyerId, @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @POST
    @Path("/updateLocalItemInformation")
    CatalogUpdateResult updateLocalItemInformation(CatalogUpdateRequest catalogUpdateRequest);

    @POST
    @Path("/getCatalogSearchResultsForAssemblage")
    SearchResult<CatalogDTO> getCatalogSearchResultsForAssemblage(List<String> catalogIds);

    @POST
    @Path("/getCatalogCommodityResults")
    List<Catalog> getCatalogCommodityResults(@QueryParam("searchText") String searchText, @QueryParam("siteId") String siteId);
    
    @POST
    @Path("/getCatalogProductGroupResults")
    List<Catalog> getCatalogProductGroupResults(@QueryParam("searchText") String searchText, @QueryParam("siteId") String siteId);

    @POST
    @Path("/getCatalogProductSubstituteGroupResults")
    List<Catalog> getCatalogProductSubstituteGroupResults(@QueryParam("searchText") String searchText, @QueryParam("siteId") String siteId);

    @POST
    @Path("/findCatalogByCriteria")
    List<Catalog> findCatalogByCriteria(ItemSearchCriteria searchInput);

    @GET
    @Path("/getCatalogRecordsByCatalogItemIdentifier")
    List<Catalog> getCatalogRecordsByCatalogItemIdentifier(@QueryParam("catalogItemIdentifier") String catalogItemIdentifier, @QueryParam("currentNodeId") String currentNodeId);

    @POST
    @Path("/saveCatalogSourcingRecord")
    Catalog saveCatalogSourcingRecord(Catalog catalogSourcingRecord);
    @GET
    @Path("/getCountByCustomer")
    Integer getCountByCustomer(@QueryParam("itemId") String itemId);

    @POST
    @Path("/getItemCountByCustomer")
    Map<String, Long> getItemCountByCustomer(List<String> itemIds);

    @GET
    @Path("/getCatalogByUniqueKey")
    Catalog getCatalogByUniqueKey(@QueryParam("catalogItemIdentifier") String catalogItemIdentifier,
                                  @QueryParam("sellerId") String sellerId,
                                  @QueryParam("packageUnit") String packageUnit,
                                  @QueryParam("buyerId") String buyerId);

    @POST
    @Path("/getCatalogListByItemUniqueKey")
    List<Catalog> getCatalogListByUniqueKey(@QueryParam("catalogItemIdentifier") String catalogItemIdentifier,
                                            @QueryParam("packageUnit") String packageUnit,
                                            @QueryParam("buyerId") String buyerId,
                                            @QueryParam("sellerIds") List<String> sellerIds);

    @GET
    @Path("/getPreferredSourceCatalog")
    Catalog getPreferredSourceCatalog(@QueryParam("catalogItemIdentifier") String catalogItemIdentifier, @QueryParam("buyerId") String buyerId);

    @GET
    @Path("/getSearchLimit")
    Integer getSearchLimit();
}
