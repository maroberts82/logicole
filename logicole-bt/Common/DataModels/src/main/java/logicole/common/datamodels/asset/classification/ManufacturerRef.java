package logicole.common.datamodels.asset.classification;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class ManufacturerRef extends ReferenceObject {
    public String manufacturerName;
    public String manufacturerCode;

    public ManufacturerRef() {}

    public ManufacturerRef(String id, String manufacturerName, String manufacturerCode) {
        this.id = id;
        this.manufacturerName = manufacturerName;
        this.manufacturerCode = manufacturerCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ManufacturerRef that = (ManufacturerRef) o;
        return Objects.equals(manufacturerName, that.manufacturerName) && Objects.equals(manufacturerCode, that.manufacturerCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), manufacturerName, manufacturerCode);
    }
}
