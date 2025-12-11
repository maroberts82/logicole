package logicole.common.datamodels.organization;
import logicole.common.datamodels.user.RoleRef;

import java.util.List;
import java.util.Objects;

public class EngagementModelDefinition {
    public EEngagementModel eEngagementModel;
    public List<RoleRef> roleRefs;

    public EngagementModelDefinition() {}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EngagementModelDefinition that = (EngagementModelDefinition) o;
        return eEngagementModel == that.eEngagementModel && Objects.equals(roleRefs, that.roleRefs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eEngagementModel, roleRefs);
    }
}
