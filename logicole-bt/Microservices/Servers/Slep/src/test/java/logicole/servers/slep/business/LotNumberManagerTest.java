package logicole.servers.slep.business;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import logicole.common.datamodels.slep.APIFetchListFilter;

import logicole.common.datamodels.slep.SlepCatalogRef;
import logicole.common.datamodels.slep.LotNumberIdentifier;
import logicole.common.datamodels.slep.LotStatus;
import logicole.common.datamodels.slep.SlepLotNumber;
import logicole.common.datamodels.slep.SlepLotStatus;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.servers.business.RequestData;
import logicole.servers.slep.dao.CatalogDao;
import logicole.servers.slep.dao.LotNumberDao;
import logicole.servers.slep.utils.ErrMsgStr;

@RunWith(MockitoJUnitRunner.class)
public class LotNumberManagerTest {
	
	@InjectMocks
	private LotNumberManager manager;
	
	@Mock
	private SlepUserManager userManager;
	
	@Mock
	private CommonManager commonManager;
	
	@Mock
	private CatalogManager catalogManager;
	
	@Mock
    private RequestData requestData;
	
	@Mock
	private LotNumberDao lotNumDao;
	
	@Mock
	private CatalogDao catalogDao;

	@Mock
    private ILogger logger;
	
	@Mock
	private List<SlepLotStatus> lotStatusList;
	

	private static final LotStatus PENDING_APPROVAL_LOT_STATUS = new LotStatus(1, "NEW LOT NUMBER, PENDING APPROVAL");
	private static final LotStatus TESTING_ELIGIBLE_LOT_STATUS = new LotStatus(2, "ELIGIBLE FOR TESTING");
	private static final LotStatus TESTING_LOT_STATUS = new LotStatus(3, "TESTING");
	private static final LotStatus INSUFFICIENT_INVENTORY_STATUS = new LotStatus(7, "NOT ENOUGH INV (LESS THAN $10K) TO TEST. BUDGET TO REPLACE");

	@Before
	public void setUp() throws Exception {
		MockitoAnnotations.initMocks(this);
	}
	
	@Test
	public void testStart() throws ApplicationException {
		// TODO: No way to test this
		manager.start();
	}

	@Test
	public void testGetLotNumberList() {
		APIFetchListFilter filter = Mockito.mock(APIFetchListFilter.class); 
		
		List<Object> LotNumberList = new ArrayList<>();
		SlepLotNumber lotNumber = new SlepLotNumber();
		LotNumberList.add(lotNumber);
		
		SlepLotStatus lotStatus = new SlepLotStatus();
		lotStatus.statusCode = INSUFFICIENT_INVENTORY_STATUS.statusCode;
		lotStatus.statusDescription = INSUFFICIENT_INVENTORY_STATUS.statusDescription;
		
	//	Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(lotStatus));
	//	Mockito.when(userManager.isPMRole()).thenReturn(true);
		List<SlepLotNumber> result = manager.getLotNumberList(filter, true);
		Assert.assertNotNull(result);
		
		LotStatus lotStatusRef = new LotStatus();
		lotStatusRef.statusDescription = TESTING_ELIGIBLE_LOT_STATUS.statusDescription;
		lotNumber.lotStatusRef = lotStatusRef;
		List<SlepLotNumber> result2 = manager.getLotNumberList(filter, true);
		Assert.assertNotNull(result2);
		
		Mockito.when(lotNumDao.getLotNumbers(Mockito.any(), Mockito.anyBoolean())).thenReturn(null);
		List<SlepLotNumber> result3 = manager.getLotNumberList(null, true);
		Assert.assertNotNull(result3);
		
	//	Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(lotStatus));
	//	Mockito.when(userManager.isPMRole()).thenReturn(false);
		List<SlepLotNumber> result4 = manager.getLotNumberList(filter, true);
		Assert.assertNotNull(result4);
	}
	
	@Test
	public void testGetInventoriedLotNumberListExcludeIds() {
		List<String> ids = new ArrayList<>();
		
		List<SlepLotNumber> result = manager.getInventoriedLotNumberListExcludeIds(ids);
		Assert.assertNotNull(result);
	}
	
	@Test
	public void testGetLotNumbersNotInProject() {
		List<Integer> statusCodes = new ArrayList<>();
		
		List<SlepLotNumber> result = manager.getLotNumbersNotInProject(statusCodes);
		Assert.assertNotNull(result);
	}
	
	@Test
	public void testGetLotNumberById() {
		Mockito.when(lotNumDao.findById(Mockito.anyString())).thenReturn(new SlepLotNumber());
		
		SlepLotNumber result = manager.getLotNumberById("123");
		Assert.assertNotNull(result);
		Mockito.verify(lotNumDao).findById("123");
	}
	
