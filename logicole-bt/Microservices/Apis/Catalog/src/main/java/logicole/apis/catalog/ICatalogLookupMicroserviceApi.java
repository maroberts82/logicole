package logicole.apis.catalog;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.catalog.CommodityClass;
import logicole.common.datamodels.abi.ControlledInventoryItemCode;
import logicole.common.datamodels.catalog.SpecialHandling;
import logicole.common.datamodels.abi.Destruction;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/lookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICatalogLookupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getCommodityClasses")
    List<CommodityClass> getCommodityClasses();

    @POST
    @Path("/createCommodityClass")
    List<CommodityClass> createCommodityClass(CommodityClass commodityClass);

    @POST
    @Path("/updateCommodityClass")
    List<CommodityClass> updateCommodityClass(CommodityClass commodityClass);

    @POST
    @Path("/deleteCommodityClass")
    List<CommodityClass> deleteCommodityClass(CommodityClass commodityClass);

    @GET
    @Path("/getSpecialHandlings")
    List<SpecialHandling> getSpecialHandlings();

    @POST
    @Path("/createSpecialHandling")
    List<SpecialHandling> createSpecialHandling(SpecialHandling specialHandling);

    @POST
    @Path("/updateSpecialHandling")
    List<SpecialHandling> updateSpecialHandling(SpecialHandling specialHandling);

    @POST
    @Path("/deleteSpecialHandling")
    List<SpecialHandling> deleteSpecialHandling(SpecialHandling specialHandling);

    @GET
    @Path("/getItemDestruction")
    Destruction getItemDestruction(@QueryParam("code") String code, @QueryParam("description") String description);

    @GET
    @Path("/getItemControlledInventoryCode")
    ControlledInventoryItemCode getItemControlledInventoryCode(@QueryParam("code") String code);

    @GET
    @Path("/getControlledInventoryCode")
    List<ControlledInventoryItemCode> getControlledInventoryCodes();

    @POST
    @Path("/createControlledInventoryItemCode")
    List<ControlledInventoryItemCode> createControlledInventoryItemCode(ControlledInventoryItemCode controlledInventoryItemCode);

    @POST
    @Path("/updateControlledInventoryItemCode")
    public List<ControlledInventoryItemCode> updateControlledInventoryItemCode(ControlledInventoryItemCode controlledInventoryItemCode);

    @POST
    @Path("/deleteControlledInventoryItemCode")
    public List<ControlledInventoryItemCode> deleteControlledInventoryItemCode(ControlledInventoryItemCode controlledInventoryItemCode);
}
