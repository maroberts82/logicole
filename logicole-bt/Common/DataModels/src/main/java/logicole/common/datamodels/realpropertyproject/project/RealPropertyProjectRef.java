package logicole.common.datamodels.realpropertyproject.project;

        import logicole.common.datamodels.ref.ReferenceObject;

        import java.util.Objects;

public class RealPropertyProjectRef extends ReferenceObject {
    public String projectNumber;
    public String title;
    public String siteDodaac;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        RealPropertyProjectRef that = (RealPropertyProjectRef) o;
        return Objects.equals(projectNumber, that.projectNumber) && Objects.equals(title, that.title) && Objects.equals(siteDodaac, that.siteDodaac);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), projectNumber, title, siteDodaac);
    }
}