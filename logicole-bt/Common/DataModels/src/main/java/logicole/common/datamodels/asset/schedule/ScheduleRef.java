package logicole.common.datamodels.asset.schedule;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ScheduleRef extends ReferenceObject {
    public String scheduleIdentifier;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ScheduleRef that = (ScheduleRef) o;
        return Objects.equals(scheduleIdentifier, that.scheduleIdentifier);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), scheduleIdentifier);
    }
}
