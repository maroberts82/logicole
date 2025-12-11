package logicole.common.datamodels.assemblage;

import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class AssemblageItemRef extends ReferenceObject {

    public Integer minimumQuantityAllowance;
    public boolean isCommingled;
    public CommodityCodeRef commodityCodeRef;
    public String expirationType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AssemblageItemRef that = (AssemblageItemRef) o;
        return isCommingled == that.isCommingled && Objects.equals(minimumQuantityAllowance, that.minimumQuantityAllowance) && Objects.equals(commodityCodeRef, that.commodityCodeRef) && Objects.equals(expirationType, that.expirationType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), minimumQuantityAllowance, isCommingled, commodityCodeRef, expirationType);
    }
}
