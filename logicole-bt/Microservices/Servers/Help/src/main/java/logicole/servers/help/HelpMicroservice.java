package logicole.servers.help;

import logicole.apis.help.IHelpMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.help.*;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.servers.Microservice;
import logicole.servers.help.business.*;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class HelpMicroservice extends Microservice implements IHelpMicroserviceApi {

    @Inject
    private HelpManager helpManager;
    @Inject
    private HelpCenterImportManager helpCenterImportManager;
    @Inject
    private HelpCenterExportManager helpCenterExportManager;
    @Inject
    private ContentPackageManager contentPackageManager;
    @Inject
    private ContextMapManager contextMapManager;
    @Inject
    JSONUtil jsonUtil;

    public HelpMicroservice() {
        super("Help");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = helpManager;
    }

    @Override
    public CurrentUserBtRef getCurrentUser() {
    	return helpManager.getCurrentUser();
    }

    @Override
    public int getCacheSizeLimit() { return helpManager.getCacheSizeLimit(); }

    @Override
    public int getCullingAgeThresholdMin() { return helpManager.getCullingAgeThresholdMin(); }

    @Override
    public HealthCheckResult checkHealth() {
        return helpManager.checkHealth();
    }



    @Override
    public List<Release> getReleaseList() {
        return helpManager.getReleaseList();
    }

    @Override
    public List<Release> updateReleaseList(List<Release> releaseList) {
        return helpManager.updateReleaseList(releaseList);
    }



    @Override
    public List<HelpAsset> getHelpAssetVersions(String assetId) {
        return helpManager.getHelpAssetVersions(assetId);
    }

    @Override
    public List<HelpAsset> getHelpAssetList(HelpSearchCriteria searchCriteria) {
        return helpManager.getHelpAssetList(searchCriteria);
    }

    @Override
    public HelpAsset saveHelpAsset(HelpAsset helpAsset) {
        return helpManager.saveHelpAsset(helpAsset);
    }

    @Override
    public HelpAsset deleteHelpAsset(HelpAsset helpAsset) {
        return helpManager.deleteHelpAsset(helpAsset);
    }




    @Override
    public List<HelpAssetFormat> getHelpAssetFormatList(HelpSearchCriteria searchCriteria) {
        return helpManager.getHelpAssetFormatList(searchCriteria);
    }

    @Override
    public HelpAssetFormat saveHelpAssetFormat(HelpAssetFormat helpAssetFormat) {
        return helpManager.saveHelpAssetFormat(helpAssetFormat);
    }

    @Override
    public HelpAssetFormat deleteHelpAssetFormat(HelpAssetFormat helpAsset) {
        return helpManager.deleteHelpAssetFormat(helpAsset);
    }

    @Override
    public List<HelpContextMap> getHelpContextMapList(String state, boolean exactState, int status) {
    	return helpManager.getHelpContextMapList(state, exactState, status);
    }

    @Override
    public HelpContextMap updateHelpContextMap(HelpContextMap helpContextMap) {
    	return helpManager.updateHelpContextMap(helpContextMap);
    }

    @Override
    public HelpContextMap deleteHelpContextMap(HelpContextMap helpContextMap) {
        return helpManager.deleteHelpContextMap(helpContextMap);
    }

    @Override
    public Integer getMaxUploadSize() {
        return HelpManager.MAX_UPLOAD_SIZE;
    }


    @Override
    public PackageUploadHistory getPackageUploadHistory(String unmanagedFileRoot) {
        return HelpUtilities.getPackageUploadHistory(unmanagedFileRoot, jsonUtil, logger);
    }

    @Override
    public HelpCenterExportSummary getHelpCenterImportedSummary(String unmanagedFileRoot) {
        return helpCenterImportManager.getHelpCenterImportedSummary(unmanagedFileRoot);
    }

    @Override
    public List<HelpCenterExportSummary> getHelpCenterImportOptions(String sharedFileRoot) {
        return helpCenterImportManager.getHelpCenterImportOptions(sharedFileRoot);
    }

    @Override
    public String clearHelpCenterContent(String unmanagedFileRoot, String sharedFileRoot, String key) {
        return helpCenterImportManager.clearHelpCenterContent(unmanagedFileRoot, sharedFileRoot, key);
    }

    @Override
    public String clearUploadHistory(String unmanagedFileRoot, String key) {
        return contentPackageManager.clearUploadHistory(unmanagedFileRoot, key);
    }


    @Override
    public HelpCenterExportSummary exportHelpCenterContent(String unmanagedFileRoot, String sharedFileRoot, HelpCenterExportSummary summary) {
        return helpCenterExportManager.exportHelpCenterContent(unmanagedFileRoot, sharedFileRoot, summary);
    }

    @Override
    public HelpCenterExportSummary importHelpCenterContent(String unmanagedFileRoot, String sharedFileRoot, HelpCenterExportSummary summary) {
        return helpCenterImportManager.importHelpCenterContent(unmanagedFileRoot, sharedFileRoot, summary);
    }

    @Override
    public List<HelpCenterExportSummary> deleteExportedHelpCenterContent(String sharedFileRoot, HelpCenterExportSummary summary) {
        return helpCenterImportManager.deleteExportedHelpCenterContent(sharedFileRoot, summary);
    }

    @Override
    public List<HelpContextMap> getAllHelpContextMaps() {
        return helpManager.getAllHelpContextMaps();
    }

    @Override
    public String uploadContentPackage(String unmanagedFileRoot, HelpCenterRequest hcRequest) {
        contentPackageManager.loadContentPackage(unmanagedFileRoot, hcRequest);
        return "SUCCESS";
    }

    @Override
    public String uploadContextMaps(String unmanagedFileRoot, HelpCenterRequest hcRequest) {
        contextMapManager.loadContextMaps(unmanagedFileRoot, hcRequest);
        return "SUCCESS";
    }

    @Override
    public PackageUploadSummary initiateUpload(String unmanagedFileRoot, HelpCenterRequest hcRequest) {
        return HelpUtilities.initiateUpload(unmanagedFileRoot, hcRequest, jsonUtil, logger);
    }
}
