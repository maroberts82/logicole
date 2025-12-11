package logicole.apis.system;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.notification.ApplicationNotification;
import logicole.common.datamodels.notification.EmailMessage;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/applicationNotification")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IApplicationNotificationMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/addSystemNotification")
    public ApplicationNotification addSystemNotification(ApplicationNotification applicationNotification);

    @POST
    @Path("/sendEmail")
    void sendEmail(EmailMessage emailMessage);

    @POST
    @Path("/sendEmailWithResponse")
    void sendEmailWithResponse(EmailMessage emailMessage);
    @POST
    @Path("/createNotification")
    void createNotification(ApplicationNotification notification);

    @GET
    @Path("/getUnreadNotifications")
    List<ApplicationNotification> getUnreadNotifications();

    @GET
    @Path("/markNotificationAsRead")
    List<ApplicationNotification> markNotificationAsRead(@QueryParam("notificationId") String notificationId);

    @GET
    @Path("/getUnreadNotificationCount")
    Long getUnreadNotificationCount();

    @GET
    @Path("/getAllNotifications")
    List<ApplicationNotification> getAllNotifications();

    @POST
    @Path("/createNotifications")
    void createNotifications(List<ApplicationNotification> notifications);

}
