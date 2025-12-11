package logicole.servers.user.business;

import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.EUserStatus;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.exception.InvalidCredentialsException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.user.dao.UserDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;

@ApplicationScoped
public class CurrentUserManager extends BaseManager {

    @Inject
    private UserDao userDao;
    @Inject
    private RoleUtil roleUtil;
    @Inject
    private UserUtil userUtil;
    @Inject
    private ProfileStatusManager profileStatusManager;

    public CurrentUser getUsersCurrentProfile(String pkiDn, Map<String, FeatureFlag> featureFlagMap) {
        CurrentUser currentUser = null;

        UserProfile profile = getLastUsedProfile(pkiDn);

        if (profile != null) {
            currentUser = buildCurrentUser(profile, featureFlagMap);
        }

        return currentUser;
    }

    public UserProfile getLastUsedProfile(String pkiDn) {
        List<UserProfile> profiles = userDao.getProfilesByPkiDnDescendingLastLogin(pkiDn);
        UserProfile userProfile = null;
        if (!profiles.isEmpty()) {
            userProfile = profiles.get(0);

            UserProfile mostRecentlyUpdatedUnusedActiveProfile;
            if (!userProfile.userProfileStatus.equals(EUserStatus.ACTIVE.toString())) {
                mostRecentlyUpdatedUnusedActiveProfile = profiles.stream()
                        .filter(profile -> profile.userProfileStatus.equals(EUserStatus.ACTIVE.toString()))
                        .max(Comparator.comparing(profile -> profile.updatedDate))
                        .orElse(null);

                if (mostRecentlyUpdatedUnusedActiveProfile != null) {
                    userProfile = mostRecentlyUpdatedUnusedActiveProfile;
                }
            }
        }
        return userProfile;
    }

    CurrentUser buildCurrentUser(UserProfile profile,
                                 Map<String, FeatureFlag> featureFlagMap) {
        CurrentUser currentUser = new CurrentUser();

        profile.userProfileStatus = profileStatusManager.determineProfileStatus(profile);
        currentUser.profile = profile;
        roleUtil.allowActiveRoles(profile);
        currentUser.effectiveEndpoints = userUtil.getEffectiveEndpoints(profile, currentUser, featureFlagMap);
        logger.info("effectiveEndpoints.size = " + currentUser.effectiveEndpoints.size());
        userUtil.mapElementsAndStates(profile, currentUser, featureFlagMap);

        return currentUser;
    }

    public CurrentUser getCurrentUserByProfileId(String profileId,
                                                 Map<String, FeatureFlag> featureFlagMap) {
        UserProfile profile = userDao.findById(profileId);
        if (profile == null) {
            throw new InvalidCredentialsException("No profile found for this UserProfileId");
        }

        return buildCurrentUser(profile, featureFlagMap);
    }

    public List<RoleRef> getCurrentUserRoles(String profileId) {
        UserProfile profile = userDao.findById(profileId);
        if (Objects.nonNull(profile)) {
            return profile.roleRefs;
        } else {
            return new ArrayList<>();
        }
    }


    void setCurrentUser(String id) {
        userDao.setCurrentUser(id);
    }


}
