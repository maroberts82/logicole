package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CommodityCode extends PersistedEntity implements IReferencedData {
    public String code;
    public String type;
    public String name;
    public String commodityClassName;
    public String commodityType;
    public List<String> usageType;
    public String objectClassCode;
    public String objectSubClassCode;
    public FinancialSystemRef financialSystemRef;
    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public CommodityCodeRef getRef() {
        CommodityCodeRef ref = new CommodityCodeRef();
        ref.id = getId();
        ref.name = name;
        ref.type = type;
        ref.code = code;
        ref.commodityType = commodityType;
        ref.commodityClassName = commodityClassName;
        ref.usageType = usageType;
        return ref;
    }
}
