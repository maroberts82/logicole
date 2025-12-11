package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class AssetGroupRef extends ReferenceObject {
    public String assetGroupName;
    public ERiskFactor riskFactor;

    public AssetGroupRef() {}

    public AssetGroupRef(String id, String groupName, ERiskFactor riskFactor) {
        this.id = id;
        this.assetGroupName = groupName;
        this.riskFactor = riskFactor;

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AssetGroupRef that = (AssetGroupRef) o;
        return Objects.equals(assetGroupName, that.assetGroupName) && riskFactor == that.riskFactor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), assetGroupName, riskFactor);
    }
}
