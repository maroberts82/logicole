package logicole.servers.filemanager;

import logicole.apis.filemanager.IFileManagerAdminMicroserviceApi;
import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.filemanager.CommonUploadedFile;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.filemanager.business.FileManagerAdminManager;
import logicole.servers.filemanager.utils.UploadedFile;
import org.apache.commons.io.FileUtils;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class FileManagerAdminMicroservice extends Microservice implements IFileManagerAdminMicroserviceApi {

    @Inject
    private FileManagerAdminManager fileManagerAdminManager;

    public FileManagerAdminMicroservice() {
        super("File Manager Admin");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = fileManagerAdminManager;
    }

    @Override
    public FileManager uploadManaged(String uploadFileName, String nodeRefId, InputStream fileStream) throws ApplicationException {
        return fileManagerAdminManager.uploadManaged(uploadFileName, nodeRefId, fileStream);
    }

    @Override
    public FileManager uploadManaged(String uploadFileName, String nodeRefId, byte[] fileContent) throws ApplicationException {
        return fileManagerAdminManager.uploadManaged(uploadFileName, nodeRefId, fileContent);
    }

    @Override
    public FileManager uploadManagedWithCustomValues(String uploadFileName,
                                                     String nodeRefId,
                                                     String uploadedByUserId,
                                                     Date uploadedDateTime,
                                                     byte[] fileContent) throws ApplicationException {
        return fileManagerAdminManager.uploadManaged(uploadFileName, nodeRefId, fileContent, uploadedByUserId, uploadedDateTime);
    }

    @Override
    public FileManager uploadUnmanaged(String relativeFilePath,
                                       String uploadFileName,
                                       String nodeRefId,
                                       InputStream fileStream) throws ApplicationException {

        FileManager file;
        file = fileManagerAdminManager.uploadUnManaged(uploadFileName, nodeRefId, fileStream, relativeFilePath);
        return file;
    }

    @Override
    public FileManager copyUnmanaged(String srcRelativeFilePath,
                                     String uploadFileName,
                                     String nodeRefId,
                                     String tgtRelativeFilePath) throws ApplicationException {

        FileManager file;
        file = fileManagerAdminManager.copyUnManaged(uploadFileName, srcRelativeFilePath, tgtRelativeFilePath);
        return file;
    }

    @Override
    public FileManager updateUnmanaged(String relativeFilePath,
                                       String uploadFileName,
                                       String nodeRefId,
                                       InputStream byteStream) throws ApplicationException {

        FileManager file;
        file = fileManagerAdminManager.updateUnManaged(uploadFileName, byteStream, relativeFilePath);
        return file;
    }

    @Override
    public FileManager uploadUnmanagedFile(String nfsShareFileName, String relativeFilePath, String nodeRefId) throws ApplicationException {
        return fileManagerAdminManager.uploadUnManagedFile(nfsShareFileName, relativeFilePath, nodeRefId);
    }

    @Override
    public FileManager uploadUnmanagedFileWithName(String nfsShareFileName, String relativeFilePath, String fileName, String nodeRefId) throws ApplicationException {
        return fileManagerAdminManager.uploadUnManagedFile(nfsShareFileName, relativeFilePath, fileName, nodeRefId);
    }


    @Override
    public CommonUploadedFile download(String fileId) {
        CommonUploadedFile commonUploadedFile = null;
        UploadedFile file = fileManagerAdminManager.getUploadedFile(fileId);

        if (file != null) {
            commonUploadedFile = new CommonUploadedFile(file.getFile(), file.getManagedFile().uploadedFileName);
        }

        return commonUploadedFile;
    }

    @Override
    public CommonUploadedFile base64Download(String fileId) throws IOException {
        CommonUploadedFile commonUploadedFile = null;
        UploadedFile uFile = fileManagerAdminManager.getBase64ManagedFile(fileId);

        if (uFile != null) {
            commonUploadedFile = new CommonUploadedFile(uFile.getBase64FileString(), uFile.getManagedFile().fileSize);
        }

        return commonUploadedFile;
    }

    @Override
    public Byte[] getFileContents(String fileId) throws IOException {
        Byte[] contents = null;

        UploadedFile file = fileManagerAdminManager.getUploadedFile(fileId);

        if (file != null) {
            byte[] bytes = FileUtils.readFileToByteArray(file.getFile());
            contents = new Byte[bytes.length];
            int i = 0;
            for (byte b : bytes) {
                contents[i++] = b;
            }
        }
        return contents;
    }

    @Override
    public String getUnmanagedFileType(String relativeFilePath) throws ApplicationException {
        return fileManagerAdminManager.getUnmanagedFileType(relativeFilePath);
    }

    @Override
    public Byte[] getUnmanagedFileContents(String relativePath) throws IOException {
        String path = fileManagerAdminManager.getRootFilePath(false) + relativePath;
        java.io.File file = new java.io.File(path);
        byte[] bytes = FileUtils.readFileToByteArray(file);
        Byte[] contents = new Byte[bytes.length];
        int i = 0;
        for (byte b : bytes) {
            contents[i++] = b;
        }
        return contents;
    }

    @Override
    public byte[] getFileContentsAsPrimitiveByte(String fileId) throws IOException {
        byte[] bytes = null;
        UploadedFile file = fileManagerAdminManager.getUploadedFile(fileId);

        if (file != null) {
            bytes = FileUtils.readFileToByteArray(file.getFile());
        }
        return bytes;
    }

    @Override
    public Boolean removeFile(String fileId) throws IOException {
        return fileManagerAdminManager.removeFile(fileId);
    }

    @Override
    public Boolean removeFileUnmanaged(String fileId) throws IOException {
        return fileManagerAdminManager.removeFileUnmanaged(fileId);
    }

    @Override
    public Integer removeFilesManaged(List<String> fileIds) throws IOException {
        return fileManagerAdminManager.removeFilesManaged(fileIds);
    }

    @Override
    public Integer removeFilesManagedByNodeAndDate(String nodeId, Date startDate, Date endDate, List<String> userProfileIds) throws IOException {
        return fileManagerAdminManager.removeFilesManagedByNodeAndDate(nodeId, startDate, endDate, userProfileIds);
    }

    @Override
    public FileManager getFileInfo(String fileId) {
        return fileManagerAdminManager.getFileInfo(fileId);
    }

    @Override
    public List<FileManager> getRelatedUnmanagedFileInfo(String relativePath) throws ApplicationException {
        return fileManagerAdminManager.getRelatedUnmanagedFileInfo(relativePath);
    }

    @Override
    public FileManager getUnmanagedFileInfo(String relativePath, String uploadedFileName) throws ApplicationException {
        return fileManagerAdminManager.getUnmanagedFileInfo(relativePath, uploadedFileName);
    }

    @Override
    public String getEmailBodyString(boolean success) throws ApplicationException {
        return fileManagerAdminManager.getEmailBodyString(success);
    }

    @Override
    public Integer getMaxPostSize() {
        return fileManagerAdminManager.getMaxPostSize();
    }

    @Override
    public List<String> getForbiddenFileExtensions() {
        return fileManagerAdminManager.getForbiddenFileExtensions();
    }

    @Override
    public List<FileRef> getFileRefsByIds(List<String> fileIds) {
        return fileManagerAdminManager.getFileRefsByIds(fileIds);
    }

    @Override
    public List<Configuration> getAllConfigurations() {
        return fileManagerAdminManager.getAllConfigurations();
    }

    @Override
    public Configuration addUpdateConfiguration(Configuration configuration) {
        return fileManagerAdminManager.addUpdateConfiguration(configuration);
    }

    @Override
    public Configuration getConfiguration(String id) {
        return fileManagerAdminManager.getConfiguration(id);
    }

    @Override
    public FileRef getFileRefById(String fileId) {
        return fileManagerAdminManager.getFileRefById(fileId);
    }

    @Override
    public Configuration getConfigurationByName(String name) {
        return fileManagerAdminManager.getConfigurationByName(name);
    }
}
