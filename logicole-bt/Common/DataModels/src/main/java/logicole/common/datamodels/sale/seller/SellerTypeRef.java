package logicole.common.datamodels.sale.seller;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class SellerTypeRef extends ReferenceObject {
    public String id;
    public String sellerType;
    public String sellerTypeDescription;
    public boolean isExternal;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SellerTypeRef that = (SellerTypeRef) o;
        return isExternal == that.isExternal && Objects.equals(id, that.id) && Objects.equals(sellerType, that.sellerType) && Objects.equals(sellerTypeDescription, that.sellerTypeDescription);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id, sellerType, sellerTypeDescription, isExternal);
    }
}
