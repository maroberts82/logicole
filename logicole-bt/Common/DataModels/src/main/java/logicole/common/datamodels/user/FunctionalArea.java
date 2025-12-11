package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FunctionalArea extends PersistedEntity implements IReferencedData {

    public static final String EQUIPMENT_MANAGEMENT_ID = "58d031372d0aef5f06168345";
    public static final String REAL_PROPERTY_ID = "5c463e0dfb00ecd77852c3bd";

    public String option;
    public String displayName;
    public boolean isActive;
    public FunctionalAreaRef parentRef;

    @Override
    @JsonIgnore
    @BsonIgnore
    public FunctionalAreaRef getRef() {
        FunctionalAreaRef ref = new FunctionalAreaRef();
        ref.id = getId();
        ref.displayName = this.displayName;
        ref.parent = this.parentRef;
        return ref;
    }
}
