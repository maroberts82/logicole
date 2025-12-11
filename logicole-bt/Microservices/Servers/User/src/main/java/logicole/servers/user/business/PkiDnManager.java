package logicole.servers.user.business;

import logicole.common.datamodels.user.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.user.dao.UserDao;

import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;

@ApplicationScoped
public class PkiDnManager extends BaseManager {

    private static final Integer PKI_DN_UPDATE_EXPIRATION_DAYS = 10;
    private static final String NO_PROFILES_MATCH = "No profiles match UpdateId %s";

    @Inject
    private UserDao userDao;
    @Inject
    private UserEmailManager userEmailManager;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private UserManager userManager;
    @Inject
    private ProfileStatusManager userStatusManager;
    @Inject
    private StringUtil stringUtil;

    private String getFullName() {
        return getCurrentUser().fullName;
    }

    public UserProfileWrapper updatePkiDnForUser(@NotNull String updateId) throws ApplicationException {
        UserProfile userProfile;
        List<UserProfile> userProfiles = userDao.getProfilesByUpdateId(updateId);

        UserProfileWrapper wrapper = new UserProfileWrapper();

        if (userProfiles.isEmpty()) {
            this.logger.error(NO_PROFILES_MATCH, updateId);
            throw new ApplicationException(NO_PROFILES_MATCH + updateId);
        } else {
            Date currDate = new Date();
            UserProfile profileDO = userProfiles.get(0);
            PkiDnUpdate pkiDnUpdate = profileDO.pkiDnUpdate;
            Date expirationDate = pkiDnUpdate.expirationDate;

            if (expirationDate.before(currDate)) {
                this.logger.error("Your PKI DN Update request has expired. %s", updateId);
                throw new ApplicationException("Your PKI DN Update request has expired. %s" + updateId);
            }

            for (UserProfile profileToUpdateDO : userProfiles) {
                profileToUpdateDO.pkiDn = getCurrentUserPkiDn();
                profileToUpdateDO.pkiDnUpdate = null;
                profileToUpdateDO.updatedBy = getFullName();
                userDao.update(profileToUpdateDO);
            }

            userProfile = userProfiles.get(0);
            wrapper.messages.add(userEmailManager.notifyOfPkiDnUpdate(userProfile, updateId, EPkiDnUpdateStatus.COMPLETED));
        }
        wrapper.profile = userProfile;
        return wrapper;
    }

    public String getCurrentUserPkiDn() {
        CurrentUserBtRef currentUserBtRef = getCurrentUser();
        return currentUserBtRef.pkiDn;
    }

    public UserProfileWrapper cancelPkiDnUpdate(String updateId) throws ApplicationException {
        UserProfile userProfile;

        UserProfileWrapper wrapper = new UserProfileWrapper();

        List<UserProfile> userProfiles = userDao.getProfilesByUpdateId(updateId);
        if (userProfiles.isEmpty()) {
            this.logger.error(NO_PROFILES_MATCH, updateId);
            throw new ApplicationException(NO_PROFILES_MATCH + updateId);
        } else {
            for (UserProfile profileDO : userProfiles) {
                profileDO.pkiDnUpdate = null;
                profileDO.updatedBy = getFullName();
                userDao.update(profileDO);
            }
            userProfile = userProfiles.get(0);
            wrapper.messages.add(userEmailManager.notifyOfPkiDnUpdate(userProfile, updateId, EPkiDnUpdateStatus.CANCELLED));
        }

        wrapper.profile = userProfile;
        return wrapper;
    }

    public UserProfile getCurrentUserProfileByUpdateId(String updateId) throws ApplicationException {
        UserProfile userProfile = userDao.getProfileByUpdateId(updateId);
        if (userProfile == null) {
            throw new ApplicationException("User profile not found or not current");
        }
        if (dateUtil.isDateInPast(userProfile.pkiDnUpdate.expirationDate)) {
            this.logger.error("CAC/PIV update request has expired.");
            throw new ApplicationException("Your CAC/PIV update request has expired.");
        }
        userProfile.userProfileStatus = userStatusManager.determineProfileStatus(userProfile);
        return userProfile;
    }

    public UserProfileWrapper requestPkiDnUpdate(String userEmail) throws ApplicationException {
        UserProfile userProfile;
        UserProfileWrapper wrapper = new UserProfileWrapper();

        List<UserProfile> userProfileDOs = userDao.getUserByEmail(userEmail);
        if (!userProfileDOs.isEmpty()) {
            Date currDate = new Date();
            PkiDnUpdate pkiDnUpdate = new PkiDnUpdate();
            pkiDnUpdate.sentDate = currDate;
            pkiDnUpdate.expirationDate = dateUtil.manipulateDate(currDate, Calendar.DATE, PKI_DN_UPDATE_EXPIRATION_DAYS);
            pkiDnUpdate.updateId = stringUtil.getUUID();
            pkiDnUpdate.requestersPkiDn = getCurrentUserPkiDn();

            for (UserProfile userProfileDO : userProfileDOs) {
                userProfileDO.pkiDnUpdate = pkiDnUpdate;
                userProfileDO.updatedBy = getFullName();
                userDao.update(userProfileDO);
            }

            userProfile = userProfileDOs.get(0);
            wrapper.messages.add(userEmailManager.buildUpdateEmailNotification(userProfile, userEmail, pkiDnUpdate.updateId,
                    EPkiDnUpdateStatus.ACTIVE));
        } else {
            this.logger.error("No profiles match email %s", userEmail);
            throw new ApplicationException("No profiles match email " + userEmail);
        }

        wrapper.profile = userProfile;
        return wrapper;
    }
}
