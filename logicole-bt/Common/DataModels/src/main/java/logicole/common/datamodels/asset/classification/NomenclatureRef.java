package logicole.common.datamodels.asset.classification;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class NomenclatureRef extends ReferenceObject {
    public String nomenclatureCode;
    public String nomenclatureText;
    public OrganizationRef managedByNodeRef;

    public NomenclatureRef() {
    }

    public NomenclatureRef(String id, String nomenclatureCode, String nomenclatureText, OrganizationRef managedByNodeRef) {
        this.id = id;
        this.nomenclatureCode = nomenclatureCode;
        this.nomenclatureText = nomenclatureText;
        this.managedByNodeRef = managedByNodeRef;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        NomenclatureRef that = (NomenclatureRef) o;
        return Objects.equals(nomenclatureCode, that.nomenclatureCode) && Objects.equals(nomenclatureText, that.nomenclatureText) && Objects.equals(managedByNodeRef, that.managedByNodeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), nomenclatureCode, nomenclatureText, managedByNodeRef);
    }
}
