package logicole.servers.filemanager.business;

import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.NotFoundException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.filemanager.dao.FileManagerFileDao;
import logicole.servers.filemanager.utils.NamingUtil;
import logicole.servers.filemanager.utils.UploadedFile;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.BadRequestException;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;


@ApplicationScoped
public class FileManagerAdminManager extends BaseManager {

    private static final String PATH_DELIMITER = java.io.File.separator;
    private static final String UPLOADING = "uploading";
    private static final String RECORDS_FOR = " file records for '";
    private static final String BYTES = " bytes";

    @Inject
    private FileManagerFileDao fileManagerFileDao;
    @Inject
    private ConfigurationManagerFactory configurationManagerFactory;
    @Inject
    private NamingUtil namingUtil;
    @Inject
    private FileUtil fileUtil;
    @Inject
    private FileConfigurationManager fileConfigurationManager;


    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = fileManagerFileDao;
        fileConfigurationManager = configurationManagerFactory.buildConfigurationManager();
    }

    private void writeFile(@NotNull byte[] content, String dirPath, String uploadingPath, String filename) {
        Path fullUploadingDirectoryPath = null;
        try {
            Path directoryPath = Paths.get(dirPath);
            Path fullPathFilename = Paths.get(dirPath + filename);
            Path uploadingDirectoryPath = Paths.get(uploadingPath);
            fullUploadingDirectoryPath = Paths.get(uploadingDirectoryPath + filename);

            Files.createDirectories(uploadingDirectoryPath);
            Files.createDirectories(directoryPath);

            Files.write(fullUploadingDirectoryPath, content);
            Files.move(fullUploadingDirectoryPath, fullPathFilename);
        } catch (IOException ioe) {
            try {
                if (fullUploadingDirectoryPath != null && fullUploadingDirectoryPath.toFile().exists()) {
                    Files.delete(fullUploadingDirectoryPath);
                }
            } catch (IOException ignore) {
                // just making sure we try to clean up
                logger.warn("attempted cleanup of file failed - " + fullUploadingDirectoryPath);
            }
            String msg = String.format("Unable to create file %s%s - Reason - %s", dirPath, filename, ioe.getMessage());
            throw new ApplicationException(msg, ioe);
        }
    }

    private void overwriteFile(@NotNull byte[] content, String dirPath, String filename) {
        try {
            Path directoryPath = Paths.get(dirPath);
            Path fullPathFilename = Paths.get(dirPath + filename);

            if (!directoryPath.toFile().exists()) {
                throw new ApplicationException("Unable to overwrite file.  File does not exist: " + dirPath + filename);
            }

            Files.write(fullPathFilename, content);
        } catch (IOException ioe) {
            throw new ApplicationException("Unable to overwrite file " + dirPath + filename);
        }
    }

    public FileManager createNewFileManagerFile(FileManager file, String filePath, Integer hash, String nodeRefId) {
        return createNewFileManagerFile(
                file, filePath, hash, nodeRefId, requestData.getCurrentUserRef().getId(), null);
    }

    public FileManager createNewFileManagerFile(FileManager file,
                                                String filePath,
                                                Integer hash,
                                                String nodeRefId,
                                                String uploadedByUserId,
                                                Date uploadedDateTime) {
        byte[] content = null;

        FileManager request = new FileManager();
        request.fileHash = hash;
        request.uploadedFileName = file.uploadedFileName;
        request.fileSize = file.fileSize;
        request.filePath = filePath;
        request.nodeId = nodeRefId;
        request.uploadedBy = uploadedByUserId;

        Date currentDateTime = new Date();
        if (uploadedDateTime != null) {
            if (uploadedDateTime.after(currentDateTime)) {
                throw new ValidationException("Custom uploadedDateTime cannot be in the future");
            }
            request.uploadDateTime = uploadedDateTime;
        } else {
            request.uploadDateTime = currentDateTime;
        }

        request.isManaged = file.isManaged;
        request.content = content;
        fileManagerFileDao.insert(request);

        return request;
    }

    void createDirectories(String filePath) {
        if (filePath == null) {
            throw new FatalProcessingException("Path for file is null");
        }
        String dirPath = FilenameUtils.getFullPath(filePath);
        java.io.File directoryFile = new java.io.File(dirPath);
        if (!directoryFile.exists() || !directoryFile.isDirectory()) {
            directoryFile.mkdirs();
        }
    }

    public String getRootFilePath(boolean isManaged) {
        String retVal = null;
        if (isManaged) {
            retVal = this.fileConfigurationManager.getFileRepoManagedPath();
        } else {
            retVal = this.fileConfigurationManager.getFileRepoUnmanagedPath();
        }
        return retVal;
    }

    public UploadedFile getUploadedFile(@NotNull String fileId) {
        FileManager managedFile = null;

        if (ObjectId.isValid(fileId)) {
            managedFile = fileManagerFileDao.findById(fileId);
        }

        UploadedFile responseFile = null;

        if (managedFile != null) {
            java.io.File file = new java.io.File(getRootFilePath(managedFile.isManaged) + managedFile.filePath);
            responseFile = new UploadedFile(file, managedFile);
        }
        return responseFile;
    }

    public Boolean removeFile(@NotNull String fileId) throws IOException {
        FileManager fileManager = fileManagerFileDao.findById(fileId);

        if (fileManager == null) {
            throw new NotFoundException("File was not found");
        }

        Path pathString = Paths.get(getRootFilePath(fileManager.isManaged) + fileManager.filePath);
        Files.deleteIfExists(pathString);

        fileManagerFileDao.delete(fileManager);
        return true;
    }

    public Boolean removeFileUnmanaged(@NotNull String fileId) throws IOException {
        FileManager fileManager = fileManagerFileDao.findById(fileId);

        if (fileManager == null) {
            throw new NotFoundException("File was not found");
        } else {
            deleteFile(false, fileManager);
        }
        return true;
    }

    public Integer removeFilesManaged(List<String> fileIds) throws IOException {
        List<FileManager> fileManagers = fileManagerFileDao.findByIds(fileIds);
        for (FileManager fileManager : fileManagers) {
            deleteFile(true, fileManager);  // performs  hard-delete
        }
        return fileManagers.size();
    }

    public Integer removeFilesManagedByNodeAndDate(String nodeId, Date startDate, Date endDate, List<String> userProfileIds) throws IOException {
        List<FileManager> fileManagers = fileManagerFileDao.findFilesByNodeDateUser(nodeId, startDate, endDate, userProfileIds);
        for (FileManager fileManager : fileManagers) {
            deleteFile(true, fileManager);  // performs  hard-delete
        }
        return fileManagers.size();
    }

    private void deleteFile(boolean physicalDelete, FileManager fileManager) throws IOException {
        var pathString = Paths.get(getRootFilePath(fileManager.isManaged) + fileManager.filePath);
        if (pathString.toFile().exists()) {
            Files.delete(pathString);
        }
        fileManagerFileDao.delete(fileManager, physicalDelete);
    }

    public UploadedFile getBase64ManagedFile(@NotNull String fileId) throws IOException {

        FileManager managedFile = fileManagerFileDao.findById(fileId);
        UploadedFile retVal = null;

        if (managedFile != null) {
            String absolutePathname = getRootFilePath(managedFile.isManaged) + java.io.File.separator + managedFile.filePath;
            absolutePathname = cleanPath(absolutePathname);
            java.io.File file = new java.io.File(absolutePathname);

            byte[] bytes = fileUtil.readFileToByteArray(file);
            String b64Img = fileUtil.base64EncodeString(bytes);
            retVal = new UploadedFile(b64Img, managedFile);
        } else {
            throw new FileNotFoundException();
        }
        return retVal;
    }

    public String getEmailBodyString(boolean success) {
        String emailBodyString = "";
        try {
            if (success) {
                emailBodyString = fileUtil.getClasspathFileString("AuthoritativeDataSuccessUpload.html");
            } else {
                emailBodyString = fileUtil.getClasspathFileString("AuthoritativeDataFailUpload.html");
            }
        } catch (Exception e) {
            throw new ApplicationException("Could not load email template");
        }

        return emailBodyString;
    }

    public FileManager getFileInfo(@NotNull String fileId) {
        return fileManagerFileDao.findById(fileId);
    }

    public List<FileManager> getRelatedUnmanagedFileInfo(String relativePath) {
        String cleanPath = cleanPath(relativePath);
        String cleanPath2 = cleanPath.replaceAll("\\\\", "\\\\\\\\");
        return fileManagerFileDao.findByUploadedFilePath(cleanPath2);
    }

    public String getUnmanagedFileType(String relativeFilePath) {
        String cleanRelativePath = cleanPath(relativeFilePath);
        String absoluteFilePath = this.fileConfigurationManager.getFileRepoUnmanagedPath() + PATH_DELIMITER
                + cleanRelativePath;
        String cleanedFilePath = cleanPath(absoluteFilePath);
        Path filePath = Paths.get(cleanedFilePath);
        try {
            return (Files.probeContentType(filePath));
        } catch (IOException ex) {
            throw new ApplicationException("Unable to identify file type for '" + relativeFilePath + "'");
        }
    }

    public FileManager getUnmanagedFileInfo(@NotNull String relativeFilePath, String uploadedFileName) {
        String relativeFilePathName = (uploadedFileName == null) ? relativeFilePath : relativeFilePath + PATH_DELIMITER + uploadedFileName;
        relativeFilePathName = cleanPath(relativeFilePathName);
        List<FileManager> list = fileManagerFileDao.findByUploadedFileName(relativeFilePathName);
        if (list.isEmpty()) {
            return new FileManager();
        } else if (list.size() > 1) {
            throw new ApplicationException("Unable to identify file for path.  Identified " + list.size() + RECORDS_FOR + relativeFilePathName + "'");
        }
        return list.get(0);
    }

    public Integer getMaxPostSize() {
        return this.fileConfigurationManager.getMaxPostSize();
    }

    public List<String> getForbiddenFileExtensions() {
        return this.fileConfigurationManager.getForbiddenFileExtensions();
    }

    public FileRef getFileRefById(String fileId) {
        FileRef fileRef = null;
        FileManager file = this.fileManagerFileDao.findById(fileId);
        if (file != null) {
            fileRef = new FileRef();
            fileRef.id = file.getId();
            fileRef.fileId = file.getId();
            fileRef.fileSize = file.fileSize;
            fileRef.filePath = file.filePath;
            fileRef.uploadDateTime = file.uploadDateTime;
            fileRef.uploadedBy = file.uploadedBy;
            fileRef.uploadedFileName = file.uploadedFileName;
        }
        return fileRef;
    }

    public List<FileRef> getFileRefsByIds(List<String> fileIds) {
        List<FileManager> files = this.fileManagerFileDao.findByIds(fileIds);
        ArrayList<FileRef> fileRefs = new ArrayList<>();
        files.forEach(file -> {
            FileRef fileRef = new FileRef();
            // TODO add fileRef.id and fileRef.filePath (?)
            fileRef.fileId = file.getId();
            fileRef.fileSize = file.fileSize;
            fileRef.uploadDateTime = file.uploadDateTime;
            fileRef.uploadedBy = file.uploadedBy;
            fileRef.uploadedFileName = file.uploadedFileName;
            fileRefs.add(fileRef);
        });
        return fileRefs;
    }

    public FileManager uploadManaged(String uploadedFileName, String nodeRefId, InputStream inputStream) {
        verifyFileName(uploadedFileName);
        byte[] content;
        try {
            content = IOUtils.toByteArray(inputStream);
            return uploadManaged(uploadedFileName, nodeRefId, content);
        } catch (IOException ex) {
            throw new ApplicationException(
                    "Uploaded managed file could not be extracted from request");
        }
    }

    String getUploadingDir(boolean isManaged) {
        String repoDir = getRootFilePath(isManaged);
        return repoDir + java.io.File.separator + UPLOADING;
    }

    public FileManager uploadManaged(String uploadedFileName, String nodeRefId, byte[] content) {
        return uploadManaged(uploadedFileName, nodeRefId, content,  requestData.getCurrentUserRef().getId(), null);
    }

    public FileManager uploadManaged(String uploadedFileName, String nodeRefId, byte[] content, String uploadedByUserId, Date uploadedDateTime) {
        verifyFileName(uploadedFileName);
        validateFileSize(content);

        FileManager savedFile = new FileManager();
        String[] filePathArray = namingUtil.generateUniqueFilePath();

        String repoDir = getRootFilePath(true);
        String filePath = filePathArray[0];
        String fileName = filePathArray[1];
        String absolutePath = repoDir + java.io.File.separator + filePath;
        absolutePath = cleanPath(absolutePath);
        String relativeDirFile = filePath + java.io.File.separator + fileName;
        relativeDirFile = cleanPath(relativeDirFile);

        savedFile.isManaged = true;
        savedFile.uploadedFileName = uploadedFileName;

        Integer hash = Arrays.hashCode(content);

        savedFile.fileSize = (long) content.length;
        String uploadingPath = getUploadingDir(true);
        writeFile(content, absolutePath, uploadingPath, PATH_DELIMITER + fileName);
        savedFile = createNewFileManagerFile(savedFile, relativeDirFile, hash, nodeRefId, uploadedByUserId, uploadedDateTime);

        return savedFile;
    }

    protected void verifyFileName(String filename) {
        List<String> forbiddenList = getForbiddenFileExtensions();

        String extension = FilenameUtils.getExtension(filename);
        if (forbiddenList.contains(extension)) {
            throw new BadRequestException("Invalid file type");
        }
    }

    protected void validateFileSize(byte[] content) {
        if (content.length == 0) {
            throw new ValidationException(
                    "Uploaded file cannot be 0 bytes in length");
        }
        Integer maxUploadSize = getMaxPostSize();
        if (content.length > maxUploadSize) {
            throw new ValidationException(
                    "Uploaded file size exceeds server max POST Size value  of " + maxUploadSize + BYTES);
        }
    }

    public FileManager uploadUnManaged(String uploadedFileName, String nodeRefId, InputStream inputStream, String relativeFilePath) {

        try {
            byte[] content;
            content = IOUtils.toByteArray(inputStream);
            return uploadUnManaged(uploadedFileName, nodeRefId, content, relativeFilePath);
        } catch (IOException ioe) {
            throw new ApplicationException(
                    "Uploaded unmanaged file could not be extracted from request");
        }
    }

    public FileManager copyUnManaged(String uploadedFileName, String srcRelativeFilePath, String tgtRelativeFilePath) {
        String cleanSrcRelativePath = cleanPath(srcRelativeFilePath);
        String absoluteSrcDirPath = this.fileConfigurationManager.getFileRepoUnmanagedPath() +
                PATH_DELIMITER + cleanSrcRelativePath;
        String relativeSrcFilePathName = cleanPath(srcRelativeFilePath + PATH_DELIMITER + uploadedFileName);
        String cleanedSrcFilePathName = cleanPath(absoluteSrcDirPath + PATH_DELIMITER + uploadedFileName);

        String cleanTgtRelativePath = cleanPath(tgtRelativeFilePath);
        String absoluteTgtDirPath = this.fileConfigurationManager.getFileRepoUnmanagedPath() +
                PATH_DELIMITER + cleanTgtRelativePath;
        String relativeTgtFilePathName = cleanPath(tgtRelativeFilePath + PATH_DELIMITER + uploadedFileName);
        String cleanedTgtFullPath = cleanPath(absoluteTgtDirPath);
        String cleanedTgtFilePathName = cleanPath(absoluteTgtDirPath + PATH_DELIMITER + uploadedFileName);

        List<FileManager> list = fileManagerFileDao.findByUploadedFileName(relativeSrcFilePathName);
        if (list.isEmpty()) {
            throw new ApplicationException("Unable to identify file to copy for '" + relativeSrcFilePathName + "'.");
        } else if (list.size() > 1) {
            throw new ApplicationException("Unable to identify file to copy.  Identified " + list.size() + RECORDS_FOR + relativeSrcFilePathName + "'");
        }
        FileManager srcFile = list.get(0);
        FileManager tgtFile = new FileManager();
        tgtFile.isManaged = srcFile.isManaged;
        tgtFile.filePath = relativeTgtFilePathName;
        tgtFile.uploadedFileName = srcFile.uploadedFileName;
        tgtFile.fileHash = srcFile.fileHash;
        tgtFile.nodeId = srcFile.nodeId;
        tgtFile.fileSize = srcFile.fileSize;

        tgtFile = fileManagerFileDao.insert(tgtFile);

        Path tgtPath = Paths.get(cleanedTgtFullPath);
        Path tgtFilePath = Paths.get(cleanedTgtFilePathName);
        Path srcFilePath = Paths.get(cleanedSrcFilePathName);
        try {
            Files.createDirectories(tgtPath);
            Files.copy(srcFilePath, tgtFilePath);
        } catch (IOException ioe) {
            throw new ApplicationException("Unable to copy file from '" + cleanedSrcFilePathName + "' to '" + cleanedTgtFilePathName + "'");
        }

        return tgtFile;
    }

    public FileManager uploadUnManaged(String uploadedFileName, String nodeRefId, byte[] content, String relativeFilePath) {
        String cleanRelativePath = cleanPath(relativeFilePath);
        String absoluteDirPath = this.fileConfigurationManager.getFileRepoUnmanagedPath() + PATH_DELIMITER
                + cleanRelativePath;
        String absoluteFilePath = absoluteDirPath + PATH_DELIMITER + uploadedFileName;
        String cleanedFullPath = cleanPath(absoluteDirPath);
        String cleanedFullFilePath = cleanPath(absoluteFilePath);
        String uploadingPath = getUploadingDir(false);
        String relativeFilePathName = cleanPath(relativeFilePath + PATH_DELIMITER + uploadedFileName);

        Path directoryPath = Paths.get(cleanedFullFilePath);
        if (directoryPath.toFile().exists()) {
            InputStream byteStream = new ByteArrayInputStream(content);
            return updateUnManaged(uploadedFileName, byteStream, relativeFilePath);
        }

        Integer maxFileSize = getMaxPostSize();
        if (content.length > maxFileSize) {
            throw new ApplicationException(
                    "Uploaded file size exceeds server max POST Size value  of " + maxFileSize + BYTES);
        }
        Integer hash = Arrays.hashCode(content);

        FileManager savedFile = new FileManager();
        savedFile.isManaged = false;
        savedFile.uploadedFileName = uploadedFileName;
        savedFile.fileSize = (long) Math.ceil((double) content.length / 1024);

        writeFile(content, cleanedFullPath, uploadingPath, PATH_DELIMITER + uploadedFileName);
        savedFile = createNewFileManagerFile(savedFile, relativeFilePathName, hash, nodeRefId);

        return savedFile;
    }

    public FileManager updateUnManaged(String uploadedFileName, InputStream byteStream, String relativeFilePath) {
        byte[] content;
        try {
            content = IOUtils.toByteArray(byteStream);
        } catch (IOException ioe) {
            throw new ApplicationException("Updated unmanaged file could not be extracted from request");
        }

        verifyFileName(uploadedFileName);
        String cleanRelativePath = cleanPath(relativeFilePath);
        String absoluteDirPath = this.fileConfigurationManager.getFileRepoUnmanagedPath() +
                PATH_DELIMITER + cleanRelativePath;
        String relativeFilePathName = cleanPath(relativeFilePath + PATH_DELIMITER + uploadedFileName);
        String cleanedFullPath = cleanPath(absoluteDirPath);

        Integer maxFileSize = this.getMaxPostSize();
        if (content.length > maxFileSize) {
            throw new ApplicationException("Content size exceeds server max POST Size value  of " + maxFileSize + BYTES);
        }

        long fileSize = (long) Math.ceil((double) content.length / 1024);

        List<FileManager> list = fileManagerFileDao.findByUploadedFileName(relativeFilePathName);
        if (list.isEmpty()) {
            throw new ApplicationException("Unable to identify file to update for '" + relativeFilePathName + "'.");
        } else if (list.size() > 1) {
            throw new ApplicationException("Unable to identify file to update.  Identified " + list.size() + RECORDS_FOR + relativeFilePathName + "'");
        }
        FileManager savedFile = list.get(0);
        savedFile.isManaged = false;
        savedFile.uploadedFileName = uploadedFileName;
        savedFile.fileHash = Arrays.hashCode(content);
        savedFile.fileSize = fileSize;

        overwriteFile(content, cleanedFullPath, PATH_DELIMITER + uploadedFileName);
        savedFile = fileManagerFileDao.save(savedFile);

        return savedFile;
    }

    public FileManager uploadUnManagedFile(String nfsShareFileName, String relativeFilePath, String fileName, String nodeRefId) {
        FileManager file = null;
        try {
            Path filePath = Paths.get(nfsShareFileName);
            try (FileInputStream inputStream = new FileInputStream(nfsShareFileName)) {
                byte[] content;
                content = IOUtils.toByteArray(inputStream);
                file = uploadUnManaged(fileName, nodeRefId, content, relativeFilePath);
            }
        } catch (IOException ex) {
            throw new ApplicationException("Could not upload file " + nfsShareFileName + ". File Not Found.");
        }
        return file;
    }

    public FileManager uploadUnManagedFile(String nfsShareFileName, String relativeFilePath, String nodeRefId) {
        return uploadUnManagedFile(nfsShareFileName, relativeFilePath, Paths.get(nfsShareFileName).getFileName().toString(), nodeRefId);
    }

    protected String cleanPath(String filePath) {
        return FilenameUtils.normalize(filePath);
    }

    public List<Configuration> getAllConfigurations() {
        return this.fileConfigurationManager.getAllConfigurations();
    }

    public Configuration addUpdateConfiguration(Configuration configuration) {
        return this.fileConfigurationManager.addUpdateConfiguration(configuration);
    }

    public Configuration getConfiguration(String id) {
        return this.fileConfigurationManager.getConfiguration(id);
    }

    public Configuration getConfigurationByName(String name) {
        return this.fileConfigurationManager.getConfigurationByName(name);
    }


}
