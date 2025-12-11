package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmlssHostRef extends ReferenceObject {
    public String dodaac;
    public String hostname;
    public String ip;
    public OrganizationRef organizationRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DmlssHostRef that = (DmlssHostRef) o;
        return Objects.equals(dodaac, that.dodaac) && Objects.equals(hostname, that.hostname) && Objects.equals(ip, that.ip) && Objects.equals(organizationRef, that.organizationRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), dodaac, hostname, ip, organizationRef);
    }
}
