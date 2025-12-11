package logicole.gateway.services.abi.item;

import io.swagger.annotations.Api;
import logicole.common.datamodels.abi.item.*;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Api(tags = {"Abi"})
@ApplicationScoped
@Path("/abi/item")
public class ItemRestApi extends ExternalRestApi<ItemService> {

    @GET
    @Path("/getCurrentUser")
    public CurrentUser getCurrentUser() {
        return service.getCurrentUser();
    }

    @GET
    @Path("/getItemById")
    public Item getItemById(@QueryParam("id") String id) {
        return service.getItemById(id);
    }

    @GET
    @Path("/getItemsByDeviceCode")
    public List<Item> getItemsByDeviceCode(@QueryParam("deviceCode") String deviceCode) {
        return service.getItemsByDeviceCode(deviceCode);
    }

    @POST
    @Path("/saveItem")
    public Item saveItem(Item item) {
        return service.saveItem(item);
    }

    @GET
    @Path("/getByEnterpriseProductIdentifier")
    public Item getByEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier) {
        return service.getByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    @POST
    @Path("/getItemSearchResults")
    public SearchResult<ItemSummary> getItemSearchResults(SearchInput searchInput) {
        return service.getItemSearchResults(searchInput);
    }

    @POST
    @Path("/getItemCommodityResults")
    public List<Item> getItemCommodityResults(String searchText) {
        return service.getItemCommodityResults(searchText);
    }

    @POST
    @Path("/getItemProductGroupResults")
    public List<Item> getItemProductGroupResults(String searchText) {
        return service.getItemProductGroupResults(searchText);
    }

    @POST
    @Path("/getItemProductSubstituteGroupResults")
    public List<Item> getItemProductSubstituteGroupResults(String searchText) {
        return service.getItemProductSubstituteGroupResults(searchText);
    }

    @GET
    @Path("/getItemByBarcode")
    public ItemPackaging getItemByBarcode(@QueryParam("barcode") String barcode) {
        return service.getItemByBarcode(barcode);
    }

    @GET
    @Path("/getProvisionalEPI")
    @Produces(MediaType.TEXT_PLAIN)
    public String getProvisionalEPI(@QueryParam("manufacturerName") String manufacturerName, @QueryParam("manufacturerPartNumber") String manufacturerPartNumber) {
        return service.getProvisionalEPI(manufacturerName, manufacturerPartNumber);
    }

    @GET
    @Path("/findMmcItems")
    public List<Item> findMmcItems(@QueryParam("manufacturerName") String manufacturerName, @QueryParam("manufacturerCatalogNumber") String manufacturerCatalogNumber, @QueryParam("ndc") String ndc) {
        return service.findMmcItems(manufacturerName, manufacturerCatalogNumber, ndc);
    }

    @GET
    @Path("/findExistingItems")
    public List<SuggestedItemDTO> findExistingItems(@QueryParam("manufacturerName") String manufacturerName, @QueryParam("manufacturerCatalogNumber") String manufacturerCatalogNumber, @QueryParam("ndc") String ndc) {
        return service.findExistingItems(manufacturerName, manufacturerCatalogNumber, ndc);
    }

    @POST
    @Path("/updateBasicProductInformation")
    public ItemUpdateResult updateBasicProductInformation(ItemUpdateRequest itemUpdateRequest) {
        return service.updateBasicProductInformation(itemUpdateRequest);
    }

    @POST
    @Path("/updateDescriptiveAttributes")
    public ItemUpdateResult updateDescriptiveAttributes(ItemUpdateRequest itemUpdateRequest) {
        return service.updateDescriptiveAttributes(itemUpdateRequest);
    }

    @POST
    @Path("/updateClinicalAttributes")
    public ItemUpdateResult updateClinicalAttributes(ItemUpdateRequest itemUpdateRequest) {
        return service.updateClinicalAttributes(itemUpdateRequest);
    }

    @POST
    @Path("/updatePackagingAttributes")
    public ItemUpdateResult updatePackagingAttributes(ItemUpdateRequest itemUpdateRequest) {
        return service.updatePackagingAttributes(itemUpdateRequest);
    }

    @POST
    @Path("/updateProductDocumentation")
    public ItemUpdateResult updateProductDocumentation(ItemUpdateRequest itemUpdateRequest) {
        return service.updateProductDocumentation(itemUpdateRequest);
    }

    @GET
    @Path("/getNomenclatureList")
    public List<NomenclatureRef> getNomenclatureList() {
        return service.getNomenclatureList();
    }

    @POST
    @Path("/updateEquipmentAttributes")
    public ItemUpdateResult updateEquipmentAttributes(ItemUpdateRequest itemUpdateRequest) {
        return service.updateEquipmentAttributes(itemUpdateRequest);
    }

    @GET
    @Path("/sendItemRefs")
    public void sendItemRefs(){
        service.sendItemRefs();
    }

    @GET
    @Path("/getSearchLimit")
    public Integer getSearchLimit(){
        return service.getSearchLimit();
    }

}
