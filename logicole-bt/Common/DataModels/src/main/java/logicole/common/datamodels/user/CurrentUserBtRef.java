package logicole.common.datamodels.user;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class CurrentUserBtRef extends ReferenceObject {
    public String fullName;
    public String pkiDn;
    public String currentOrgId;
    public String orgTypeId;
    public String correlationId;
    public OrganizationRef organizationRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CurrentUserBtRef that = (CurrentUserBtRef) o;
        return Objects.equals(fullName, that.fullName) && Objects.equals(pkiDn, that.pkiDn) && Objects.equals(currentOrgId, that.currentOrgId) && Objects.equals(orgTypeId, that.orgTypeId) && Objects.equals(correlationId, that.correlationId) && Objects.equals(organizationRef, that.organizationRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), fullName, pkiDn, currentOrgId, orgTypeId, correlationId, organizationRef);
    }
}
