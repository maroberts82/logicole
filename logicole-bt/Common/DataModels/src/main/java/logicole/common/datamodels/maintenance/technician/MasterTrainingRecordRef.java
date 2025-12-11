package logicole.common.datamodels.maintenance.technician;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterTrainingRecordRef extends ReferenceObject {
    public String courseNumber;
    public String courseTitle;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MasterTrainingRecordRef that = (MasterTrainingRecordRef) o;
        return Objects.equals(courseNumber, that.courseNumber) && Objects.equals(courseTitle, that.courseTitle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), courseNumber, courseTitle);
    }
}
