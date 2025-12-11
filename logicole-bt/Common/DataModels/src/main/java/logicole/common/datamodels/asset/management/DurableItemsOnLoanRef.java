package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.catalog.CatalogRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class DurableItemsOnLoanRef extends ReferenceObject {
    public Boolean isRenewed;
    public CatalogRef catalogRef;
    MedicalEquipmentAssetLoanRef equipmentLoanRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DurableItemsOnLoanRef that = (DurableItemsOnLoanRef) o;
        return Objects.equals(isRenewed, that.isRenewed) && Objects.equals(catalogRef, that.catalogRef) && Objects.equals(equipmentLoanRef, that.equipmentLoanRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), isRenewed, catalogRef, equipmentLoanRef);
    }
}
