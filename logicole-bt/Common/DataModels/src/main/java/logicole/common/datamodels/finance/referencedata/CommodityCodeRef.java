package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CommodityCodeRef extends ReferenceObject {
    public String code;
    public String type;
    public String name;
    public String commodityType;
    public String commodityClassName;
    public List<String> usageType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CommodityCodeRef that = (CommodityCodeRef) o;
        return Objects.equals(code, that.code) && Objects.equals(type, that.type) && Objects.equals(name, that.name) && Objects.equals(commodityType, that.commodityType) && Objects.equals(commodityClassName, that.commodityClassName) && Objects.equals(usageType, that.usageType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, type, name, commodityType, commodityClassName, usageType);
    }
}
