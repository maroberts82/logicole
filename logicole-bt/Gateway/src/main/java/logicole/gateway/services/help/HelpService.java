package logicole.gateway.services.help;

import logicole.apis.help.IHelpMicroserviceApi;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.filemanager.FileManagerConfigQueryOptions;
import logicole.common.datamodels.general.TreeNode;
import logicole.common.datamodels.help.*;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.Role;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.MultiPartFormUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.filemanager.FileManagerAdminService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.user.RoleService;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;


@ApplicationScoped
public class HelpService extends BaseGatewayService<IHelpMicroserviceApi> {
    private static final String SUCCESS = "{\"Success\": true}";
    private static final String ERROR = "{\"Success\": false}";
    private static final String PATH_SEPARATOR = "/";

    @Inject
    FileManagerAdminService fileManagerAdminService;

    @Inject
    OrganizationService organizationService;

    @Inject
    RoleService roleService;

    @Inject
    JmsClient jmsClient;

    @Inject
    JSONUtil jsonUtil;

    @Inject
    private MultiPartFormUtil uploadUtil;

    public HelpService() {
        super("Help");
    }

    public CurrentUserBtRef getCurrentUser() {
    	return microservice.getCurrentUser();
    }

    public int getCacheSizeLimit() {
        return microservice.getCacheSizeLimit();
    }

    public int getCullingAgeThresholdMin() {
        return microservice.getCullingAgeThresholdMin();
    }



    public List<Release> getReleaseList() {
        return microservice.getReleaseList();
    }

    public List<Release> updateReleaseList(List<Release> releaseList) {
        return microservice.updateReleaseList(releaseList);
    }


    public List<HelpAsset> getHelpAssetList(HelpSearchCriteria helpSearchCriteria) {
        return microservice.getHelpAssetList(helpSearchCriteria);
    }

    public HelpAsset saveHelpAsset(HelpAsset helpAsset) {
        return microservice.saveHelpAsset(helpAsset);
    }

    public HelpAsset deleteHelpAsset(HelpAsset helpAsset) {
        return microservice.deleteHelpAsset(helpAsset);
    }



    public List<HelpAssetFormat> getHelpAssetFormatList(HelpSearchCriteria helpSearchCriteria) {
        return microservice.getHelpAssetFormatList(helpSearchCriteria);
    }

    public HelpAssetFormat saveHelpAssetFormat(HelpAssetFormat helpAssetFormat) {
        return microservice.saveHelpAssetFormat(helpAssetFormat);
    }

    public HelpAssetFormat deleteHelpAssetFormat(HelpAssetFormat helpAssetFormat) {
        return microservice.deleteHelpAssetFormat(helpAssetFormat);
    }




    List<HelpContextMap> getHelpContextMapList(String state, boolean exactState, int status) {
    	return microservice.getHelpContextMapList(state, exactState, status);
    }

    public HelpContextMap updateHelpContextMap(HelpContextMap helpContextMap) {
    	return microservice.updateHelpContextMap(helpContextMap);
    }

    public HelpContextMap deleteHelpContextMap(HelpContextMap helpContextMap) {
        return microservice.deleteHelpContextMap(helpContextMap);
    }

    public Integer getMaxUploadSize() {
        return microservice.getMaxUploadSize();
    }


    public PackageUploadHistory getPackageUploadHistory() {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        return microservice.getPackageUploadHistory(unmanagedFileRoot);
    }

    public HelpCenterExportSummary getHelpCenterImportedSummary() {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        return microservice.getHelpCenterImportedSummary(unmanagedFileRoot);
    }

