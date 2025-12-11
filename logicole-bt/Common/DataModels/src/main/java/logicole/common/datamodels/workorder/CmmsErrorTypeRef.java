package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CmmsErrorTypeRef extends ReferenceObject {
    public String errorType;
    public String description;
    public boolean actionFailed;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CmmsErrorTypeRef that = (CmmsErrorTypeRef) o;
        return actionFailed == that.actionFailed && Objects.equals(errorType, that.errorType) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), errorType, description, actionFailed);
    }
}
