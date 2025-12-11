package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EnterpriseSourcingRef extends ReferenceObject {
    public String enterpriseSourcingIdentifier;
    public ItemRef itemRef;
    public String sellerProductIdentifier;
    public String nsn;
    public String gtin;

    public EnterpriseSourcingRef() {}

    public EnterpriseSourcingRef(String id, String enterpriseSourcingIdentifier) {
        this.id = id;
        this.enterpriseSourcingIdentifier = enterpriseSourcingIdentifier;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        EnterpriseSourcingRef that = (EnterpriseSourcingRef) o;
        return Objects.equals(enterpriseSourcingIdentifier, that.enterpriseSourcingIdentifier) && Objects.equals(itemRef, that.itemRef) && Objects.equals(sellerProductIdentifier, that.sellerProductIdentifier) && Objects.equals(nsn, that.nsn) && Objects.equals(gtin, that.gtin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), enterpriseSourcingIdentifier, itemRef, sellerProductIdentifier, nsn, gtin);
    }
}
