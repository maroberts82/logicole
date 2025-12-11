package logicole.common.datamodels.featureflag;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface IFeatureFlaggedItem {

    @JsonIgnore
    FeatureFlagRef getFeatureFlag();

}
