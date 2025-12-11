package logicole.servers.filemanager.utils;

import logicole.common.datamodels.filemanager.FileManager;

public class UploadedFile {

    private java.io.File file;
    private FileManager managedFile;
    private String base64FileString;

    public UploadedFile(java.io.File file, FileManager fileManager) {
        this.file = file;
        this.managedFile = fileManager;
        this.base64FileString = null;
    }

    public UploadedFile(String file, FileManager fileManager) {
        this.file = null;
        this.managedFile = fileManager;
        this.base64FileString = file;
    }

    public java.io.File getFile() {
        return file;
    }
    public String getBase64FileString() {
        return base64FileString;
    }
    public FileManager getManagedFile() {
        return managedFile;
    }
}


