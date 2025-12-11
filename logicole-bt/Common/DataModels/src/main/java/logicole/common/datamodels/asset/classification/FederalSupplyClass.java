package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FederalSupplyClass extends PersistedEntity implements IReferencedData {
    public String code;
    public String text;
    public boolean isEquipmentDisplay;

    @Override
    @JsonIgnore
    @BsonIgnore
    public FederalSupplyClassRef getRef() {
        FederalSupplyClassRef ref = new FederalSupplyClassRef();
        ref.id = getId();
        ref.code = code;
        ref.text = text;
        return ref;
    }
}
