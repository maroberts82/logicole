package logicole.gateway.services.help;

import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.general.TreeNode;
import logicole.common.datamodels.help.*;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.Role;
import logicole.gateway.rest.ExternalRestApi;

import java.io.IOException;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.jboss.resteasy.annotations.providers.multipart.PartType;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

@Api(tags = {"Help"})
@ApplicationScoped
@Path("/help")
public class HelpRestApi extends ExternalRestApi<HelpService> {

	@GET
    @Path("/getCurrentUser")
    public CurrentUserBtRef getCurrentUser() {
    	return service.getCurrentUser();
    }

    @GET
    @Path("/getCacheSizeLimit")
    public int getCacheSizeLimit() {
	    return service.getCacheSizeLimit();
    }

    @GET
    @Path("/getCullingAgeThresholdMin")
    public int getCullingAgeThresholdMin() {
        return service.getCullingAgeThresholdMin();
    }

    @GET
    @Path("/getReleaseList")
    public List<Release> getReleaseList() {
        return service.getReleaseList();
    }

    @POST
    @Path("/updateReleaseList")
    public List<Release> updateReleaseList(@ApiParam(name = "body", hidden = true, required = true) List<Release> releaseList) {
	    return service.updateReleaseList(releaseList);
    }

    @POST
    @Path("/getHelpAssetList")
    public List<HelpAsset> getHelpAssetList(@ApiParam(name = "body", hidden = true, required = true) HelpSearchCriteria searchCriteria) {
	    return service.getHelpAssetList(searchCriteria);
    }

    @POST
    @Path("/saveHelpAsset")
    public HelpAsset saveHelpAsset(HelpAsset helpAsset) {
        return service.saveHelpAsset(helpAsset);
    }

    @POST
    @Path("/deleteHelpAsset")
    public HelpAsset deleteHelpAsset(HelpAsset helpAsset) {
        return service.deleteHelpAsset(helpAsset);
    }

    @POST
    @Path("/getHelpAssetFormatList")
    public List<HelpAssetFormat> getHelpAssetFormatList(@ApiParam(name = "body", hidden = true, required = true) HelpSearchCriteria searchCriteria) {
	    return service.getHelpAssetFormatList(searchCriteria);
    }

    @POST
    @Path("/saveHelpAssetFormat")
    public HelpAssetFormat saveHelpAssetFormat(HelpAssetFormat helpAssetFormat) {
        return service.saveHelpAssetFormat(helpAssetFormat);
    }

    @POST
    @Path("/deleteHelpAssetFormat")
    public HelpAssetFormat deleteHelpAssetFormat(HelpAssetFormat helpAssetFormat) {
        return service.deleteHelpAssetFormat(helpAssetFormat);
    }

    @GET
    @Path("/getHelpContextMapList")
    public List<HelpContextMap> getHelpContextMapList(@QueryParam("state") String state, @QueryParam("exactState") boolean exactState, @QueryParam("status") int status) {
    	return service.getHelpContextMapList(state, exactState, status);
    }

    @POST
    @Path("/updateHelpContextMap")
    public HelpContextMap updateHelpContextMap(HelpContextMap helpContextMap) {
    	return service.updateHelpContextMap(helpContextMap);
    }

    @POST
    @Path("/deleteHelpContextMap")
    public HelpContextMap deleteHelpContextMap(HelpContextMap helpContextMap) {
        return service.deleteHelpContextMap(helpContextMap);
    }

    @POST
    @Path("/uploadContentPackage")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @ApiOperation(value = "Import a file", notes = "The return value will be the file ID")
    @ApiImplicitParams(
            {
                    @ApiImplicitParam(value = "Select a file to import",
                            dataType = "java.io.File", name = "file",
                            paramType = "formData", required = true)
            })
    public String uploadContentPackage(@QueryParam("uploadKey") String uploadKey,
                                       @QueryParam("ticket") String ticket,
                                       @QueryParam("appArea") String appArea,
                                       @ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form) {

        return service.uploadContentPackage(uploadKey, ticket, appArea, form);
    }

    @POST
    @Path("/uploadContextMaps")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @ApiOperation(value = "Import a file", notes = "The return value will be the file ID")
    @ApiImplicitParams(
            {
                    @ApiImplicitParam(value = "Select a file to import",
                            dataType = "java.io.File", name = "file",
                            paramType = "formData", required = true)
            })
    public String uploadContextMaps(@QueryParam("uploadKey") String uploadKey,
                                    @QueryParam("ticket") String ticket,
                                    @ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form) {
        return service.uploadContextMaps(uploadKey, ticket, form);
    }

    @GET
    @Path("/getPackageUploadHistory")
    public PackageUploadHistory getPackageUploadHistory() {
        return service.getPackageUploadHistory();
    }

