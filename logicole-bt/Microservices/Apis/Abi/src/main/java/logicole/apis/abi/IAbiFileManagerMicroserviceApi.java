package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.staging.EABiUploadType;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.general.exception.ApplicationException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;

@Path("/fileManager")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiFileManagerMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/deleteUploadHistory")
    @Produces(MediaType.TEXT_PLAIN)
    Integer deleteUploadHistory();

    @POST
    @Path("/logUploadMessage")
    void logUploadMessage(@QueryParam("message") String message);

    @POST
    @Path("/logUploadError")
    void logUploadError(@QueryParam("message") String message, Exception ex);

    @POST
    @Path("/validateScriptProUploadFile")
    boolean validateScriptProUploadFile(@QueryParam("uploadedFileName") String uploadedFileName, @QueryParam("tempFileName") String tempFileName) throws ApplicationException;

    @POST
    @Path("/convertTsvToJson")
    void convertTsvToJson(@QueryParam("uploadedFileName") String uploadedFileName, @QueryParam("tempFileName") String tempFileName) throws IOException, ApplicationException;

    @POST
    @Path("/processDataUpdateUploadFile")
    FileManager processDataUpdateUploadFile(EABiUploadType abiUploadType, @QueryParam("uploadedFileName") String uploadedFileName, @QueryParam("tempFileName") String tempFileName) throws ApplicationException, IOException;
}