    public List<HelpCenterExportSummary> getHelpCenterImportOptions() {
        String sharedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_SHARED_PATH).value;
        return microservice.getHelpCenterImportOptions(sharedFileRoot);
    }

    public List<HelpContextMap> getAllHelpContextMaps() { return microservice.getAllHelpContextMaps(); }

    public List<HelpCenterExportSummary> deleteExportedHelpCenterContent(HelpCenterExportSummary summary) {
        String sharedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_SHARED_PATH).value;
        return microservice.deleteExportedHelpCenterContent(sharedFileRoot, summary);
    }

    //
    //  Methods that Add messages to the JMS queue
    //

    public String clearHelpCenterContent(String uploadKey) {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;

        HelpCenterRequest hcRequest = new HelpCenterRequest();
        hcRequest.clearAllContent = true;
        hcRequest.uploadKey = uploadKey;
        hcRequest.uploadType = "Clear";

        PackageUploadSummary pkgUploadSummary = this.microservice.initiateUpload(unmanagedFileRoot, hcRequest);
        this.sendHelpCenterRequest(hcRequest);
        return SUCCESS;
    }

    public String clearUploadHistory(String key) {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        return microservice.clearUploadHistory(unmanagedFileRoot, key);
    }

    public String uploadContentPackage(String uploadKey, String ticket, String appArea, MultipartFormDataInput form) {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        InputPart inputPart = uploadUtil.getInputPart(form, "file");
        String uploadedFileName = uploadUtil.getFileName(inputPart.getHeaders());

        HelpCenterRequest hcRequest = new HelpCenterRequest();
        hcRequest.nodeRefId = currentUserBT.getCurrentUser().profile.getId();
        hcRequest.ticket = ticket;
        hcRequest.appArea = appArea;
        hcRequest.uploadKey = uploadKey;
        hcRequest.uploadType = PackageUploadSummary.UPLOAD_CONTENT;
        hcRequest.fileName = uploadedFileName;

        PackageUploadSummary pkgUploadSummary = this.microservice.initiateUpload(unmanagedFileRoot, hcRequest);
        this.uploadUnmanaged(form);
        this.sendHelpCenterRequest(hcRequest);
        return SUCCESS;
    }

    public String uploadContextMaps(String uploadKey, String ticket, MultipartFormDataInput form) {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        InputPart inputPart = uploadUtil.getInputPart(form, "file");
        String uploadedFileName = uploadUtil.getFileName(inputPart.getHeaders());

        HelpCenterRequest hcRequest = new HelpCenterRequest();
        hcRequest.loadContextMaps = true;
        hcRequest.nodeRefId = currentUserBT.getCurrentUser().profile.getId();
        hcRequest.ticket = ticket;
        hcRequest.uploadKey = uploadKey;
        hcRequest.uploadType = PackageUploadSummary.UPLOAD_CONTEXT_MAPS;
        hcRequest.fileName = uploadedFileName;

        PackageUploadSummary pkgUploadSummary = this.microservice.initiateUpload(unmanagedFileRoot, hcRequest);
        this.uploadUnmanaged(form);
        this.sendHelpCenterRequest(hcRequest);
        return SUCCESS;
    }

    public HelpCenterExportSummary exportHelpCenterContent(HelpCenterExportSummary summary) {
        HelpCenterRequest hcRequest = new HelpCenterRequest();
        hcRequest.exportSummary = summary;
        this.sendHelpCenterRequest(hcRequest);
        return summary;
    }

    public HelpCenterExportSummary importHelpCenterContent(HelpCenterExportSummary summary) {
        HelpCenterRequest hcRequest = new HelpCenterRequest();
        hcRequest.importSummary = summary;
        this.sendHelpCenterRequest(hcRequest);
        return summary;
    }

    private void sendHelpCenterRequest(HelpCenterRequest hcRequest) {
        try {
            String jsonDocument = jsonUtil.serialize(hcRequest);
            jmsClient.sendTextMessageToQueue(jsonDocument, "HelpCenterRequest", JmsClient.BUSINESS_EVENT, null);
        } catch (Exception ioe) {
            throw new ApplicationException("Unable to add Help Center clear request to jms queue.");
        }
    }


    //
    //  Method that processes Messages from the JMS queue
    //

    void processHelpCenterRequest(HelpCenterRequest hcRequest) {
        if (hcRequest.clearAllContent) {
            runHelpCenterClear(hcRequest);
        }
        else if (hcRequest.loadContextMaps) {
            runLoadContextMaps(hcRequest);
        }
        else if (!StringUtil.isEmptyOrNull(hcRequest.fileName)) {
            runProcessPackage(hcRequest);
        }
        else if (hcRequest.exportSummary != null) {
            runHelpCenterExport(hcRequest.exportSummary);
        }
        else if (hcRequest.importSummary != null) {
            runHelpCenterImport(hcRequest.importSummary);
        }
    }

    void runHelpCenterClear(HelpCenterRequest hcRequest) {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        String sharedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_SHARED_PATH).value;
        microservice.clearHelpCenterContent(unmanagedFileRoot, sharedFileRoot, hcRequest.uploadKey);
    }

    void runProcessPackage(HelpCenterRequest hcRequest) {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        microservice.uploadContentPackage(unmanagedFileRoot, hcRequest);
    }

    void runHelpCenterExport(HelpCenterExportSummary summary) {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        String sharedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_SHARED_PATH).value;
        microservice.exportHelpCenterContent(unmanagedFileRoot, sharedFileRoot, summary);
    }

    void runHelpCenterImport(HelpCenterExportSummary summary) {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        String sharedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_SHARED_PATH).value;
        microservice.importHelpCenterContent(unmanagedFileRoot, sharedFileRoot, summary);
    }

    void runLoadContextMaps(HelpCenterRequest hcRequest) {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        microservice.uploadContextMaps(unmanagedFileRoot, hcRequest);
    }




    //
    // Methods that relay on other microservices
    //

    public List<Role> getAllRoles() {
        return roleService.getAllRoles();
    }

    public List<TreeNode<Organization>> getEligibleOrganizations() {
        String orgRootId = getOrgRootId();
        List<TreeNode<Organization>> list = new ArrayList<>();
        getOrgChildren(list, orgRootId, 0, 2);
        return list;
    }

    private String getOrgRootId() {
        CurrentUser currentUser = currentUserBT.getCurrentUser();
        String ancestry = currentUser.profile.currentNodeRef.ancestry;
        String[] orgIds = ancestry.split(",");
        for (String orgId : orgIds) {
            if (!orgId.equals("")) {
                return orgId;
            }
        }
        return "";
    }

    private void getOrgChildren(List<TreeNode<Organization>> list, String orgId, int depth, int maxDepth) {
        if (depth >= maxDepth) {
            return;
        }

        List<TreeNode<Organization>> nodes = organizationService.getOrganizationTreeChildren(orgId);
        for (TreeNode<Organization> node : nodes) {
            list.add(node);
            this.getOrgChildren(list, node.id, depth + 1, maxDepth);
        }
    }

    public Byte[] getFileContents(String relativePath) {
        Byte[] byteArray = new Byte[0];
        try{
            relativePath = checkPath(relativePath);

            // If the file does not exist for any reason, the call to getUnmanagedFileContents() will generated
            // an exception. We want to avoid this and let the PT handle this without an exception notification.
            // If there is no FileManager for the path, we can assume the file does not exist.
            FileManager fileManager = fileManagerAdminService.getUnmanagedFileInfo(relativePath, null);
            if (fileManager.filePath == null) {
                this.logger.warn("No fileManager found for path '" + relativePath + "', returning empty string." );
            } else {
                byteArray = fileManagerAdminService.getUnmanagedFileContents(relativePath);
            }

        }
        catch (IOException ex) {
            this.logger.error(ex);
        }
        return byteArray;
    }

    public FileManager getFileInfo(String relativePath, String uploadedFileName) {
        String relativeFilePathName = relativePath + PATH_SEPARATOR + uploadedFileName;
        return fileManagerAdminService.getUnmanagedFileInfo(relativeFilePathName, null);
    }

    public List<FileManager> getRelatedFiles(String relativePath) {
        return fileManagerAdminService.getRelatedUnmanagedFileInfo(relativePath);
    }

    public Response downloadFile(String relativeFilePath, String useFileName) throws IOException {
        String fileType = fileManagerAdminService.getUnmanagedFileType(relativeFilePath);
        Byte[] bytes = fileManagerAdminService.getUnmanagedFileContents(relativeFilePath);
        byte[] byteArray = new byte[bytes.length];

        for(int i = 0; i < bytes.length; i++) {
            byteArray[i] = bytes[i];
        }

        Response.ResponseBuilder response;

        response = Response.ok()
                .header("Content-Disposition", "attachment; filename=" + useFileName)
                .header("Content-Length", byteArray.length)
                .header("Content-Encoding", StandardCharsets.UTF_8)
                .header("Access-Control-Expose-Headers", "Content-Disposition,Content-Type")
                .header("Content-Type", fileType);

        if (fileType == null || fileType.isEmpty()) {
            response.type(MediaType.APPLICATION_OCTET_STREAM_TYPE);
        }
        response.entity(byteArray);

        return response.build();
    }

    public String getFileContentsBase64(String relativePath) throws IOException {
        relativePath = checkPath(relativePath);
        Byte[] contents = fileManagerAdminService.getUnmanagedFileContents(relativePath);
        byte[] bytes = new byte[contents.length];
        int i = 0;
        for (Byte b : contents) {
            bytes[i++] = b;
        }
        return "{\"base64Str\": \"" + Base64.getEncoder().encodeToString(bytes) + "\" }";
    }

    public String uploadContentFile(String path, String fileName, MultipartFormDataInput form) {
        //TODO Consider validating the fileType here, before uploading the file (and throw exception if invalid)
        fileManagerAdminService.uploadUnmanaged(path, fileName, form);
        return SUCCESS;
    }

    public String updateFileContents(String filePath, String fileName, String fileData) {
        //TODO Consider validating the fileType here, before uploading the file (and throw exception if invalid)
        fileManagerAdminService.updateUnmanaged(filePath, fileName, fileData);
        return SUCCESS;
    }

    public String createFile(String filePath, String fileName, String fileData) {
        fileManagerAdminService.createUnmanagedFile(filePath, fileName, fileData);
        return SUCCESS;
    }

    public String copyFileContents(String srcFilePath, String fileName, String tgtFilePath) {
        fileManagerAdminService.copyUnmanaged(srcFilePath, fileName, tgtFilePath);
        return SUCCESS;
    }


    private String uploadUnmanaged(MultipartFormDataInput form) {
        String unmanagedFileRoot = fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH).value;
        this.microservice.getPackageUploadHistory(unmanagedFileRoot);

        InputPart inputPart = uploadUtil.getInputPart(form, "file");
        String uploadedFileName = uploadUtil.getFileName(inputPart.getHeaders());

        String pkgPath = "help" + File.separator + "pkg";
        Path relativeFilePath = Paths.get(pkgPath + File.separator + uploadedFileName);
        Path fullFilePath = Paths.get(unmanagedFileRoot + File.separator + pkgPath + File.separator + uploadedFileName);
        Path fullPath= Paths.get(unmanagedFileRoot + File.separator + pkgPath);
        String cleanRelativePath = cleanPath(relativeFilePath.toString());


        try {
            List<FileManager> fileManagers = fileManagerAdminService.getRelatedUnmanagedFileInfo(cleanRelativePath);

            if (fileManagers.size() > 0) {
                InputStream inputStream = inputPart.getBody(InputStream.class, null);
                byte[] content = IOUtils.toByteArray(inputStream);
                Files.createDirectories(fullPath);
                Files.write(fullFilePath, content);
            } else {
                fileManagerAdminService.uploadUnmanaged(pkgPath, uploadedFileName, form);
            }
        }
        catch (IOException ioe) {
            throw new ApplicationException("Was not able to extract file from request " + uploadedFileName);
        }

        return uploadedFileName;
    }

    private String checkPath(String relativePath) {
        if (File.separator.equals("\\")) {
            String origPath = relativePath;
            relativePath = relativePath.replace("/", "\\");
        }
        return relativePath;
    }

    private String cleanPath(String filePath) {
        return FilenameUtils.normalize(filePath);
    }
}
