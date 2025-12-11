package logicole.common.datamodels.abi;

import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.Objects;

public class UnspscRef extends ReferenceObject {

    @BsonProperty("commodity")
    public String commodityId;
    public String commodityTitle;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        UnspscRef unspscRef = (UnspscRef) o;
        return Objects.equals(commodityId, unspscRef.commodityId) && Objects.equals(commodityTitle, unspscRef.commodityTitle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), commodityId, commodityTitle);
    }
}