	@Test
	public void testGetLotNumberListByIds() {
		List<String> ids = new ArrayList<>();
		
		List<SlepLotNumber> result = manager.getLotNumberListByIds(ids);
		Assert.assertNotNull(result);
	}
	
	@Test
	public void testGetLotNumberListByLotNumberIdentifiers() {
		List<LotNumberIdentifier> ids = new ArrayList<>();
		
		List<SlepLotNumber> result = manager.getLotNumberListByLotNumberIdentifiers(ids);
		Assert.assertNotNull(result);
	}
	
	@Test
	public void testGetLotNumberDOList() {
		APIFetchListFilter filter = Mockito.mock(APIFetchListFilter.class); 
		

		List<SlepLotNumber> result = manager.getLotNumberList(filter);
		Assert.assertNotNull(result);
		
		List<SlepLotNumber> result2 = manager.getLotNumberList(null);
		Assert.assertNotNull(result2);
	}

	@Test
	public void testGetLotNumberDO() {
		SlepLotNumber lotNumber = Mockito.mock(SlepLotNumber.class);
		
		Mockito.when(lotNumDao.getLotNumberByNsnAndLotNum(Mockito.anyString(), Mockito.anyString())).thenReturn(lotNumber);
		SlepLotNumber result = manager.getLotNumberDO("", "");
		Assert.assertNotNull(result);
		Mockito.verify(lotNumDao).getLotNumberByNsnAndLotNum("", "");

	}
	
	@Test
	public void testGetLotNumberDetails() throws ValidationException {
		SlepLotNumber lotNumber = Mockito.mock(SlepLotNumber.class);
		
		try {
			manager.getLotNumberDetails("", "");
			Assert.fail("Should have thrown exception due to Lot Number not existing");
		} catch (ValidationException e) {
			Assert.assertEquals( ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS, e.getMessage() );
		}
		
		Mockito.when(lotNumDao.getLotNumberByNsnAndLotNum(Mockito.anyString(), Mockito.anyString())).thenReturn(lotNumber);
		SlepLotNumber result2 = manager.getLotNumberDetails("", "");
		Assert.assertNotNull(result2);
	}
	
	@Test
	public void testAddLotNumber() throws ValidationException {
	    SlepLotNumber lotNumber = new SlepLotNumber();
	    SlepCatalogRef catalogRef = new SlepCatalogRef();
	    catalogRef.nsn = "123";
	    lotNumber.slepCatalogRef = catalogRef;
		lotNumber.lotNum = "456";
		lotNumber.manufacturerName = "ABC";
		lotNumber.ndc = "12345-1234-12";
		lotNumber.originalExpDate = new Date();
		lotNumber.lotStatusRef = new LotStatus();
		lotNumber.lotStatusRef.statusCode = INSUFFICIENT_INVENTORY_STATUS.statusCode;
		
		SlepLotStatus lotStatus = new SlepLotStatus();
		lotStatus.statusCode = INSUFFICIENT_INVENTORY_STATUS.statusCode;
		lotStatus.statusDescription = INSUFFICIENT_INVENTORY_STATUS.statusDescription;
		
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(lotStatus));
		Mockito.when(catalogManager.getCatalogRefByNsn(Mockito.anyString())).thenReturn(null);
		
		List<String> manufacturerList = new ArrayList<>();
		Mockito.when(commonManager.getManufacturerList()).thenReturn(manufacturerList);
		
		// Error expected: manufacturer not found
		try {
			manager.addLotNumber(lotNumber);
			Assert.fail("Should have thrown exception since manufacturer did not exist");
		} catch (ValidationException e) {
			Assert.assertEquals( ErrMsgStr.STR_ERR_MANUFACTURER_NOT_AVAIL, e.getMessage() );
		}
		
		manufacturerList.add( lotNumber.manufacturerName );
		
		// Error expected: NSN not found
		try {
			manager.addLotNumber(lotNumber);
			Assert.fail("Should have thrown exception since NSN did not exist");
		} catch (ValidationException e) {
			Assert.assertEquals( ErrMsgStr.STR_ERR_LOTNUMBER_CATALOG_NOT_EXIST, e.getMessage() );
		}

		Mockito.when(catalogManager.getCatalogRefByNsn(Mockito.anyString())).thenReturn(new SlepCatalogRef());
		manager.addLotNumber(lotNumber);
		