    @GET
    @Path("/getHelpCenterImportedSummary")
    public HelpCenterExportSummary getHelpCenterImportedSummary() {
        return service.getHelpCenterImportedSummary();
    }

    @GET
    @Path("/getHelpCenterImportOptions")
    public List<HelpCenterExportSummary> getHelpCenterImportOptions() {
	    return service.getHelpCenterImportOptions();
    }

    @POST
    @Path("/clearHelpCenterContent")
    public String clearHelpCenterContent(@QueryParam("key") String key) {
        return service.clearHelpCenterContent(key);
    }

    @POST
    @Path("/clearUploadHistory")
    public String clearUploadHistory(@QueryParam("key") String key) {
	   return service.clearUploadHistory(key);
    }

    @POST
    @Path("/exportHelpCenterContent")
    public HelpCenterExportSummary exportHelpCenterContent(@ApiParam(name = "body", hidden = true, required = true) HelpCenterExportSummary summary) {
        return service.exportHelpCenterContent(summary);
    }

    @POST
    @Path("/importHelpCenterContent")
    public HelpCenterExportSummary importHelpCenterContent(@ApiParam(name = "body", hidden = true, required = true) HelpCenterExportSummary summary) {
        return service.importHelpCenterContent(summary);
    }

    @POST
    @Path("/deleteExportedHelpCenterContent")
    public List<HelpCenterExportSummary> deleteExportedHelpCenterContent(HelpCenterExportSummary summary) {
        return service.deleteExportedHelpCenterContent(summary);
    }

    @GET
    @Path("/getAllHelpContextMaps")
    public List<HelpContextMap> getAllHelpContextMaps() {
        return service.getAllHelpContextMaps();
    }


    //
    // Endpoints that rely on other microservices
    //

    @GET
    @Path("/getAllRoles")
    public List<Role> getAllRoles() {
        return service.getAllRoles();
    }

    @GET
    @Path("/getEligibleOrganizations")
    public List<TreeNode<Organization>> getEligibleOrganizations() {
        return service.getEligibleOrganizations();
    }

    @GET
    @Path("/getFileContents")
    public Byte[] getFileContents(@QueryParam("relativePath") String relativePath) {
        return service.getFileContents(relativePath);
    }

    @GET
    @Path("/downloadFile")
    public Response downloadFile(@QueryParam("relativeFilePath") String relativeFilePath, @QueryParam("useFileName") String useFileName) throws IOException {
        return service.downloadFile(relativeFilePath, useFileName);
    }

    @GET
    @Path("/getFileInfo")
    public FileManager getFileInfo(@QueryParam("relativePath") String relativePath, @QueryParam("uploadedFileName") String uploadedFileName) {
        return service.getFileInfo(relativePath, uploadedFileName);
    }

    @GET
    @Path("/getRelatedFiles")
    public List<FileManager> getRelatedFiles(@QueryParam("relativePath") String relativePath) {
        return service.getRelatedFiles(relativePath);
    }

    @GET
    @Path("/getFileContentsBase64")
    @Produces(MediaType.TEXT_PLAIN)
    public String getFileContentsBase64(@QueryParam("relativePath") String relativePath) throws IOException {
        return service.getFileContentsBase64(relativePath);
    }

    @POST
    @Path("/uploadContentFile")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @ApiOperation(value = "Import a file", notes = "The return value will be the file ID")
    @ApiImplicitParams(
            {
                    @ApiImplicitParam(value = "Select a file to import",
                            dataType = "java.io.File", name = "file",
                            paramType = "formData", required = true)
            })
    public String uploadContentFile(@QueryParam("path") String path,
                                    @QueryParam("fileName") String fileName,
                                    @ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form) {

        return service.uploadContentFile(path, fileName, form);
    }

    @POST
    @Path("/updateFileContents")
    @Produces(MediaType.TEXT_PLAIN)
    public String updateFileContents(@QueryParam("filePath") String filePath,
                                     @QueryParam("fileName") String fileName,
                                     @ApiParam(name = "body", hidden = true, required = true) String fileData) {

        return service.updateFileContents(filePath, fileName, fileData);
    }

    @POST
    @Path("/createFile")
    @Produces(MediaType.TEXT_PLAIN)
    public String createFile(@QueryParam("filePath") String filePath,
                             @QueryParam("fileName") String fileName,
                             @ApiParam(name = "body", hidden = true, required = true) String fileData) {

        return service.createFile(filePath, fileName, fileData);
    }

    @POST
    @Path("/copyFileContents")
    @Produces(MediaType.TEXT_PLAIN)
    public String copyFileContents(@QueryParam("srcFilePath") String srcFilePath,
                                   @QueryParam("fileName") String fileName,
                                   @QueryParam("tgtFilePath") String tgtFilePath) {

        return service.copyFileContents(srcFilePath, fileName, tgtFilePath);
    }
}
