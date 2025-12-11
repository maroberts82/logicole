package logicole.gateway.services.abi.item;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiParam;
import logicole.common.datamodels.abi.staging.EABiUploadType;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.gateway.rest.ExternalRestApi;
import logicole.gateway.services.abi.AbiFileManagerService;
import org.jboss.resteasy.annotations.providers.multipart.PartType;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Api(tags = {"Abi"})
@ApplicationScoped
@Path("/abi/item/upload")
public class ItemUploadRestApi extends ExternalRestApi<ItemUploadService> {
    @POST
    @Path("/uploadCatalogDataSpreadsheet")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public FileManager uploadCatalogDataSpreadsheet(@ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form) {
        return service.uploadCatalogDataSpreadsheet(form);
    }
}
