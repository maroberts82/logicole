package logicole.common.datamodels.filemanager;

import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.Objects;

public class FileRef extends ReferenceObject {
    public String fileId;
    public Long fileSize;
    @LcJsonFormatDate
    public Date uploadDateTime;
    public String uploadedBy;
    public String uploadedByName;
    public String uploadedFileName;
    public String filePath;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FileRef fileRef = (FileRef) o;
        return Objects.equals(fileId, fileRef.fileId) && Objects.equals(fileSize, fileRef.fileSize) && Objects.equals(uploadDateTime, fileRef.uploadDateTime) && Objects.equals(uploadedBy, fileRef.uploadedBy) && Objects.equals(uploadedByName, fileRef.uploadedByName) && Objects.equals(uploadedFileName, fileRef.uploadedFileName) && Objects.equals(filePath, fileRef.filePath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), fileId, fileSize, uploadDateTime, uploadedBy, uploadedByName, uploadedFileName, filePath);
    }
}
