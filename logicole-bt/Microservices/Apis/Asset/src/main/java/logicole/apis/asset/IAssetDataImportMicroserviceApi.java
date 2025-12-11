package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.system.ApplicationNotificationWrapper;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.io.IOException;

@Path("/dataImport")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAssetDataImportMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/getAssetNotifications")
    ApplicationNotificationWrapper getAssetNotifications(ApplicationNotificationWrapper wrapper) throws IOException;

}
