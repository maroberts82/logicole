package logicole.apis.abi.item;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.*;
import logicole.common.datamodels.abi.item.*;
import logicole.common.datamodels.abi.staging.CommodityClass;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.ItemSearchCriteria;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/item")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IItemMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/syncItemWithAbiCatalog")
    void syncItemWithAbiCatalog(Item item);

    @GET
    @Path("getItemSearchEngine")
    ESearchEngine getItemSearchEngine();

    @POST
    @Path("/getItemSearchResults")
    SearchResult<ItemSummary> getItemSearchResults(SearchInput searchInput);

    @POST
    @Path("/getItemCommodityResults")
    List<Item> getItemCommodityResults(String searchText);

    @POST
    @Path("/getItemProductGroupResults")
    List<Item> getItemProductGroupResults(String searchText);

    @POST
    @Path("/getItemProductSubstituteGroupResults")
    List<Item> getItemProductSubstituteGroupResults(String searchText);

    @GET
    @Path("/getItemById")
    Item getItemById(@QueryParam("id") String id);

    @GET
    @Path("/getItemsByDeviceCode")
    List<Item> getItemsByDeviceCode(@QueryParam("deviceCode") String deviceCode);

    @GET
    @Path("/getItemByEnterpriseIdOrNsn")
    Item getItemByEnterpriseIdOrNsn(@QueryParam("productId") String productId);

    @GET
    @Path("/getByEnterpriseProductIdentifier")
    Item getByEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/getByEnterpriseProductIdOrDescription")
    List<Item> getByEnterpriseProductIdOrDescription(@QueryParam("searchText") String searchText);

    @GET
    @Path("/getItemByBarcode")
    ItemPackaging getItemByBarcode(@QueryParam("barcode") String barcode);

    @POST
    @Path("/updateItem")
    Item updateItem(Item item);

    @POST
    @Path("/saveItem")
    Item saveItem(Item item);

    @GET
    @Path("/getCommodityClassByName")
    CommodityClass getCommodityClassByName(@QueryParam("name") String name, @QueryParam("type") String type, @QueryParam("milServiceId") String milServiceId);

    @GET
    @Path("/getItemRestriction")
    Restriction getItemRestriction(@QueryParam("code") String code, @QueryParam("type") String type, @QueryParam("description") String description);

    @GET
    @Path("/findAllWithDeviceCode")
    List<Item> getAllItemsWithDeviceCode();

    @GET
    @Path("/findMmcItems")
    List<Item> findMmcItems(@QueryParam("manufacturerName") String manufacturerName, @QueryParam("manufacturerCatalogNumber") String manufacturerCatalogNumber, @QueryParam("ndc") String ndc);

    @GET
    @Path("/findExistingItems")
    List<Item> findExistingItems(@QueryParam("manufacturerName") String manufacturerName, @QueryParam("manufacturerCatalogNumber") String manufacturerCatalogNumber, @QueryParam("ndc") String ndc);

    @POST
    @Path("/findItemsByCriteria")
    List<Item> findItemsByCriteria(ItemSearchCriteria searchInput);

    @POST
    @Path("/getItemRefs")
    SearchResult<ItemRef> getItemRefs(SearchInput searchInput);

    @POST
    @Path("/updateBasicProductInformation")
    ItemUpdateResult updateBasicProductInformation(ItemUpdateRequest itemUpdateRequest);

    @POST
    @Path("/updateDescriptiveAttributes")
    ItemUpdateResult updateDescriptiveAttributes(ItemUpdateRequest itemUpdateRequest);

    @POST
    @Path("/updateClinicalAttributes")
    ItemUpdateResult updateClinicalAttributes(ItemUpdateRequest itemUpdateRequest);

    @POST
    @Path("/updatePackagingAttributes")
    ItemUpdateResult updatePackagingAttributes(ItemUpdateRequest itemUpdateRequest);

    @POST
    @Path("/updateProductDocumentation")
    ItemUpdateResult updateProductDocumentation(ItemUpdateRequest itemUpdateRequest);

    @POST
    @Path("/updateEquipmentAttributes")
    ItemUpdateResult updateEquipmentAttributes(ItemUpdateRequest itemUpdateRequest);

    @GET
    @Path("/sendItemRefs")
    void sendItemRefs();

    @GET
    @Path("/getItemsWithExpirationDate")
    List<Item> getItemsWithExpirationDate(@QueryParam("itemIds") List<String> itemIds);

    @GET
    @Path("/getSearchLimit")
    Integer getSearchLimit();
}
