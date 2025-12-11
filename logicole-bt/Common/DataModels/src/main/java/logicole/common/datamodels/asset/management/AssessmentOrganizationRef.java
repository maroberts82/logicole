package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class AssessmentOrganizationRef extends ReferenceObject {
    public String assessorName;
    public String divisionName;
    
    public AssessmentOrganizationRef() {}

    public AssessmentOrganizationRef(String id, String name, String division) {
        this.id = id;
        this.assessorName = name;
        this.divisionName = division;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AssessmentOrganizationRef that = (AssessmentOrganizationRef) o;
        return Objects.equals(assessorName, that.assessorName) && Objects.equals(divisionName, that.divisionName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), assessorName, divisionName);
    }
}
