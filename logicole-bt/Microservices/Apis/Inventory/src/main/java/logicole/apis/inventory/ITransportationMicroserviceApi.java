package logicole.apis.inventory;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.inventory.Shipment;
import logicole.common.datamodels.inventory.Shipper;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/transportation")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ITransportationMicroserviceApi extends IMicroserviceApi {


    @GET
    @Path("/getShipments")
    List<Shipment> getShipments();

    @GET
    @Path("/getShipmentById")
    Shipment getShipmentById(@QueryParam("shipmentId") String shipmentId);

    @GET
    @Path("/getInShipments")
    List<Shipment> getInShipments();

    @GET
    @Path("/getOutShipments")
    List<Shipment> getOutShipments();

    @GET
    @Path("/getShippers")
    List<Shipper> getShippers();

    @GET
    @Path("/getShipperById")
    Shipper getShipperById(@QueryParam("shipperId") String shipperId);

    @GET
    @Path("/getShipperByName")
    Shipper getShipperByName(@QueryParam("name") String shipperName);


}
