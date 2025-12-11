package logicole.apis.system;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.history.ApplicationHistory;
import logicole.common.datamodels.system.ApplicationHistorySearch;
import logicole.common.general.exception.InvalidDataException;

import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/applicationHistory")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IApplicationHistoryMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/findByInputParameterId")
    List<ApplicationHistory> findByInputParameterId(@QueryParam("id") String id);

    @POST
    @Path("/applicationHistory")
    String getApplicationHistory(ApplicationHistorySearch applicationHistorySearch) ;

    @GET
    @Path("/findByApplication")
    List<ApplicationHistory> findByApplication(@QueryParam("id") String application);

    @GET
    @Path("/findByUser")
    List<ApplicationHistory> findByUser(@QueryParam("userId") String userId);
}
