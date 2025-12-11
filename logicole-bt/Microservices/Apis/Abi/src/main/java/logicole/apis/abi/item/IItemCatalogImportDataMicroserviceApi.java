package logicole.apis.abi.item;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.item.CatalogImportData;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;

@Path("/item/catalogimportdata")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IItemCatalogImportDataMicroserviceApi extends IMicroserviceApi {
    @GET
    @Path("/getAllCatalogImportData")
    List<CatalogImportData> getAllCatalogImportData();

    @GET
    @Path("/getRequestDateList")
    List<Date> getRequestDateList();

    @GET
    @Path("/getCatalogImportDataByRequestDate")
    List<CatalogImportData> getCatalogImportDataByRequestDate(Date requestDate);

    @GET
    @Path("/getCatalogImportDataById")
    CatalogImportData getCatalogImportDataById(String id);

    @GET
    @Path("/getCatalogImportDataByRequestName")
    List<CatalogImportData> getCatalogImportDataByRequestName(String requestName);

    @GET
    @Path("/getCatalogImportDataByRequestId")
    List<CatalogImportData> getCatalogImportDataByRequestId(@QueryParam("requestId") String requestId);

    @POST
    @Path("/updateCatalogImportData")
    CatalogImportData updateCatalogImportData(CatalogImportData catalogUploadData);

    @POST
    @Path("/deleteCatalogImportDataByIdList")
    Integer deleteCatalogImportDataByIdList(List<String> idsToDelete);

    @POST
    @Path("/getCatalogImportDataByIds")
    List<CatalogImportData> getCatalogImportDataByIds(List<String> idsToProcess);


}
