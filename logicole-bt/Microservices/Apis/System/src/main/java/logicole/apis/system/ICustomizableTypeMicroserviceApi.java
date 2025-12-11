package logicole.apis.system;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.general.customizabletype.CustomizableType;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/customizableType")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICustomizableTypeMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getCustomizableTypes")
    List<CustomizableType> getCustomizableTypes();
}
