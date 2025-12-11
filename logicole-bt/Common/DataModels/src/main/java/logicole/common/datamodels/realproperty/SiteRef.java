package logicole.common.datamodels.realproperty;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class SiteRef extends ReferenceObject {
    public String rpsuid;
    public String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SiteRef siteRef = (SiteRef) o;
        return Objects.equals(rpsuid, siteRef.rpsuid) && Objects.equals(name, siteRef.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), rpsuid, name);
    }
}
