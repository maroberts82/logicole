package logicole.servers.slep.business;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SlepDodaac;
import logicole.common.datamodels.slep.SlepDodaacRef;
import logicole.common.datamodels.slep.UserProfileInfo;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.servers.slep.dao.DodaacDao;
import logicole.servers.slep.utils.ErrMsgStr;

@RunWith(MockitoJUnitRunner.class)
public class DodaacManagerTest {
    private static final String ROLE_PM_ID = "5b033f872166030c9647f9d1";
    private static final String ROLE_SPM_ID = "5b033eadab7f21646b0bd9dc";
    private static final String ROLE_SR_ID = "5b033e382166030c9647f9ce";
    
    private static final String NO_SERVICE_MSG = "Should have thrown an exception because no service assigned";
    
    @Mock private DodaacDao dodaacDao;
    @Mock private SlepUserManager userManager;
    
    @InjectMocks private DodaacManager manager;
    
    @Test
    public void testGetDoDAACList() throws ApplicationException {
        APIFetchListFilter filter = mock(APIFetchListFilter.class);
        
        UserProfileInfo profileInfo = mock(UserProfileInfo.class);
        when(userManager.getCurrentUserProfile()).thenReturn(profileInfo);

        when(userManager.getSlepRoleId(any())).thenReturn(ROLE_PM_ID);
        when(userManager.isPMRole(any())).thenReturn(true);
        when(dodaacDao.getDodaacs(filter, null)).thenReturn(null);
        Assert.assertEquals(Collections.emptyList(), manager.getDodaacList(filter));
        
        when(userManager.getSlepRoleId(any())).thenReturn(ROLE_SPM_ID);
        when(userManager.isPMRole(any())).thenReturn(false);
        when(userManager.getUserSlepService(any())).thenReturn(null);
        
        try {
            manager.getDodaacList(filter);
            Assert.fail(NO_SERVICE_MSG);
        } catch(ValidationException e) {
            Assert.assertEquals( ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION, e.getMessage() );
        }

        List<SlepDodaac>  doDAACList = new ArrayList<>();
        doDAACList.add(mock(SlepDodaac.class));
        when(userManager.getUserSlepService(any())).thenReturn("ARMY");
        List<SlepDodaac>  result = manager.getDodaacList(filter);
        Assert.assertNotNull(result);
        
        when(userManager.getSlepRoleId(any())).thenReturn(ROLE_SR_ID);
        when(dodaacDao.getDodaacs(any(), any())).thenReturn(doDAACList);
        result = manager.getDodaacList(filter);
        Assert.assertNotNull(result);
    }
    
    @Test
    public void testGetDoDAACListByService() {
        String service = "NAVY";
        
        List<SlepDodaac> slepDodaacs = new ArrayList<>();
        when(dodaacDao.getDodaacsByCustomerId(service, null)).thenReturn(slepDodaacs);
        
        Assert.assertNotNull(manager.getDoDAACListByService(service));
        verify(dodaacDao).getDodaacsByCustomerId(service, null);
    }
    
    @Test
    public void testGetDodaacDOByDodaacId() {
        SlepDodaac slepDodaac = mock(SlepDodaac.class);
        when(dodaacDao.getDodaacByDodaacId(anyString())).thenReturn(slepDodaac);
        
        String dodaacId = "FM2020";
        SlepDodaac result = manager.getDodaacDOByDodaacId(dodaacId);
        
        Assert.assertNotNull(result);
        verify(dodaacDao).getDodaacByDodaacId(dodaacId);
    }
    
    @Test
    public void testGetDodaacInfoByDodaacId() {
        SlepDodaac slepDodaac = mock(SlepDodaac.class);
        when(dodaacDao.getDodaacByDodaacId(anyString())).thenReturn(slepDodaac);
        
        String dodaacId = "FM2020";
        SlepDodaac result = manager.getDodaacDOByDodaacId(dodaacId);
        
        Assert.assertNotNull(result);
        verify(dodaacDao).getDodaacByDodaacId(dodaacId);
    }
    
    @Test
    public void testGetFullServiceAgencyList() {
        List<String> agencies = new ArrayList<>();
        when(dodaacDao.getServices(anyBoolean())).thenReturn(agencies);
        
        List<String> result = manager.getFullServiceAgencyList(true);
        
        Assert.assertNotNull(result);
    }
    
    @Test
    public void testGetServiceAgencyList() throws ApplicationException {
        when(userManager.getCurrentUserProfile()).thenReturn(new UserProfileInfo());
        when(userManager.getSlepRoleId(any())).thenReturn(ROLE_PM_ID);
        when(userManager.isPMRole(any())).thenReturn(true);
        
        List<String> angencies = new ArrayList<>();
        when(dodaacDao.getServices(anyBoolean())).thenReturn(angencies);
        Assert.assertEquals(angencies, manager.getServiceAgencyList(false));

        when(userManager.isPMRole(any())).thenReturn(false);
        when(userManager.getUserSlepService(any())).thenReturn(null);
        
        try {
            manager.getServiceAgencyList(false);
            Assert.fail(NO_SERVICE_MSG);
        } catch(ValidationException e) {
            Assert.assertEquals( ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION, e.getMessage() );
        }

        when(userManager.getUserSlepService(any())).thenReturn("ARMY");
        angencies.add("ARMY");
        Assert.assertEquals(angencies, manager.getServiceAgencyList(false));
    }
    
    @Test
    public void testGetUserDodaacIdList() throws ApplicationException {
        when(userManager.getSlepRoleId(any())).thenReturn(ROLE_PM_ID);
        when(userManager.isPMRole(any())).thenReturn(true);
        Assert.assertNull(manager.getUserDodaacIdList());

        when(userManager.isPMRole(any())).thenReturn(false);
        Assert.assertEquals(0, manager.getUserDodaacIdList().size());

        when(userManager.getSlepRoleId(any())).thenReturn(ROLE_SPM_ID);
        when(userManager.isSPMRole(any())).thenReturn(true);
        when(userManager.getUserSlepService(any())).thenReturn(null);
        
        try {
            manager.getUserDodaacIdList().size();
            Assert.fail("Exception should have been thrown because no DoDAACs assigned to SPM");
        } catch(ValidationException e) {
            Assert.assertEquals(ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION, e.getMessage());
        }

        when(userManager.getUserSlepService(any())).thenReturn("ARMY");
        when(dodaacDao.getDodaacsByCustomerId(any(), any())).thenReturn(null);
        Assert.assertEquals(0, manager.getUserDodaacIdList().size());

        when(userManager.getSlepRoleId(any())).thenReturn(ROLE_SR_ID);
        when(userManager.isSPMRole(any())).thenReturn(false);
        List<SlepDodaacRef> dodaacList = new ArrayList<>();
        SlepDodaacRef dodaacInfo = new SlepDodaacRef();
        dodaacInfo.dodaacId = "W23L16";
        dodaacList.add(dodaacInfo);
        when(userManager.getUserSlepDodaacs(any())).thenReturn(dodaacList);

        Assert.assertEquals(1, manager.getUserDodaacIdList().size());

    }
}
