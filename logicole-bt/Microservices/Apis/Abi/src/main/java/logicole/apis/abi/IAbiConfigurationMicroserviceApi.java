package logicole.apis.abi;

import logicole.common.api.IConfigurationMicroserviceApi;
import logicole.common.datamodels.abi.ABiConfigurationSettings;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/configuration")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiConfigurationMicroserviceApi extends IConfigurationMicroserviceApi {

    @GET
    @Path("/getABiConfigurationSettings")
    ABiConfigurationSettings getABiConfigurationSettings();

    @POST
    @Path("/updateABiConfigurationSettings")
    @Produces(MediaType.TEXT_PLAIN)
    Boolean updateABiConfigurationSettings(ABiConfigurationSettings settings);


    @GET
    @Path("/getGhxExtractUploadRelativePath")
    String getGhxExtractUploadRelativePath();

    @GET
    @Path("/getScriptProExtractUploadRelativePath")
    String getScriptProExtractUploadRelativePath();

    @GET
    @Path("/getItemResearchUploadRelativePath")
    String getItemResearchUploadRelativePath();

    @GET
    @Path("/getAbiTempDirectory")
    String getAbiTempDirectory();

    @GET
    @Path("/getDocumentTypes")
    List<String> getDocumentTypes();

}
