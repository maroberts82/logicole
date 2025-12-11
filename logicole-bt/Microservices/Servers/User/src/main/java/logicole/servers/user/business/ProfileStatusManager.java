package logicole.servers.user.business;

import logicole.common.datamodels.user.EInvitationStatus;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.EUserStatus;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.user.dao.UserDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class ProfileStatusManager extends BaseManager {

    @Inject
    private UserDao userDao;

    @Inject ConfigurationManagerFactory configurationManagerFactory;

    private UserConfigurationManager userConfigurationManager;

    @PostConstruct
    public void setConfigurationManager(){
        userConfigurationManager = configurationManagerFactory.buildConfigurationManager();
    }

    /*
    This actually does not work, 'yet'.  If you're profile is marked for deletion, then
    you're profile is no longer available.  The current profile is used to query the DB to get your
    list of profiles.  If your current profile is marked for deletion, then you have no way to login.
    Logic needs to be added to the delete a profile to check for isCurrent.
    */
    public boolean isProfileDeleted(UserProfile userProfileDO) {
        boolean isDeleted = false;
        if (userProfileDO.get_isDeleted()) {
            isDeleted = true;
        }
        return isDeleted;
    }

    boolean isProfileExpired(UserProfile userProfileDO) {
        Date currDate = new Date();
        long currDateMillis = currDate.getTime();
        boolean isExpired = false;

        if (null != userProfileDO.profileExpirationDate) {
            long expirationDateMillis = userProfileDO.profileExpirationDate.getTime();
            if (currDateMillis > expirationDateMillis) {
                isExpired = true;
            }
        }
        return isExpired;
    }

    public boolean isProfileLocked(UserProfile userProfileDO) {
        Date currDate = new Date();
        long currDateMillis = currDate.getTime();
        boolean isLocked = false;

        if (null != userProfileDO.lockStartDate && null == userProfileDO.lockEndDate) {
            long lockStartDateMillis = userProfileDO.lockStartDate.getTime();
            if (currDateMillis > lockStartDateMillis) {
                isLocked = true;
            }
        }

        return isLocked;
    }

    public boolean isProfileRelocked(UserProfile userProfile) {
        boolean isReLock = false;
        long currDateMillis = DateUtil.getMillis(new Date());

        int inactiveDaysAllowed = userConfigurationManager.getLoginReLockDays();
        long inactiveMillisAllowed = TimeUnit.DAYS.toMillis(inactiveDaysAllowed);

        if (null != userProfile.unlockedDate) {
            long lastLoginDateMillis = userProfile.unlockedDate.getTime();
            long inactiveTotalMillis = currDateMillis - lastLoginDateMillis;

            if (inactiveTotalMillis > inactiveMillisAllowed) {
                isReLock = true;
            }
        }

        return isReLock;
    }

    public boolean isProfilePending(UserProfile userProfileDO) {
        boolean isPending = false;
        if (StringUtil.isEmptyOrNull(userProfileDO.userProfileStatus) || EUserStatus.PENDING.toString().equals(userProfileDO.userProfileStatus)) {
            isPending = true;
        }
        return isPending;
    }

    boolean isProfileInactive(UserProfile userProfileDO) {
        boolean isInactive = false;
        long currDateMillis = DateUtil.getMillis(new Date());

        Date lastLoginDate = userProfileDO.lastLoginDate;
        int inactiveDaysAllowed = userConfigurationManager.getLoginLockDays();
        long inactiveMillisAllowed = TimeUnit.DAYS.toMillis(inactiveDaysAllowed);

        if (lastLoginDate == null) {

            long createdDateMillis = DateUtil.getMillis(userProfileDO.createdDate);
            long inactiveTotalMillis = currDateMillis - createdDateMillis;

            if(null == userProfileDO.unlockedDate) {
                if (inactiveTotalMillis > inactiveMillisAllowed) {
                    isInactive = true;
                }
            }

        }else{

            long lastLoginDateMillis = lastLoginDate.getTime();
            long inactiveTotalMillis = currDateMillis - lastLoginDateMillis;

            if(null == userProfileDO.unlockedDate){
                if (inactiveTotalMillis > inactiveMillisAllowed) {
                    isInactive = true;
                }
            }

        }

        return isInactive;
    }


    /**
     * TODO: Separate locked from suspended.
     */
   public boolean isProfileSuspended(UserProfile userProfileDO) {
       Date currDate = new Date();
       long currDateMillis = currDate.getTime();
       boolean isSuspended = false;

        if (null != userProfileDO.lockStartDate && null != userProfileDO.lockEndDate) {
            long lockStartDateMillis = userProfileDO.lockStartDate.getTime();
            long lockEndDateMillis = userProfileDO.lockEndDate.getTime();
            if (currDateMillis > lockStartDateMillis && currDateMillis < lockEndDateMillis) {
                isSuspended = true;
            }
        }

        return isSuspended;
    }

    public boolean isInvitationDeclined(UserProfile userProfile) {
        return EInvitationStatus.MNG_DECLINED.equalsName(userProfile.invitation.status)
                || EInvitationStatus.USER_DECLINED.equalsName(userProfile.invitation.status);
    }

    public String determineProfileStatus(UserProfile userProfile) {
        String status = EUserStatus.ACTIVE.toString();

        if (isProfileExpired(userProfile)) {
            status = EUserStatus.EXPIRED.toString();
        } else if (isProfileLocked(userProfile)) {
            status = EUserStatus.LOCKED.toString();
        } else if (isProfileInactive(userProfile)) {
            status = EUserStatus.INACTIVE.toString();
        } else if (isProfileSuspended(userProfile)) {
            status = EUserStatus.SUSPENDED.toString();
        } else if (isProfilePending(userProfile)) {
            status = EUserStatus.PENDING.toString();
        } else if (isProfileDeleted(userProfile)) {
            status = EUserStatus.DELETED.toString();
        }

        String timedStatus = updateProfileStatusPerTimeChecks(userProfile);
        if (null != timedStatus && !timedStatus.equals(status)) {
            status = timedStatus;
        }

        return status;
    }

    public String generateStatusDescription(List<String> statuses) {
        String statusDescription = "Your profile is currently active.";

        if (!statuses.contains(EUserStatus.ACTIVE.toString())) {
            StringJoiner joiner = new StringJoiner(" and ");
            statuses.forEach(joiner::add);
            statusDescription = "Your profile is currently " +
                    joiner.toString() + " Please contact your local Access Manager.";
        }

        return statusDescription;
    }

    public void logStatuses(List<String> statuses) {
        logger.info("** Statuses: ");
        for (String status : statuses) {
            logger.info(status);
        }
    }

    public List<UserProfile> batchUpdateProfileStatus(List<UserProfile> userProfiles) {
        List<UserProfile> userProfileList = new ArrayList<>();
        for (UserProfile userProfile : userProfiles) {
            userProfile.userProfileStatus = determineProfileStatus(userProfile);
            userProfileList.add(userProfile);
        }
        return userProfileList;
    }

    public UserProfile deleteUserProfile(String userProfileId, String reason) {
        UserProfile profileToBeDeleted = userDao.findById(userProfileId);

        if (!userConfigurationManager.isOwnProfileEditingAllowed() && profileToBeDeleted.pkiDn.equals(getCurrentUser().pkiDn)) {
            throw new ValidationException("Cannot delete your own profile");
        }

        profileToBeDeleted.set_isDeleted(true);
        profileToBeDeleted.deletedDate = new Date();
        profileToBeDeleted.userProfileStatus = EUserStatus.DELETED.toString();
        profileToBeDeleted.updatedDate = new Date();
        profileToBeDeleted.updatedBy = getFullName();
        profileToBeDeleted.deleteReason = reason;

        userDao.update(profileToBeDeleted);

        return profileToBeDeleted;
    }

    public String getFullName() {
        return getCurrentUser().fullName;
    }

    public UserProfile renewUserProfile(String userProfileId, Date newExpirationDate) throws ApplicationException {
       UserProfile userProfile = userDao.findById(userProfileId);
       String prevStatus = userProfile.userProfileStatus;

        if (!userConfigurationManager.isOwnProfileEditingAllowed() && userProfile.pkiDn.equals(getCurrentUser().pkiDn)) {
            throw new ValidationException("Cannot edit your own profile status");
        } else if (isInvitationDeclined(userProfile)) {
           throw new ApplicationException("Unable to renew a User Profile with a declined invitation.");
        }

        // Set new expiration date
        userProfile.profileExpirationDate = newExpirationDate;
        userProfile.updatedDate = new Date();
        userProfile.updatedBy = getFullName();
        userProfile = userDao.update(userProfile);

        // Check to see if profile is expired based on the new date
        userProfile.userProfileStatus = determineProfileStatus(userProfile);
        if (!StringUtil.isEmptyOrNull(prevStatus) && !prevStatus.equals(userProfile.userProfileStatus)) {
            userProfile.updatedDate = new Date();
            userProfile.updatedBy = getFullName();
            userProfile = userDao.update(userProfile);
        }

        return userProfile;
    }

    public UserProfile lockUserProfile(String userProfileId) throws ApplicationException {
        UserProfile userProfile = userDao.findById(userProfileId);

        if (!userConfigurationManager.isOwnProfileEditingAllowed() && userProfile.pkiDn.equals(getCurrentUser().pkiDn)) {
            throw new ValidationException("Cannot lock your own profile");
        } else if (isInvitationDeclined(userProfile)) {
            throw new ApplicationException("Unable to lock User Profile with a declined invitation.");
        }

        Date startDate = new Date();
        userProfile.lockStartDate = startDate;

        userProfile.userProfileStatus = EUserStatus.LOCKED.toString();
        userProfile.updatedDate = new Date();
        userProfile.updatedBy = getFullName();

        userDao.update(userProfile);

        return userProfile;
    }


    public UserProfile unlockUserProfile(String userProfileId) throws ApplicationException {
        UserProfile userProfile = userDao.findById(userProfileId);

        if (!userConfigurationManager.isOwnProfileEditingAllowed() && userProfile.pkiDn.equals(getCurrentUser().pkiDn)) {
            throw new ValidationException("Cannot unlock your own profile");
        } else if (isInvitationDeclined(userProfile)) {
            throw new ApplicationException("Unable to unlock User Profile with a declined invitation.");
        }

        userProfile.lockStartDate = null;
        userProfile.lockEndDate = null;
        userProfile.unlockedDate = new Date();
        userProfile.userProfileStatus = EUserStatus.ACTIVE.toString();

        userProfile.updatedDate = new Date();
        userProfile.updatedBy = getFullName();

        userProfile = userDao.update(userProfile);

        return userProfile;
    }

    public UserProfile suspendUserProfile(String userProfileId, Date startDate, Date endDate) {
        UserProfile userProfile = userDao.findById(userProfileId);

        if (startDate == null) {
            startDate = new Date();
        }

        if (endDate == null) {
            endDate = new Date();
        }

        userProfile.lockStartDate = startDate;
        userProfile.lockEndDate = endDate;

        long startMillis = DateUtil.getMillis(startDate);
        long endMillis = DateUtil.getMillis(endDate);
        long currMillis = DateUtil.getMillis(new Date());

        if (startMillis <= currMillis && endMillis >= currMillis) {
            userProfile.userProfileStatus = EUserStatus.SUSPENDED.toString();
        }
        userProfile.updatedDate = new Date();
        userProfile.updatedBy = getFullName();

        userDao.update(userProfile);

        return userProfile;
    }

    public String updateProfileStatusPerTimeChecks(UserProfile userProfile) {

        boolean isUpdateNeeded = false;

        if(null != userProfile.isSystemProfile && userProfile.isSystemProfile){
            if(!userProfile.userProfileStatus.equals(EUserStatus.ACTIVE.toString())
                    || null != userProfile.profileExpirationDate
                    || null != userProfile.lockStartDate
                    || null != userProfile.lockEndDate
                    || null != userProfile.unlockedDate
                    ){
                userProfile.userProfileStatus = EUserStatus.ACTIVE.toString();
                userProfile.profileExpirationDate = null;
                userProfile.lockStartDate = null;
                userProfile.lockEndDate = null;
                userProfile.unlockedDate = null;
                isUpdateNeeded = true;
            }
        } else {
            String previousStatus = userProfile.userProfileStatus;

            if (Objects.equals(previousStatus, EUserStatus.EXPIRED.toString())
                    || Objects.equals(previousStatus, EUserStatus.RELOCKED)){

                userProfile.userProfileStatus = EUserStatus.ACTIVE.toString();
            }

            if (isProfileExpired(userProfile)) {
                userProfile.userProfileStatus = EUserStatus.EXPIRED.toString();
            } else if (isProfileRelocked(userProfile)) {
                userProfile.lockStartDate = new Date();
                userProfile.userProfileStatus = EUserStatus.RELOCKED.toString();
            } else if (isProfileInactive(userProfile)) {
                userProfile.lockStartDate = new Date();
                userProfile.userProfileStatus = EUserStatus.INACTIVE.toString();
            }

            if (Objects.equals(previousStatus, userProfile.userProfileStatus) == false) {
                isUpdateNeeded = true;
            }
        }

        if (isUpdateNeeded) {

            if(null == getCurrentUser()){
                userProfile.updatedBy = "LogiCole";
            }else{
                userProfile.updatedBy = getFullName();
            }

            userProfile.updatedDate = new Date();
            userDao.update(userProfile);
        }

        return userProfile.userProfileStatus;
    }

}
