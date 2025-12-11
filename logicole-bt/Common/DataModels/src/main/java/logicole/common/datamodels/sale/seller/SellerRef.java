package logicole.common.datamodels.sale.seller;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class SellerRef extends ReferenceObject {
    public boolean isExternal;
    public String sellerName;
    public String sellerType;
    public boolean isPurchaseCardEligible;

    //TODO  - need to remove it later.
    public String currentNodeId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SellerRef sellerRef = (SellerRef) o;
        return isExternal == sellerRef.isExternal && isPurchaseCardEligible == sellerRef.isPurchaseCardEligible && Objects.equals(sellerName, sellerRef.sellerName) && Objects.equals(sellerType, sellerRef.sellerType) && Objects.equals(currentNodeId, sellerRef.currentNodeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), isExternal, sellerName, sellerType, isPurchaseCardEligible, currentNodeId);
    }
}