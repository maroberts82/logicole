package logicole.common.servers.rest;

import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.security.SecurityConstants;
import logicole.common.general.security.token.Token;
import logicole.common.general.util.JSONUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

import static junit.framework.TestCase.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MicroserviceRequestUtilTest {

    @Spy
    private JSONUtil jsonUtil= new JSONUtil();

    @Spy
    @InjectMocks
    private MicroserviceRequestUtil spy;

    @Test
    public void testIsSystemUserProfileId() {

        String loginSystemUserProfileId = SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY;
        String mdbSystemUserProfileId = SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY;
        String nonSystemUserProfileId = "OATMEAL";

        assertTrue(spy.isSystemUserProfileId(loginSystemUserProfileId));
        assertTrue(spy.isSystemUserProfileId(mdbSystemUserProfileId));
        assertFalse(spy.isSystemUserProfileId(nonSystemUserProfileId));
        assertFalse(spy.isSystemUserProfileId(null));
    }

    @Test
    public void testConvertJsonToCurrentUserBtRef() throws IOException {

        //when(jsonUtil.deserialize(anyString(), any(Class.class))).thenCallRealMethod();
        //when(jsonUtil.deserialize(anyString(), any(Class.class), any(DeserializationFeature.class))).thenCallRealMethod();

        String currentUserJsonString =
                "{ " +
                        "\"profile\": { " +
                        "    \"id\": \"5936cffa216603400349ce33\", " +
                        "    \"modifiedDate\": 1558102654421, " +
                        "    \"email\": \"oatmeal@mail.mil\", " +
                        "    \"firstName\": \"Quaker\", " +
                        "    \"lastName\": \"Oatmeal\", " +
                        "    \"pkiDn\": \"CN=EatYourOameal\", " +
                        "    \"profileName\": \"SITE W33DME\", " +
                        "    \"isSystemProfile\": false, " +
                        "    \"updatedDate\": \"2019-05-17T14:17:34.421Z\", " +
                        "    \"updatedBy\": \"MDB, LogiCole\", " +
                        "    \"createdDate\": \"2017-01-01T01:01:01.001Z\", " +
                        "    \"createdBy\": \"LogiCole\", " +
                        "    \"userProfileStatus\": \"ACTIVE\", " +
                        "    \"profileExpirationDate\": \"2020-01-01T01:01:00.000Z\", " +
                        "     \"fullName\": \"Oatmeal, Quaker\" " +
                        "}, " +
                        "\"effectiveEndpoints\": [], " +
                        " \"accessToNodes\": [] " +
                        "}";

        CurrentUserBtRef currentUserBtRef = spy.convertJsonToCurrentUserBtRef(currentUserJsonString);
        assertNotNull(currentUserBtRef);
        assertEquals("5936cffa216603400349ce33", currentUserBtRef.id);
        assertEquals("Oatmeal, Quaker", currentUserBtRef.fullName);
        assertEquals("CN=EatYourOameal", currentUserBtRef.pkiDn);
    }

    @Test
    public void testGenerateSystemUserBtRef() {

        Token token1 = mock(Token.class);
        when(token1.getUserProfileId()).thenReturn(SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_KEY);
        String pkiDn = "pkiDn";
        when(token1.getPkiDn()).thenReturn(pkiDn);

        CurrentUserBtRef loginCurrentUserBtRef = spy.generateSystemUserBtRef(token1);

        verify(token1).getUserProfileId();
        verify(token1).getPkiDn();

        assertNotNull(loginCurrentUserBtRef);
        assertEquals(pkiDn, loginCurrentUserBtRef.pkiDn);
        assertEquals(
                loginCurrentUserBtRef.fullName,
                SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_LAST_NAME + ", " + SecurityConstants.LOGIN_SPECIAL_USER_PROFILE_FIRST_NAME);

    }

    @Test
    public void testGenerateSystemUserBtRef2() {

        Token token2 = mock(Token.class);
        when(token2.getUserProfileId()).thenReturn(SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);
        String pkiDn = "pkiDn";
        when(token2.getPkiDn()).thenReturn(pkiDn);

        CurrentUserBtRef mdbCurrentUserBtRef = spy.generateSystemUserBtRef(token2);

        verify(token2).getUserProfileId();
        verify(token2).getPkiDn();

        assertNotNull(mdbCurrentUserBtRef);
        assertEquals(pkiDn, mdbCurrentUserBtRef.pkiDn);
        assertEquals(
                mdbCurrentUserBtRef.fullName,
                SecurityConstants.MDB_SPECIAL_USER_PROFILE_LAST_NAME + ", " + SecurityConstants.MDB_SPECIAL_USER_PROFILE_FIRST_NAME);
    }

    @Test
    public void testClientIdHeaderIsValid() {

        String validClientIdHeader = SecurityConstants.CLIENT_ID_LOGICOLE;
        String invalidClientIdHeader = "EatYourOatmeal";

        assertTrue(spy.clientIdHeaderIsValid(validClientIdHeader));
        assertFalse(spy.clientIdHeaderIsValid(invalidClientIdHeader));
        assertFalse(spy.clientIdHeaderIsValid(null));
    }
}
