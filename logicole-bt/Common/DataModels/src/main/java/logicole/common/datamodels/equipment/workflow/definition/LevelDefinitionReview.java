package logicole.common.datamodels.equipment.workflow.definition;

public class LevelDefinitionReview {
    public String elementName;
    public String roleId;
    public String reviewDisplayName;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        LevelDefinitionReview that = (LevelDefinitionReview) o;

        if (elementName != null ? !elementName.equals(that.elementName) : that.elementName != null)
            return false;
        if (roleId != null ? !roleId.equals(that.roleId) : that.roleId != null) return false;
        if (reviewDisplayName != null ? reviewDisplayName.equals(that.reviewDisplayName) : that.reviewDisplayName == null)
            return false;
        return true;
    }

    @Override
    public int hashCode() {
        int result = elementName != null ? elementName.hashCode() : 0;
        result = 31 * result + (roleId != null ? roleId.hashCode() : 0);
        result = 31 * result + (reviewDisplayName != null ? reviewDisplayName.hashCode() : 0);
        return result;
    }
}
