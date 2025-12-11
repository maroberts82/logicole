package logicole.apis.system;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.system.SystemNotification;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/notification")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ISystemNotificationMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getAllSystemNotifications")
    List<SystemNotification> getAllSystemNotifications();

    @GET
    @Path("/getActiveSystemNotifications")
    List<SystemNotification> getActiveSystemNotifications();

    @GET
    @Path("/getSystemNotificationById")
    SystemNotification getSystemNotificationById(@QueryParam("notificationId") String notificationId);

    @POST
    @Path("/addSystemNotification")
    SystemNotification addSystemNotification(SystemNotification systemNotification);

    @POST
    @Path("/saveSystemNotification")
    SystemNotification saveSystemNotification(SystemNotification systemNotification);

}
