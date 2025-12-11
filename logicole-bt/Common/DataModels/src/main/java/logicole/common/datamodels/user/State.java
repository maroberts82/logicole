package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.featureflag.IFeatureFlaggedItem;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class State extends PersistedEntity implements IReferencedData, NamedItem {


    public String name;
    public String functionalArea;

    @Override
    public String getName() {
        return name;
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public StateRef getRef() {
        StateRef ref = new StateRef();
        ref.id = getId();
        ref.name = this.name;
        return ref;
    }

}
