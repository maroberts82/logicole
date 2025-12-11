package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.featureflag.IFeatureFlaggedItem;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BiReport extends PersistedEntity implements IReferencedData, IFeatureFlaggedItem {

    public String name;
    public String functionalArea;
    public String cuid;
    public FeatureFlagRef featureFlagRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public BiReportRef getRef() {
        BiReportRef ref = new BiReportRef();
        ref.id = getId();
        ref.name = this.name;
        ref.featureFlagRef = this.featureFlagRef;
        return ref;
    }

    @Override
    @BsonIgnore
    public FeatureFlagRef getFeatureFlag() {
        return featureFlagRef;
    }
}