		// Error expected: Lot Number already exists
		Mockito.when(lotNumDao.getLotNumberByNsnAndLotNum(Mockito.anyString(), Mockito.anyString())).thenReturn(new SlepLotNumber());
		try {
			manager.addLotNumber(lotNumber);
			Assert.fail("Should have thrown exception since Lot Number already existed");
		} catch (ValidationException e) {
			Assert.assertEquals( ErrMsgStr.STR_ERR_LOTNUMBER_ALREADY_EXISTS, e.getMessage() );
		}
	}
	
	@Test
	public void testEditLotNumberWith2Parameters() throws ValidationException {
	    SlepLotNumber lotNumber = new SlepLotNumber();
	    lotNumber.manufacturerName = "ABC";
	    SlepCatalogRef catalogRef = new SlepCatalogRef();
	    catalogRef.nsn = "123";
	    lotNumber.slepCatalogRef = catalogRef;
	    lotNumber.lotNum = "456";
	    lotNumber.ndc = "12345-1234-12";
	    lotNumber.comment = "testing";
	    lotNumber.originalExpDate = new Date();
	    lotNumber.currentExpDate = new Date();
		LotStatus lotStatusRef = new LotStatus();
		lotStatusRef.statusDescription = TESTING_ELIGIBLE_LOT_STATUS.statusDescription;
		lotStatusRef.statusCode = TESTING_ELIGIBLE_LOT_STATUS.statusCode;
		lotNumber.lotStatusRef = lotStatusRef;

		SlepLotNumber existingLotNumber = new SlepLotNumber();
		existingLotNumber.slepCatalogRef = catalogRef;
		existingLotNumber.lotNum = "456";
		existingLotNumber.updateLotStatus(PENDING_APPROVAL_LOT_STATUS, new Date());
		existingLotNumber.originalExpDate = new Date();

		
		SlepLotStatus lotStatus = new SlepLotStatus();
		lotStatus.statusCode = TESTING_LOT_STATUS.statusCode;
		lotStatus.statusDescription = TESTING_LOT_STATUS.statusDescription;
		
		// Error expected: Lot Number does not exist
		try {
			manager.editLotNumber(lotNumber);
			Assert.fail("Should have thrown exception since Lot Number did not exist");
		} catch (ValidationException e) {
			Assert.assertEquals( ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS, e.getMessage() );
		}
		
		Mockito.when(lotNumDao.getLotNumberByNsnAndLotNum(Mockito.anyString(), Mockito.anyString())).thenReturn(existingLotNumber);
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(lotStatus));
		try {
			manager.editLotNumber(lotNumber);
			Assert.fail("Should have thrown exception since manufacturer did not exist");
		} catch(ValidationException e) {
			Assert.assertEquals( ErrMsgStr.STR_ERR_MANUFACTURER_NOT_AVAIL, e.getMessage() );
		}
		
		List<String> manufacturerList = new ArrayList<>();
		manufacturerList.add(lotNumber.manufacturerName);
		Mockito.when(commonManager.getManufacturerList()).thenReturn(manufacturerList);
		manager.editLotNumber(lotNumber);
	}
	
	@Test
	public void testUpdateLotNumber() {
		SlepLotNumber lotNumber = Mockito.mock(SlepLotNumber.class);
		manager.updateLotNumber(lotNumber);
	}
	
	@Test
	public void testEditLotNumberWith1Parameter() {
		SlepLotNumber lotNumber = Mockito.mock(SlepLotNumber.class);
		lotNumber.slepCatalogRef = new SlepCatalogRef();
		try {
			manager.editLotNumber(lotNumber);
		} catch (ValidationException e) {
			Assert.assertEquals( ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS, e.getMessage() );
		}
	}
	
	@Test
	public void testApprovalProcessLotNumber() throws ValidationException {
		SlepLotNumber lotNumber = new SlepLotNumber();
		lotNumber.updateLotStatus(INSUFFICIENT_INVENTORY_STATUS, new Date());
		SlepCatalogRef catalogRef = new SlepCatalogRef();
		catalogRef.nsn = "123";
	    lotNumber.slepCatalogRef = catalogRef;
		lotNumber.lotNum = "456";
		lotNumber.lotStatusRef.statusDescription = INSUFFICIENT_INVENTORY_STATUS.statusDescription;
		lotNumber.originalExpDate = new Date();
		lotNumber.ndc = "11111-1111-11";

		SlepLotStatus LotStatus = new SlepLotStatus();
		LotStatus.statusCode = INSUFFICIENT_INVENTORY_STATUS.statusCode;
		LotStatus.statusDescription = INSUFFICIENT_INVENTORY_STATUS.statusDescription;
			
		// Error expected: Lot Number does not exist
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(LotStatus));
		Mockito.when(requestData.hasCurrentUserRef()).thenReturn(true);
		Mockito.when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());
		
		try {
			manager.approvalProcessLotNumber(lotNumber);
			Assert.fail("Should have thrown exception since Lot Number did not exist");
		} catch (ValidationException e) {
			Assert.assertEquals( ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS, e.getMessage() );
		}
		
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(LotStatus));
		Mockito.when(lotNumDao.getLotNumberByNsnAndLotNum(Mockito.anyString(), Mockito.anyString())).thenReturn(lotNumber);
		manager.approvalProcessLotNumber(lotNumber);
		
		// Error expected: Cannot approve a Lot that is in Testing status
		lotNumber.lotStatusRef.statusDescription = TESTING_LOT_STATUS.statusDescription;
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(LotStatus));
		try {
			manager.approvalProcessLotNumber(lotNumber);
			Assert.fail("Should have thrown exception since Lot Number is not in the correct status");
		} catch (ValidationException e) {
			Assert.assertEquals( ErrMsgStr.STR_ERR_LOTNUMBER_APPROVAL_STATUS, e.getMessage() );
		}
	}
	
	@Test
	public void testGetStatusFromTx() {
		SlepLotStatus lotStatus = new SlepLotStatus();
		lotStatus.statusCode = TESTING_LOT_STATUS.statusCode;
		lotStatus.statusDescription = TESTING_LOT_STATUS.statusDescription;
		
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(lotStatus));
		
		SlepLotStatus result = manager.getStatusFromTx(lotStatus.statusDescription);
		Assert.assertNotNull(lotStatus.statusDescription, result.statusDescription);
	}
	
	@Test
	public void testGetStatusFromCd() {
		SlepLotStatus lotStatus = new SlepLotStatus();
		lotStatus.statusCode = TESTING_LOT_STATUS.statusCode;
		lotStatus.statusDescription = TESTING_LOT_STATUS.statusDescription;
		
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(lotStatus));
		SlepLotStatus result = manager.getStatusFromCd(lotStatus.statusCode);
		Assert.assertEquals(lotStatus.statusCode, result.statusCode);
		
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(lotStatus));
		SlepLotStatus result2 = manager.getStatusFromCd(TESTING_ELIGIBLE_LOT_STATUS.statusCode);
		Assert.assertNull(result2);
	}
	
	@Test
	public void testGetStatusCdFromTx() {
		SlepLotStatus lotStatus = new SlepLotStatus();
		lotStatus.statusCode = TESTING_LOT_STATUS.statusCode;
		lotStatus.statusDescription = TESTING_LOT_STATUS.statusDescription;
		
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(lotStatus));
		
		Integer result = manager.getStatusCdFromTx(lotStatus.statusDescription);
		Assert.assertEquals(lotStatus.statusCode, result);
	}
	
	@Test
	public void testGetStatusTxFromCd() {
		SlepLotStatus lotStatus = new SlepLotStatus();
		lotStatus.statusCode = TESTING_LOT_STATUS.statusCode;
		lotStatus.statusDescription = TESTING_LOT_STATUS.statusDescription;
		
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(lotStatus));
		
		String result = manager.getStatusTxFromCd(lotStatus.statusCode);
		Assert.assertEquals(lotStatus.statusDescription, result);
	}
	
	@Test
	public void testUpdateLotNumbersWithProject() {
		List<String> ids = new ArrayList<>();
		
		SlepLotStatus lotStatus = new SlepLotStatus();
		lotStatus.statusCode = TESTING_LOT_STATUS.statusCode;
		lotStatus.statusDescription = TESTING_LOT_STATUS.statusDescription;
		
		Mockito.when(lotStatusList.stream()).thenReturn(Stream.of(lotStatus));
		
		int result = manager.updateLotNumbersWithProject(ids, "");
		Assert.assertEquals(0, result);
	}
	
	@Test
	public void testRemoveProjectFromLotNumbers() {
		List<String> ids = new ArrayList<>();
		
		ArrayList<SlepLotNumber> lotNumbers = new ArrayList<>();
		
		SlepLotNumber lotNumber = new SlepLotNumber();
		lotNumber.updateLotStatus(TESTING_ELIGIBLE_LOT_STATUS, new Date());
		lotNumber.updateLotStatus(TESTING_LOT_STATUS, new Date());
		lotNumbers.add(lotNumber);
		lotNumbers.add(new SlepLotNumber());
		
		Mockito.when(lotNumDao.findByIds(Mockito.anyList())).thenReturn(lotNumbers);
		int result = manager.removeProjectFromLotNumbers(ids);
		Assert.assertEquals(0, result);
	}
	
	@Test
	public void testMoveProjectIdFromCurrentToPrevious() {
		int result = manager.moveProjectIdFromCurrentToPrevious("");
		Assert.assertEquals(0, result);
	}

}
