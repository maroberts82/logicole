package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class AssetRef extends ReferenceObject {
    public String identifier;
    public NomenclatureRef nomenclatureRef;
    public FacilityRef facilityRef;
    public ERiskFactor riskFactor;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AssetRef assetRef = (AssetRef) o;
        return Objects.equals(identifier, assetRef.identifier) && Objects.equals(nomenclatureRef, assetRef.nomenclatureRef) && Objects.equals(facilityRef, assetRef.facilityRef) && riskFactor == assetRef.riskFactor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), identifier, nomenclatureRef, facilityRef, riskFactor);
    }
}
