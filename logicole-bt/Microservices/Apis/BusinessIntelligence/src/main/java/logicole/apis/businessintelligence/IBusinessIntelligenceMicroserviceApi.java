package logicole.apis.businessintelligence;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Configuration;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/businessIntelligence")
@Consumes(MediaType.APPLICATION_JSON)
public interface IBusinessIntelligenceMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getJmarToken")
    @Produces({MediaType.TEXT_PLAIN})
    String getJmarToken();

    @GET
    @Path("/getBcsToken")
    @Produces({MediaType.TEXT_PLAIN})
    String getBcsToken(@QueryParam("bcsToken") String bcsToken, @QueryParam("bcsUsername") String bcsUsername);

    @GET
    @Path("/getBcsSsoEnabled")
    @Produces({MediaType.TEXT_PLAIN})
    Boolean getBcsSsoEnabled();

    @GET
    @Path("/getBcsSsoUrl")
    @Produces({MediaType.TEXT_PLAIN})
    String getBcsSsoUrl();

    @GET
    @Path("/getBcsLandingUrl")
    @Produces({MediaType.TEXT_PLAIN})
    String getBcsLandingUrl();

    @POST
    @Path("/addUpdateConfiguration")
    @Produces({MediaType.APPLICATION_JSON})
    Configuration addUpdateConfiguration(Configuration configuration);

    @GET
    @Path("/getAllConfigurations")
    @Produces({MediaType.APPLICATION_JSON})
    List<Configuration> getAllConfigurations();

    @GET
    @Path("/getConfigurationByName")
    @Produces({MediaType.APPLICATION_JSON})
    Configuration getConfigurationByName(@QueryParam("name") String name);
}
