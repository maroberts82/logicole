package logicole.apis.assemblage;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.assemblage.AllowanceImport;
import logicole.common.datamodels.assemblage.AllowanceItemImport;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.system.ApplicationNotificationWrapper;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/allowanceImport")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAllowanceImportMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getMaxFileSize")
    int getMaxFileSize();

    @GET
    @Path("/getAllowanceImports")
    List<AllowanceImport> getAllowanceImports();

    @GET
    @Path("/fileNameExists")
    boolean fileNameExists(@QueryParam("fileName") String fileName);

    @POST
    @Path("/deleteAllowanceImportById")
    void deleteAllowanceImportById(@QueryParam("allowanceImportId") String allowanceImportId);

    @POST
    @Path("/deleteAllowanceItemImportById")
    void deleteAllowanceItemImportById(@QueryParam("allowanceItemImportId") String allowanceItemImportId);

    @GET
    @Path("/getRelatedAllowanceItemImports")
    List<AllowanceItemImport> getRelatedAllowanceItemImports(@QueryParam("allowanceImportId") String allowanceImportId);

    @POST
    @Path("/insertAssemblageItem")
    AssemblageItem insertAssemblageItem(AssemblageItem assemblageItem);

    @POST
    @Path("/updateAssemblageItem")
    AssemblageItem updateAssemblageItem(AssemblageItem assemblageItem);

    @POST
    @Path("/deleteAssemblageItem")
    void deleteAssemblageItem(AssemblageItem assemblageItem);

    @POST
    @Path("/insertAllowanceImport")
    AllowanceImport insertAllowanceImport(AllowanceImport allowanceImport);

    @POST
    @Path("/updateAllowanceImport")
    AllowanceImport updateAllowanceImport(AllowanceImport allowanceImport);

    @POST
    @Path("/insertAllowanceItemImport")
    AllowanceItemImport insertAllowanceItemImport(AllowanceItemImport allowanceItemImport);

    @POST
    @Path("/updateAllowanceItemImport")
    AllowanceItemImport updateAllowanceItemImport(AllowanceItemImport allowanceItemImport);

    @POST
    @Path("/updateAllowanceItemImports")
    void updateAllowanceItemImports(List<AllowanceItemImport> allowanceItemImport);

    @POST
    @Path("/deleteAllowanceItemImport")
    void deleteAllowanceItemImport(AllowanceItemImport allowanceItemImport);

    @GET
    @Path("/getItemsByAssemblageId")
    List<AssemblageItem> getItemsByAssemblageId(@QueryParam("assemblageId") String assemblageId);

    @POST
    @Path("/getAllowanceImportNotifications")
    ApplicationNotificationWrapper getAllowanceImportNotifications(ApplicationNotificationWrapper wrapper);
}
