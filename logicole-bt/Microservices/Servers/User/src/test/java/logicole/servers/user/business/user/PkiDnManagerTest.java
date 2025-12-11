package logicole.servers.user.business.user;

import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.user.PkiDnUpdate;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.exception.ApplicationException;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PkiDnManagerTest extends BaseUserManagmentTest {


    @Test
    public void updatePkiDnForUserTest() throws ApplicationException {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String updateId = "updateId";
        List<UserProfile> userProfileDOs = new ArrayList<>();
        PkiDnUpdate pkiDnUpdate = new PkiDnUpdate();
        Date expirationDate = new Date();
        LocalDateTime localDateTime = expirationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        localDateTime = localDateTime.plusDays(1);
        expirationDate = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        pkiDnUpdate.expirationDate = expirationDate;
        profileDo.pkiDnUpdate = pkiDnUpdate;
        userProfileDOs.add(profileDo);

        when(userDao.getProfilesByUpdateId(updateId)).thenReturn(userProfileDOs);
        doReturn(updateId).when(pkiDnManagerSpy).getCurrentUserPkiDn();

        pkiDnManagerSpy.updatePkiDnForUser(updateId);

        verify(userDao).getProfilesByUpdateId(updateId);
        verify(userDao).update(profileDo);
    }

    @Test(expected = ApplicationException.class)
    public void updatePkiDnForUserMissingProfilesTest() throws ApplicationException {
        String updateId = "updateId";
        List<UserProfile> userProfileDOs = new ArrayList<>();

        when(userDao.getProfilesByUpdateId(updateId)).thenReturn(userProfileDOs);

        pkiDnManagerSpy.updatePkiDnForUser(updateId);

    }

    @Test(expected = ApplicationException.class)
    public void updatePkiDnForUserExpirationDateBeforeCurrentDateTest() throws ApplicationException {
        String updateId = "updateId";
        List<UserProfile> userProfileDOs = new ArrayList<>();
        PkiDnUpdate pkiDnUpdate = new PkiDnUpdate();
        Date expirationDate = new Date();
        LocalDateTime localDateTime = expirationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        localDateTime = localDateTime.minusDays(1);
        expirationDate = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        pkiDnUpdate.expirationDate = expirationDate;
        profileDo.pkiDnUpdate = pkiDnUpdate;
        userProfileDOs.add(profileDo);

        when(userDao.getProfilesByUpdateId(updateId)).thenReturn(userProfileDOs);

        pkiDnManagerSpy.updatePkiDnForUser(updateId);
    }


    @Test
    public void cancelPkiDnUpdateTest() throws ApplicationException {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String updateId = "updateId";
        List<UserProfile> userProfileDOs = new ArrayList<>();
        UserProfile userProfileDO = new UserProfile();
        userProfileDOs.add(userProfileDO);

        when(userDao.getProfilesByUpdateId(updateId)).thenReturn(userProfileDOs);

        pkiDnManagerSpy.cancelPkiDnUpdate(updateId);
        verify(userDao).getProfilesByUpdateId(updateId);
        verify(userDao, never()).update(profileDo);

    }

    @Test(expected = ApplicationException.class)
    public void cancelPkiDnUpdateNoProfileTest() throws ApplicationException {
        String updateId = "updateId";
        List<UserProfile> userProfileDOs = new ArrayList<>();

        when(userDao.getProfilesByUpdateId(updateId)).thenReturn(userProfileDOs);

        pkiDnManagerSpy.cancelPkiDnUpdate(updateId);

    }


    @Test
    public void getCurrentUserProfileByUpdateIdTest() throws ApplicationException {
        String updateId = "updateId";

        UserProfile userProfile = new UserProfile();
        PkiDnUpdate pkiDnUpdate = new PkiDnUpdate();
        Date date = new Date();
        pkiDnUpdate.expirationDate = date;
        userProfile.pkiDnUpdate = pkiDnUpdate;

        when(dateUtil.isDateInPast(date)).thenReturn(false);
        when(userDao.getProfileByUpdateId(updateId)).thenReturn(userProfile);


        pkiDnManagerSpy.getCurrentUserProfileByUpdateId(updateId);

        Assert.assertNull(userProfile.userProfileStatus);
        Assert.assertNull(userProfile.statusDescription);
    }

    @Test(expected = ApplicationException.class)
    public void getCurrentUserProfileByUpdateIdMissingProfileTest() throws ApplicationException {
        String updateId = "updateId";

        when(userDao.getProfileByUpdateId(updateId)).thenReturn(null);

        pkiDnManagerSpy.getCurrentUserProfileByUpdateId(updateId);
    }

    @Test(expected = ApplicationException.class)
    public void getCurrentUserProfileByUpdateIdDateInPastTest() throws ApplicationException {
        String updateId = "updateId";

        UserProfile userProfile = new UserProfile();
        PkiDnUpdate pkiDnUpdate = new PkiDnUpdate();
        Date date = new Date();
        pkiDnUpdate.expirationDate = date;
        userProfile.pkiDnUpdate = pkiDnUpdate;

        when(dateUtil.isDateInPast(date)).thenReturn(true);
        when(userDao.getProfileByUpdateId(updateId)).thenReturn(userProfile);

        pkiDnManagerSpy.getCurrentUserProfileByUpdateId(updateId);
    }

    @Test
    public void requestPkiDnUpdateTest() throws ApplicationException {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String userEmail = "userEmail";
        List<UserProfile> userProfileDOs = new ArrayList<>();
        userProfileDOs.add(profileDo);
        when(userDao.getUserByEmail(userEmail)).thenReturn(userProfileDOs);
        String guid = "guid";
        when(stringUtil.getUUID()).thenReturn(guid);

        doReturn(guid).when(pkiDnManagerSpy).getCurrentUserPkiDn();

        pkiDnManagerSpy.requestPkiDnUpdate(userEmail);

        Assert.assertNotNull(profileDo.pkiDnUpdate.sentDate);
        Assert.assertNotNull(profileDo.pkiDnUpdate.updateId);
    }

    @Test(expected = ApplicationException.class)
    public void requestPkiDnUpdateMissingProfilesTest() throws ApplicationException {
        String userEmail = "userEmail";
        List<UserProfile> userProfileDOs = new ArrayList<>();
        when(userDao.getUserByEmail(userEmail)).thenReturn(userProfileDOs);

        pkiDnManagerSpy.requestPkiDnUpdate(userEmail);
    }

    @Test
    public void getCurrentUserPkiDnTest() throws ApplicationException {
        getCurrentUser(false);

        String pkiDn = "";

        pkiDn = pkiDnManagerSpy.getCurrentUserPkiDn();

        Assert.assertNotNull(pkiDn);
        Assert.assertEquals(pkiDn, getCurrentUserPkiDn());
    }
}
