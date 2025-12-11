package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.featureflag.IFeatureFlaggedItem;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BiReportRef extends ReferenceObject implements IFeatureFlaggedItem {
    public FeatureFlagRef featureFlagRef;
    public String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        BiReportRef that = (BiReportRef) o;
        return Objects.equals(featureFlagRef, that.featureFlagRef) && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), featureFlagRef, name);
    }

    @Override
    @BsonIgnore
    public FeatureFlagRef getFeatureFlag() {
        return featureFlagRef;
    }
}
