package logicole.apis.abi;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.BarcodeInformation;
import logicole.common.datamodels.abi.SiteEquipment;
import logicole.common.datamodels.abi.staging.SearchAbiInput;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.general.exception.ApplicationException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/search")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiSearchMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/buildAbiSearchRequest")
    DmlesSearchRequest buildAbiSearchRequest(SearchAbiInput searchAbiInput);

    @GET
    @Path("/processBarcodeSearchString")
    String parseBarcodeSearchString(@QueryParam("barcodeString") String barcodeString) throws ApplicationException;

    @GET
    @Path("/parseBarcodeString")
    BarcodeInformation parseBarcodeString(@QueryParam("barcodeString") String barcodeString) throws ApplicationException;

    @GET
    @Path("/getCommodityTypes")
    List<String> getCommodityTypes();

    @GET
    @Path("/getProductNouns")
    List<String> getProductNouns();

    @GET
    @Path("/getProductTypes")
    List<String> getProductTypes();

    @GET
    @Path("/getUnspscSegments")
    List<String> getUnspscSegments();
}
