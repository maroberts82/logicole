package logicole.common.datamodels.user;

import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.Map;

public class ProfileFeatureFlag {
    public UserProfile userProfile;
    public OrganizationRef organizationRef;
    public Map<String, FeatureFlag> featureFlagMap;
}
