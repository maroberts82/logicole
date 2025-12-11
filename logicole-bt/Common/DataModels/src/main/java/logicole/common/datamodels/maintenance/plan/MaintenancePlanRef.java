package logicole.common.datamodels.maintenance.plan;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenancePlanRef extends ReferenceObject {
    public NomenclatureRef nomenclatureRef;
    public AssetRef assetRef;
    public ItemRef itemRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MaintenancePlanRef that = (MaintenancePlanRef) o;
        return Objects.equals(nomenclatureRef, that.nomenclatureRef) && Objects.equals(assetRef, that.assetRef) && Objects.equals(itemRef, that.itemRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), nomenclatureRef, assetRef, itemRef);
    }
}
