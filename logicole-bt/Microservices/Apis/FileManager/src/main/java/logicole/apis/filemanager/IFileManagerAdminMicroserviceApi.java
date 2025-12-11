package logicole.apis.filemanager;

import logicole.common.api.IConfigurationMicroserviceApi;
import logicole.common.datamodels.filemanager.CommonUploadedFile;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.general.exception.ApplicationException;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFileManagerAdminMicroserviceApi extends IConfigurationMicroserviceApi {

    @POST
    @Path("/uploadManaged")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.APPLICATION_JSON)
    FileManager uploadManaged(@QueryParam("uploadFileName") String uploadFileName,
                              @QueryParam("nodeRefId") String nodeRefId,
                              InputStream fileStream) throws ApplicationException;

    @POST
    @Path("/uploadManaged")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.APPLICATION_JSON)
    FileManager uploadManaged(@QueryParam("uploadFileName") String uploadFileName,
                              @QueryParam("nodeRefId") String nodeRefId,
                              byte[] fileContent) throws ApplicationException;

    @POST
    @Path("/uploadManagedWithCustomValues")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.APPLICATION_JSON)
    FileManager uploadManagedWithCustomValues(@QueryParam("uploadFileName") String uploadFileName,
                                              @QueryParam("nodeRefId") String nodeRefId,
                                              @QueryParam("uploadedByUserId") String uploadedByUserId,
                                              @QueryParam("uploadedDateTime") Date uploadedDateTime,
                                              byte[] fileContent) throws ApplicationException;

    @POST
    @Path("/uploadUnmanaged")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.APPLICATION_JSON)
    FileManager uploadUnmanaged(@QueryParam("relativeFilePath") String relativeFilePath,
                                @QueryParam("uploadFileName") String uploadFileName,
                                @QueryParam("nodeRefId") String nodeRefId,
                                InputStream fileStream)
            throws ApplicationException;

    @POST
    @Path("/updateUnmanaged")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.APPLICATION_JSON)
    FileManager updateUnmanaged(@QueryParam("relativeFilePath") String relativeFilePath,
                                @QueryParam("uploadFileName") String uploadFileName,
                                @QueryParam("nodeRefId") String nodeRefId,
                                InputStream byteStream)
            throws ApplicationException;

    @POST
    @Path("/copyUnmanaged")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.APPLICATION_JSON)
    FileManager copyUnmanaged(@QueryParam("srcRelativeFilePath") String srcRelativeFilePath,
                              @QueryParam("uploadFileName") String uploadFileName,
                              @QueryParam("nodeRefId") String nodeRefId,
                              @QueryParam("tgtRelativeFilePath") String tgtRelativeFilePath)
            throws ApplicationException;

    @GET
    @Path("/uploadUnmanagedFile")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    FileManager uploadUnmanagedFile(@QueryParam("nfsShareFileName") String nfsShareFileName,
                                    @QueryParam("relativeFilePath") String relativeFilePath,
                                    @QueryParam("nodeRefId") String nodeRefId) throws ApplicationException;

    @GET
    @Path("/uploadUnmanagedFileWithName")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    FileManager uploadUnmanagedFileWithName(@QueryParam("nfsShareFileName") String nfsShareFileName,
                                            @QueryParam("relativeFilePath") String relativeFilePath,
                                            @QueryParam("fileName") String fileName,
                                            @QueryParam("nodeRefId") String nodeRefId) throws ApplicationException;

    @GET
    @Path("/download")
    @Consumes(MediaType.TEXT_PLAIN)
    CommonUploadedFile download(@QueryParam("fileId") String fileId) throws ApplicationException;

    @GET
    @Path("/getFileContents")
    @Consumes(MediaType.TEXT_PLAIN)
    Byte[] getFileContents(@QueryParam("fileId") String fileId) throws ApplicationException, IOException;

    @GET
    @Path("/getUnmanagedFileType")
    @Consumes(MediaType.TEXT_PLAIN)
    String getUnmanagedFileType(@QueryParam("relativeFilePath") String relativeFilePath) throws ApplicationException;

    @GET
    @Path("/getUnmanagedFileContents")
    @Consumes(MediaType.TEXT_PLAIN)
    Byte[] getUnmanagedFileContents(@QueryParam("relativePath") String relativePath) throws ApplicationException, IOException;

    @GET
    @Path("/getEmailBodyString")
    @Consumes(MediaType.TEXT_PLAIN)
    String getEmailBodyString(@QueryParam("success") boolean success) throws ApplicationException;

    @GET
    @Path("/getFileContentsAsPrimitveByte")
    @Consumes(MediaType.TEXT_PLAIN)
    byte[] getFileContentsAsPrimitiveByte(@QueryParam("fileId") String fileId) throws ApplicationException, IOException;

    @GET
    @Path("/removeFile")
    Boolean removeFile(@QueryParam("fileId") String fileId) throws ApplicationException, IOException;

    @GET
    @Path("/removeFileUnmanaged")
    Boolean removeFileUnmanaged(@QueryParam("fileId") String fileId) throws ApplicationException, IOException;

    @POST
    @Path("/removeFilesManaged")
    Integer removeFilesManaged(List<String> fileIds) throws IOException;

    @POST
    @Path("/removeFilesManagedByNodeAndDate")
    Integer removeFilesManagedByNodeAndDate(
            @NotNull @QueryParam("nodeId") String nodeId,
            @NotNull @QueryParam("startDate") Date startDate,
            @QueryParam("endDate") Date endDate, List<String> userProfileIds) throws IOException;

    @GET
    @Path("/base64Download")
    @Consumes(MediaType.TEXT_PLAIN)
    CommonUploadedFile base64Download(@QueryParam("fileId") String fileId) throws ApplicationException, IOException;

    @GET
    @Path("/getFileInfo")
    FileManager getFileInfo(@QueryParam("fileId") String fileId);

    @GET
    @Path("/getUnmanagedFileInfo")
    FileManager getUnmanagedFileInfo(@QueryParam("relativePath") String relativePath, @QueryParam("uploadedFileName") String uploadedFileName) throws ApplicationException;

    @GET
    @Path("/getRelatedUnmanagedFileInfo")
    List<FileManager> getRelatedUnmanagedFileInfo(@QueryParam("relativePath") String relativePath) throws ApplicationException;

    @GET
    @Path("/getMaxPostSize")
    Integer getMaxPostSize() throws ApplicationException;

    @GET
    @Path("/getForbiddenFileExtensions")
    List<String> getForbiddenFileExtensions() throws ApplicationException;

    @GET
    @Path("/getFileRefById")
    FileRef getFileRefById(@NotNull @QueryParam("fileId") String fileId);

    @POST
    @Path("/getFileRefsByIds")
    List<FileRef> getFileRefsByIds(List<String> fileIds);

}
