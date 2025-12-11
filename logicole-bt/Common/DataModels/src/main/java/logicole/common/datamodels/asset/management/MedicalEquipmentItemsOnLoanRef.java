package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class MedicalEquipmentItemsOnLoanRef extends ReferenceObject {
    public Boolean isRenewed;
    public AssetRef assetRef;
    public MedicalEquipmentAssetLoanRef equipmentLoanRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MedicalEquipmentItemsOnLoanRef that = (MedicalEquipmentItemsOnLoanRef) o;
        return Objects.equals(isRenewed, that.isRenewed) && Objects.equals(assetRef, that.assetRef) && Objects.equals(equipmentLoanRef, that.equipmentLoanRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), isRenewed, assetRef, equipmentLoanRef);
    }
}
