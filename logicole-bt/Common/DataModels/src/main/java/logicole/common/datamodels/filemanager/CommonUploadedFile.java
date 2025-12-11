package logicole.common.datamodels.filemanager;

import java.io.File;

public class CommonUploadedFile {
    private Long fileSize;
    private File file;
    private String uploadedFilename;
    private String base64FileString;

    public CommonUploadedFile() {}

    public CommonUploadedFile(File file, String uploadedFilename) {
        this.base64FileString = null;
        this.file = file;
        this.fileSize = null;
        this.uploadedFilename = uploadedFilename;
    }

    public CommonUploadedFile(String base64FileString, Long fileSize) {
        this.base64FileString = base64FileString;
        this.file = null;
        this.fileSize = fileSize;
        this.uploadedFilename = null;
    }

    public File getFile() {
        return this.file;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public String getUploadedFilename() {
        return uploadedFilename;
    }

    public String getBase64FileString() {
        return base64FileString;
    }
}
