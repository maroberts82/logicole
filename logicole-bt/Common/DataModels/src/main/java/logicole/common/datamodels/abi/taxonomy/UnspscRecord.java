package logicole.common.datamodels.abi.taxonomy;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.UnspscRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.Date;

public class UnspscRecord extends PersistedEntity implements IReferencedData {
    public String version;
    public Date timestamp;

    @BsonProperty("segment")
    public String segmentId;
    public String segmentTitle;
    public String segmentDefinition;

    @BsonProperty("family")
    public String familyId;
    public String familyTitle;

    @BsonProperty("class")
    public String classId;
    public String classTitle;

    public String key;

    @BsonProperty("commodity")
    public String commodityId;
    public String commodityTitle;
    public String definition;

    @BsonIgnore
    @JsonIgnore
    @Override
    public UnspscRef getRef() {
        UnspscRef ref = new UnspscRef();
        ref.id = this.getId();
        ref.commodityId = commodityId;
        ref.commodityTitle = commodityTitle;
        return ref;
    }
}

