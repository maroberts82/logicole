package logicole.apis.space;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.space.cobie.COBieExportStatus;
import logicole.common.datamodels.space.cobie.COBieImportStatus;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FloorCOBieExportData;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.export.ZoneCOBieExportData;
import logicole.common.datamodels.space.cobie.COBieProcessDataRequest;
import logicole.common.datamodels.space.cobie.staging.COBieExportEmailWrapper;
import logicole.common.datamodels.space.cobie.staging.COBieFileExport;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.cobie.staging.COBieFileImport;
import logicole.common.datamodels.space.cobie.staging.COBieImportEmailWrapper;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@Path("/cobieBackgroundRequest")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICOBieBackgroundRequestMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/updateCOBieImportStatus")
    COBieImportStatus updateCOBieImportStatus(@QueryParam("cobieFileImportId") String cobieFileImportId,
            String message);

    @POST
    @Path("/addCOBieImportInformationMessage")
    COBieImportStatus addCOBieImportInformationMessage(@QueryParam("cobieFileImportId") String cobieFileImportId,
            String message);

    @POST
    @Path("/addCOBieImportErrorMessage")
    COBieImportStatus addCOBieImportErrorMessage(@QueryParam("cobieFileImportId") String cobieFileImportId,
            String message);

    @POST
    @Path("/updateCOBieExportStatus")
    COBieExportStatus updateCOBieExportStatus(@QueryParam("cobieFileExportId") String cobieFileExportId,
            String message);

    @POST
    @Path("/addCOBieExportInformationMessage")
    COBieExportStatus addCOBieExportInformationMessage(@QueryParam("cobieFileExportId") String cobieFileExportId,
            String message);

    @POST
    @Path("/addCOBieExportWarningMessage")
    COBieExportStatus addCOBieExportWarningMessage(@QueryParam("cobieFileExportId") String cobieFileExportId,
            String message);

    @POST
    @Path("/addCOBieExportErrorMessage")
    COBieExportStatus addCOBieExportErrorMessage(@QueryParam("cobieFileExportId") String cobieFileExportId,
            String message);

    @POST
    @Path("/getImportEmailNotification")
    EmailMessage getImportEmailNotification(COBieImportEmailWrapper emailWrapper) throws IOException;

    @POST
    @Path("/getExportEmailNotification")
    EmailMessage getExportEmailNotification(COBieExportEmailWrapper emailWrapper) throws IOException;

    @GET
    @Path("/getCobieFileImportById")
    COBieFileImport getCobieFileImportById(@QueryParam("cobieFileImportId") String cobieFileImportId);

    @GET
    @Path("/getCobieFileExportById")
    COBieFileExport getCobieFileExportById(@QueryParam("cobieFileExportId") String cobieFileExportId);

    @GET
    @Path("/processImportFile")
    boolean processImportFile(@QueryParam("absolutePath") String absolutePath,
            @QueryParam("cobieFileImportId") String cobieFileImportId);

    @POST
    @Path("/processExportRequest")
    boolean processExportRequest(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId);

    @POST
    @Path("/updateExportFileRef")
    boolean updateExportFileRef(@QueryParam("cobieFileExportId") String cobieFileExportId, FileRef fileRef);

    @POST
    @Path("/updateExportFileName")
    boolean updateExportFileName(@QueryParam("cobieFileExportId") String cobieFileExportId, String name);

    @GET
    @Path("/getCOBieProcessDataRequestById")
    COBieProcessDataRequest getCOBieProcessDataRequestById(
            @QueryParam("cobieProcessDataRequestId") String cobieProcessDataRequestId);

    @POST
    @Path("/updateStatus")
    COBieProcessDataRequest updateStatus(@QueryParam("cobieProcessDataRequestId") String cobieProcessDataRequestId,
            String newStatus);

    @GET
    @Path("/deleteRequest")
    void deleteRequest(@QueryParam("cobieProcessDataRequestId") String cobieProcessDataRequestId);

    @POST
    @Path("/addCOBieProcessDataRequestInformationMessage")
    COBieProcessDataRequest addCOBieProcessDataRequestInformationMessage(
            @QueryParam("cobieProcessDataRequestId") String cobieProcessDataRequestId, String message);

    @POST
    @Path("/addCOBieProcessDataRequestDiagnosticMessage")
    COBieProcessDataRequest addCOBieProcessDataRequestDiagnosticMessage(
            @QueryParam("cobieProcessDataRequestId") String cobieProcessDataRequestId, String message);

    @POST
    @Path("/addCOBieProcessDataRequestErrorMessage")
    COBieProcessDataRequest addCOBieProcessDataRequestErrorMessage(
            @QueryParam("cobieProcessDataRequestId") String cobieProcessDataRequestId, String message);
}
