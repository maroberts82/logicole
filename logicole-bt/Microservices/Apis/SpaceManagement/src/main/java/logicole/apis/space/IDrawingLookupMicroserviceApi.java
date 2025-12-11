package logicole.apis.space;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.space.lookupdata.FloorPlanLayer;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/drawingLookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IDrawingLookupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getFloorPlanLayers")
    List<FloorPlanLayer> getFloorPlanLayers();

    @GET
    @Path("/getFloorPlanLayerById")
    FloorPlanLayer getFloorPlanLayerById(@QueryParam("floorPlanLayerId") String floorPlanLayerId);

    @GET
    @Path("/getFloorPlanLayerByName")
    FloorPlanLayer getFloorPlanLayerByName(@QueryParam("name") String name);

    @POST
    @Path("/createFloorPlanLayer")
    FloorPlanLayer createFloorPlanLayer(FloorPlanLayer floorPlanLayer);

    @POST
    @Path("/updateFloorPlanLayer")
    FloorPlanLayer updateFloorPlanLayer(FloorPlanLayer foundFloorPlanLayer);

    @GET
    @Path("/deleteFloorPlanLayer")
    boolean deleteFloorPlanLayer(@QueryParam("floorPlanLayerId") String floorPlanLayerId);
}
