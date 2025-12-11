package logicole.apis.help;

import io.swagger.annotations.ApiParam;
import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.help.*;
import logicole.common.datamodels.user.CurrentUserBtRef;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/help")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IHelpMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getCurrentUser")
    CurrentUserBtRef getCurrentUser();

    @GET
    @Path("/getCacheSizeLimit")
    int getCacheSizeLimit();

    @GET
    @Path("/getCullingAgeThresholdMin")
    int getCullingAgeThresholdMin();

    @GET
    @Path("/getReleaseList")
    List<Release> getReleaseList();

    @POST
    @Path("/updateReleaseList")
    List<Release> updateReleaseList(@ApiParam(name = "body", hidden = true, required = true) List<Release> releaseList);



    @GET
    @Path("/getHelpAssetVersions")
    List<HelpAsset> getHelpAssetVersions(@QueryParam("assetId") String assetId);

    @POST
    @Path("/getHelpAssetList")
    List<HelpAsset> getHelpAssetList(@ApiParam(name = "body", hidden = true, required = true) HelpSearchCriteria searchCriteria);

    @POST
    @Path("/saveHelpAsset")
    HelpAsset saveHelpAsset(HelpAsset helpAsset);

    @POST
    @Path("/deleteHelpAsset")
    HelpAsset deleteHelpAsset(HelpAsset helpAsset);




    @POST
    @Path("/getHelpAssetFormatList")
    List<HelpAssetFormat> getHelpAssetFormatList(@ApiParam(name = "body", hidden = true, required = true) HelpSearchCriteria searchCriteria);

    @POST
    @Path("/saveHelpAssetFormat")
    HelpAssetFormat saveHelpAssetFormat(HelpAssetFormat helpAssetFormat);

    @POST
    @Path("/deleteHelpAssetFormat")
    HelpAssetFormat deleteHelpAssetFormat(HelpAssetFormat helpAsset);





    @GET
    @Path("/getHelpContextMaps")
    List<HelpContextMap> getHelpContextMapList(@QueryParam("state") String state, @QueryParam("exactState") boolean exactState, @QueryParam("status") int status);

    @POST
    @Path("/updateHelpContextMap")
    HelpContextMap updateHelpContextMap(HelpContextMap helpContextMap);

    @POST
    @Path("/deleteHelpContextMap")
    HelpContextMap deleteHelpContextMap(HelpContextMap helpContextMap);



    @GET
    @Path("/getMaxUploadSize")
    Integer getMaxUploadSize();


    @GET
    @Path("/getPackageUploadHistory")
    PackageUploadHistory getPackageUploadHistory(@QueryParam("unmanagedFileRoot") String unmanagedFileRoot);

    @GET
    @Path("/getHelpCenterImportedSummary")
    HelpCenterExportSummary getHelpCenterImportedSummary(@QueryParam("unmanagedFileRoot") String unmanagedFileRoot);

    @GET
    @Path("/getHelpCenterImportOptions")
    List<HelpCenterExportSummary> getHelpCenterImportOptions(@QueryParam("sharedFileRoot") String sharedFileRoot);

    @POST
    @Path("/clearHelpCenterContent")
    String clearHelpCenterContent(@QueryParam("unmanagedFileRoot") String unmanagedFileRoot, @QueryParam("sharedFileRoot") String sharedFileRoot, @QueryParam("key") String key);

    @POST
    @Path("/clearUploadHistory")
    String clearUploadHistory(@QueryParam("unmanagedFileRoot") String unmanagedFileRoot, @QueryParam("key") String key);

    @POST
    @Path("/exportHelpCenterContent")
    HelpCenterExportSummary exportHelpCenterContent(@QueryParam("unmanagedFileRoot") String unmanagedFileRoot, @QueryParam("sharedFileRoot") String sharedFileRoot, @ApiParam(name = "body", hidden = true, required = true) HelpCenterExportSummary summary);

    @POST
    @Path("/importHelpCenterContent")
    HelpCenterExportSummary importHelpCenterContent(@QueryParam("unmanagedFileRoot") String unmanagedFileRoot, @QueryParam("sharedFileRoot") String sharedFileRoot, @ApiParam(name = "body", hidden = true, required = true) HelpCenterExportSummary summary);

    @POST
    @Path("/deleteExportedHelpCenterContent")
    List<HelpCenterExportSummary> deleteExportedHelpCenterContent(@QueryParam("sharedFileRoot") String sharedFileRoot, HelpCenterExportSummary summary);

    @GET
    @Path("/getAllHelpContextMaps")
    List<HelpContextMap> getAllHelpContextMaps();

    @POST
    @Path("/uploadContentPackage")
    String uploadContentPackage(@QueryParam("unmanagedFileRoot") String unmanagedFileRoot, HelpCenterRequest hcRequest);

    @POST
    @Path("/uploadContextMaps")
    String uploadContextMaps(@QueryParam("unmanagedFileRoot") String unmanagedFileRoot, HelpCenterRequest hcRequest);

    @POST
    @Path("/initiateUpload")
    PackageUploadSummary initiateUpload(@QueryParam("unmanagedFileRoot") String unmanagedFileRoot, HelpCenterRequest hcRequest);
}
