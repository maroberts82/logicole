package logicole.apis.space;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.space.staging.ConversionEmailWrapper;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;

@Path("/floorPlanConversion")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFloorPlanConversionMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/convertDxfToSvg")
    String convertDxfToSvg(@QueryParam("tempDirectory") String tempDirectory,
                           @QueryParam("dxfFileName") String dxfFileName,
                           @QueryParam("stagingFloorPlanId") String stagingFloorPlanId) throws IOException, InterruptedException;

    @POST
    @Path("/getConversionEmailNotification")
    EmailMessage getConversionEmailNotification(ConversionEmailWrapper emailWrapper) throws IOException;
}
