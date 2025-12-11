package logicole.gateway.services.abi.item;

import io.swagger.annotations.Api;
import logicole.common.datamodels.abi.item.CatalogImportData;
import logicole.common.datamodels.abi.item.ItemTaskRequestResponse;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.Date;
import java.util.List;

@Api(tags = {"Abi"})
@ApplicationScoped
@Path("/abi/item/catalogdata")
public class ItemCatalogImportDataRestApi extends ExternalRestApi<ItemCatalogImportDataService> {
    @GET
    @Path("/getAllCatalogImportData")
    public List<CatalogImportData> getAllCatalogImportData() {
        return service.getAllCatalogImportData();
    }

    @GET
    @Path("/getRequestDateList")
    public List<Date> getRequestDateList() {
        return service.getRequestDateList();
    }

    @GET
    @Path("/getCatalogImportDataByRequestDate")
    public List<CatalogImportData> getCatalogImportDataByRequestDate(@QueryParam("requestDate") Date requestDate) {
        return service.getCatalogImportDataByRequestDate(requestDate);
    }

    @GET
    @Path("/getCatalogImportDataById")
    public CatalogImportData getCatalogImportDataById(@QueryParam("id") String id) {
        return service.getCatalogImportDataById(id);
    }

    @GET
    @Path("/getCatalogImportDataByRequestName")
    public List<CatalogImportData> getCatalogImportDataByRequestName(@QueryParam("requestName") String requestName) {
        return service.getCatalogImportDataByRequestName(requestName);
    }

    @GET
    @Path("/getCatalogImportDataByRequestId")
    public List<CatalogImportData> getCatalogImportDataByRequestId(@QueryParam("requestId") String requestId) {
        return service.getCatalogImportDataByRequestId(requestId);
    }

    @POST
    @Path("/updateCatalogImportData")
    public CatalogImportData updateCatalogImportData(CatalogImportData catalogImportData) {
        return service.updateCatalogImportData(catalogImportData);
    }

    @POST
    @Path("/deleteCatalogImportDataByIdList")
    public Integer deleteCatalogImportDataByIdList(List<String> idsToDelete) {
        return service.deleteCatalogImportDataByIdList(idsToDelete);
    }

    @POST
    @Path("/processCatalogImportDataIdList")
    public List<ItemTaskRequestResponse> processCatalogImportDataIdList(List<String> idsToProcess) {
        return service.processCatalogImportDataIdList(idsToProcess);
    }
}
