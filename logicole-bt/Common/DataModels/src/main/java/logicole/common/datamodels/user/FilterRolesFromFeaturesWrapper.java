package logicole.common.datamodels.user;

import logicole.common.datamodels.featureflag.FeatureFlag;

import java.util.List;
import java.util.Map;

public class FilterRolesFromFeaturesWrapper {
    public List<Role> roleList;
    public CurrentUser currentUser;
    public UserProfile userProfile;
    public Map<String, FeatureFlag> featureFlagMap;
}
