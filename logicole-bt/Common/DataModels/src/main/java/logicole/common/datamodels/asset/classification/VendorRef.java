package logicole.common.datamodels.asset.classification;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class VendorRef extends ReferenceObject {
    public String vendorName;
    public String divisionName;
    
    public VendorRef() {}

    public VendorRef(String id, String name, String division) {
        this.id = id;
        this.vendorName = name;
        this.divisionName = division;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        VendorRef vendorRef = (VendorRef) o;
        return Objects.equals(vendorName, vendorRef.vendorName) && Objects.equals(divisionName, vendorRef.divisionName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), vendorName, divisionName);
    }
}
