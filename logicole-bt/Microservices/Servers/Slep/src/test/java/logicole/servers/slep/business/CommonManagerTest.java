package logicole.servers.slep.business;

import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import logicole.common.datamodels.slep.SlepLotStatus;
import logicole.servers.slep.dao.DodaacDao;
import logicole.servers.slep.dao.LotStatusDao;
import logicole.servers.slep.dao.ManufacturerDao;

@RunWith(MockitoJUnitRunner.class)
public class CommonManagerTest {
	@Mock private DodaacDao dodaacDao;
	@Mock private LotStatusDao lotStatusDao;
	@Mock private ManufacturerDao manufacturerDao;
	@Mock private SlepUserManager userManager;

		
	@InjectMocks private CommonManager manager;
	
	@Before
	public void setUp() throws Exception {
		MockitoAnnotations.initMocks(this);
	}
	
	@Test
	public void testGetLotNumberStatusList() {
		List<SlepLotStatus> statuses = new ArrayList<>();
		
		when(lotStatusDao.getLotStatuses()).thenReturn(statuses);
		List<SlepLotStatus> result = manager.getLotNumberStatusList(null);
		
		Assert.assertNotNull(result);
	}
	
	@Test
	public void testGetLotNumberFdaStatusList() {
		List<SlepLotStatus> statuses = new ArrayList<>();
		
		when(lotStatusDao.getLotStatusesByIsFdaStatus(anyBoolean())).thenReturn(statuses);
		List<SlepLotStatus> result = manager.getLotNumberStatusList(true);
		
		Assert.assertNotNull(result);
	}
	
	@Test
	public void testGetInventoryEligibleStatusList() {
		List<SlepLotStatus> statuses = new ArrayList<>();
		
		when(lotStatusDao.getStatusListByInventoryEligibility(true)).thenReturn(statuses);
		List<SlepLotStatus> result = manager.getInventoryEligibleStatusList();
		
		Assert.assertNotNull(result);
	}
	
	@Test
	public void testGetManufacturerList() {
		List<String> manufacturers = new ArrayList<>();
		when(manufacturerDao.getManufacturers()).thenReturn(manufacturers);
		
		List<String> result = manager.getManufacturerList();
		
		Assert.assertNotNull(result);
		verify(manufacturerDao).getManufacturers();
	}
}
