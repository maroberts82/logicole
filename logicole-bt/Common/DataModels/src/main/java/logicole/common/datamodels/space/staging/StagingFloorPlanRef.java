package logicole.common.datamodels.space.staging;

import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.Objects;

public class StagingFloorPlanRef extends ReferenceObject {
    public String fileManagerId;

    @LcJsonFormatDate
    public Date uploadDateTime;
    public String uploadedBy;
    public String uploadedByName;
    public String uploadedFileName;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        StagingFloorPlanRef that = (StagingFloorPlanRef) o;
        return Objects.equals(fileManagerId, that.fileManagerId) && Objects.equals(uploadDateTime, that.uploadDateTime) && Objects.equals(uploadedBy, that.uploadedBy) && Objects.equals(uploadedByName, that.uploadedByName) && Objects.equals(uploadedFileName, that.uploadedFileName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), fileManagerId, uploadDateTime, uploadedBy, uploadedByName, uploadedFileName);
    }
}
