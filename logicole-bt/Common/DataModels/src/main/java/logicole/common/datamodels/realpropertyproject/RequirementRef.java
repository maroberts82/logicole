package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.ref.ReferenceObject;
import java.util.Objects;

public class RequirementRef extends ReferenceObject {
    public String requirementNumber;
    public String title;
    public String siteDodaac;
    public String packageRefId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        RequirementRef that = (RequirementRef) o;
        return Objects.equals(requirementNumber, that.requirementNumber) && Objects.equals(title, that.title) && Objects.equals(siteDodaac, that.siteDodaac) && Objects.equals(packageRefId, that.packageRefId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), requirementNumber, title, siteDodaac, packageRefId);
    }
}
