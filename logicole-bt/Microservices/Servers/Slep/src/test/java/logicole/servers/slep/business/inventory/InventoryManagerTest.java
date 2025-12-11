package logicole.servers.slep.business.inventory;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.slep.*;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.RequestData;
import logicole.servers.slep.business.*;
import logicole.servers.slep.dao.InventoryDao;
import logicole.servers.slep.utils.ErrMsgStr;
import org.bson.types.ObjectId;
import org.junit.*;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class InventoryManagerTest {
	@InjectMocks
	@Spy
	private InventoryManager manager;
	
	@Mock
	private ILogger logger;
	
	@Mock
	private CurrentUserBT currentUserBT; 
	
	@Mock
	private LotNumberManager lotManager;
	
	@Mock
	private CatalogManager catalogManager;
	
	@Mock
	private DodaacManager dodaacManager;
	
	@Mock
	private CommonManager commonManager;

	@Mock
	private SlepUserManager userManager;
	
	@Mock
    private RequestData requestData;
	
	@Mock
	private ObjectMapper objectMapper;
	
	@Mock
	private InventoryDao inventoryDao;
	
	@Rule
	public final ExpectedException expectedException = ExpectedException.none();
	
	private static final String DODAAC_ACCESS_ERR = "User does not have access to dodaac";
	
	private static final String LOT_ID_1 = "4a320007f8580155a0bd0040";
	private static final String LOT_ID_2 = "334e0007f8580155a0bd0041";
	private static final String LOT_ID_3 = "31300007f8580155a0b60006";
	private static final String LOT_ID_4 = "45340007f8580155a0b6000a";
	private static final String LOT_ID_5 = "35410007f85801559f630016";
	private static final String LOT_ID_6 = "39440007f8580155a0db0036";
	private static final String LOT_ID_7 = "56320007f8580155a0db0037";

	@Before
	public void setUp() throws Exception {
		MockitoAnnotations.initMocks(this);
	}

	@Test
	public void testGetInventoryList() throws ApplicationException {
		APIFetchListFilter filter = Mockito.mock(APIFetchListFilter.class); 
		
		List<SlepLotNumber> lotNumberList = new ArrayList<>();
		SlepLotNumber lotNumber = new SlepLotNumber();
		lotNumber.setId(LOT_ID_1);
		lotNumberList.add(lotNumber);
		
		List<SlepInventory> inventoryList = new ArrayList<>();
		
		SlepInventory inventory = new SlepInventory();
		InventoryLotNumber inventoryLotNumber = new InventoryLotNumber();
		inventoryLotNumber.id = LOT_ID_1;
		inventory.addLotNumber(inventoryLotNumber);
		inventoryList.add(inventory);
		
		SlepInventory inventory2 = new SlepInventory();
		InventoryLotNumber inventoryLotNumber2 = new InventoryLotNumber();
		inventoryLotNumber2.id = LOT_ID_2;
		inventory.addLotNumber(inventoryLotNumber2);
		inventoryList.add(inventory2);
		
		SlepInventory inventory3 = new SlepInventory();
		inventoryList.add(inventory3);
		
		/*List<Object> InventoryList = new ArrayList<>();
		Inventory Inventory = new Inventory();
		List<InventoryLotNum> LotNumberList = new ArrayList<>();
		InventoryLotNum inventoryLotNumberInfo = new InventoryLotNum();
		LotNumber LotNumber = new LotNumber();
		LotNumber.nsn = "123";
		inventoryLotNumberInfo.lotNumberInfo = LotNumber;
		LotNumberList.add(inventoryLotNumberInfo);
		Inventory.lotNumbers = LotNumberList;
		InventoryList.add(Inventory);
		InventoryList.add(new Inventory());*/
		
		Map<String, SlepCatalog> nsnCatalog = new HashMap<>();
		SlepCatalog slepCatalog = new SlepCatalog();
		nsnCatalog.put("123", slepCatalog);
		
		Mockito.when(dodaacManager.getUserDodaacIdList()).thenReturn(null);
		Mockito.when(inventoryDao.getInventoriesWithFilter(Mockito.any(APIFetchListFilter.class), Mockito.any(), Mockito.anyBoolean())).thenReturn(inventoryList);
	//	Mockito.when(objectMapper.getList(Mockito.any(), Mockito.anyList(), Mockito.any(PropertyMap.class))).thenReturn(InventoryList);
		List<SlepInventory> result = manager.getInventoryList(filter);
		Assert.assertNotNull(result);
		
		//Mockito.when(lotManager.getLotNumberListByIds(Mockito.anyList())).thenReturn(null);
		List<SlepInventory> result2 = manager.getInventoryList(filter);
		Assert.assertNotNull(result2);
		
		Mockito.when(inventoryDao.getInventoriesWithFilter(Mockito.any(APIFetchListFilter.class), Mockito.any(), Mockito.anyBoolean())).thenReturn(null);
		List<SlepInventory> result3 = manager.getInventoryList(filter);
		Assert.assertNotNull(result3);
	}	
	
	@Test
	public void testGetInventoryDOList() throws ApplicationException {	
		Mockito.when(dodaacManager.getUserDodaacIdList()).thenReturn(null);
		List<SlepInventory> result2 = manager.getInventoryList(null, true);
		Assert.assertTrue(result2.isEmpty());
		
		List<String> dodaacList = new ArrayList<>();
		dodaacList.add("abc");
		
		Mockito.when(dodaacManager.getUserDodaacIdList()).thenReturn(dodaacList);
		List<SlepInventory> result3 = manager.getInventoryList(null, true);
		Assert.assertTrue(result3.isEmpty());
		
		Mockito.when(dodaacManager.getUserDodaacIdList()).thenReturn( Collections.emptyList() );
		expectedException.expect(ApplicationException.class);
		expectedException.expectMessage(ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
		manager.getInventoryList(null, true);
	}	
	
	@Test
	public void testGetAddableLotNumbers() throws ApplicationException {
		SlepInventory inventory = new SlepInventory();
		InventoryLotNumber lotNumber = new InventoryLotNumber();
		lotNumber.id = LOT_ID_1;
		inventory.addLotNumber(lotNumber);
		
		List<SlepLotNumber> LotNumberList = new ArrayList<>();
		LotNumberList.add(new SlepLotNumber());
		
		// ApplicationException expected
		try {
			manager.getAddableLotNumbers("", "", "");
			Assert.fail("Should have thrown exception due to inproper priveleges");
		} catch (ApplicationException e){
			Assert.assertEquals(DODAAC_ACCESS_ERR, e.getMessage());
		}
		
		Mockito.when(dodaacManager.getUserDodaacIdList()).thenReturn(null);
		Mockito.when(inventoryDao.getInventoryByDodaacId(Mockito.anyString())).thenReturn(inventory);
		Mockito.when(userManager.isPMRole()).thenReturn(true);
		List<InventoryLotNumber> result = manager.getAddableLotNumbers("", "", "");
		Assert.assertNotNull(result);
		
		Mockito.when(lotManager.getAddableInventoriedLotNumberListExcludeIds(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(LotNumberList);
		Mockito.when(inventoryDao.getInventoryByDodaacId(Mockito.anyString())).thenReturn(null);
		List<InventoryLotNumber> result2 = manager.getAddableLotNumbers("", "", "");
		Assert.assertNotNull(result2);
	}	
	
	@Test
	public void testCertifyInventory() throws ApplicationException {
		String dodaacId = "FM2020";
		Mockito.when(dodaacManager.getUserDodaacIdList()).thenReturn(Collections.emptyList());
		// ApplicationException expected
		try {
			manager.certifyInventory(dodaacId);
			Assert.fail("Should have thrown exception due to inproper priveleges");
		} catch (ApplicationException e){
			Assert.assertEquals(DODAAC_ACCESS_ERR, e.getMessage());
		}
		
		// Error expected: DoDAAC does not exist		
		Mockito.when(dodaacManager.getUserDodaacIdList()).thenReturn(null);
		Mockito.when(userManager.isPMRole()).thenReturn(true);
		try {
			manager.certifyInventory(dodaacId);
			Assert.fail("Should have thrown exception due to DoDAAC not existing");
		} catch(ApplicationException e) {
			Assert.assertEquals(ErrMsgStr.STR_ERR_INVENTORY_DODAAC_NOT_EXISTS, e.getMessage());
		}

		SlepDodaac slepDodaac = new SlepDodaac();
		slepDodaac._id = ObjectId.get();

		Mockito.when(dodaacManager.getDodaacDOByDodaacId(Mockito.anyString())).thenReturn(slepDodaac);
		Mockito.when(requestData.hasCurrentUserRef()).thenReturn(true);
		Mockito.when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());
		manager.certifyInventory(dodaacId);
	}	
	
	@Test
	@Ignore
	public void testEditInventory() throws ApplicationException {
		String dodaacId = ObjectId.get().toHexString();
		
		// Create new inventory with 6 lines
		List<InventoryLotNumber> inventoryLotNumberList = new ArrayList<>();
		
		SlepLotNumber LotNumber = new SlepLotNumber();
		LotNumber.slepCatalogRef = new SlepCatalogRef();
		LotNumber.slepCatalogRef.nsn = "1";
		LotNumber.lotNum = "a";
		InventoryLotNumber inventoryLotNumberInfo = new InventoryLotNumber();
		inventoryLotNumberInfo.ohQuantity = 10;
		inventoryLotNumberInfo.lotNumberInfo = LotNumber;
		inventoryLotNumberList.add(inventoryLotNumberInfo);
		
		SlepLotNumber LotNumber2 = new SlepLotNumber();
		LotNumber2.slepCatalogRef = new SlepCatalogRef();
		LotNumber2.slepCatalogRef.nsn = "2";
		LotNumber2.lotNum = "b";
		InventoryLotNumber inventoryLotNumberInfo2 = new InventoryLotNumber();
		inventoryLotNumberInfo2.ohQuantity = 15;
		inventoryLotNumberInfo2.comment = "Updating lot";
		inventoryLotNumberInfo2.lotNumberInfo = LotNumber2;
		inventoryLotNumberList.add(inventoryLotNumberInfo2);
		
		SlepLotNumber LotNumber3 = new SlepLotNumber();
		LotNumber3.slepCatalogRef = new SlepCatalogRef();
		LotNumber3.slepCatalogRef.nsn = "3";
		LotNumber3.lotNum = "c";
		InventoryLotNumber inventoryLotNumberInfo3 = new InventoryLotNumber();
		inventoryLotNumberInfo3.ohQuantity = 25;
		inventoryLotNumberInfo3.comment = "Updating lot";
		inventoryLotNumberInfo3.lotNumberInfo = LotNumber3;
		inventoryLotNumberList.add(inventoryLotNumberInfo3);
		
		SlepLotNumber LotNumber4 = new SlepLotNumber();
		LotNumber4.slepCatalogRef = new SlepCatalogRef();
		LotNumber4.slepCatalogRef.nsn = "4";
		LotNumber4.lotNum = "d";
		InventoryLotNumber inventoryLotNumberInfo4 = new InventoryLotNumber();
		inventoryLotNumberInfo4.ohQuantity = 999;
		inventoryLotNumberInfo4.lotNumberInfo = LotNumber4;
		inventoryLotNumberList.add(inventoryLotNumberInfo4);
		
		SlepLotNumber LotNumber5 = new SlepLotNumber();
		LotNumber5.slepCatalogRef = new SlepCatalogRef();
		LotNumber5.slepCatalogRef.nsn = "5";
		LotNumber5.lotNum = "e";
		InventoryLotNumber inventoryLotNumberInfo5 = new InventoryLotNumber();
		inventoryLotNumberInfo5.ohQuantity = 123;
		inventoryLotNumberInfo5.lotNumberInfo = LotNumber5;
		inventoryLotNumberList.add(inventoryLotNumberInfo5);
		
		SlepLotNumber LotNumber6 = new SlepLotNumber();
		LotNumber6.slepCatalogRef = new SlepCatalogRef();
		LotNumber6.slepCatalogRef.nsn = "6";
		LotNumber6.lotNum = "f";
		InventoryLotNumber inventoryLotNumberInfo6 = new InventoryLotNumber();
		inventoryLotNumberInfo6.ohQuantity = 0;
		inventoryLotNumberInfo6.lotNumberInfo = LotNumber6;
		inventoryLotNumberList.add(inventoryLotNumberInfo6);
		
		SlepLotNumber LotNumber7 = new SlepLotNumber();
		LotNumber7.slepCatalogRef = new SlepCatalogRef();
		LotNumber7.slepCatalogRef.nsn = "7";
		LotNumber7.lotNum = "g";
		InventoryLotNumber inventoryLotNumberInfo7 = new InventoryLotNumber();
		inventoryLotNumberInfo7.ohQuantity = 444;
		inventoryLotNumberInfo7.lotNumberInfo = LotNumber7;
		inventoryLotNumberList.add(inventoryLotNumberInfo7);
		
		SlepInventory inventory = new SlepInventory();
		inventory.slepDodaacRef = new SlepDodaacRef();
		inventory.slepDodaacRef.dodaacId = dodaacId;
		inventory.slepLotNumbers = inventoryLotNumberList;
		
		// Create the lot information for those 6 lines
		List<SlepLotNumber> lotNumbers = new ArrayList<>();
		
		SlepLotNumber lotNumber = new SlepLotNumber();
		lotNumber.setId(LOT_ID_1);
		SlepCatalogRef catalog = new SlepCatalogRef();
		catalog.nsn = "1";
		lotNumber.slepCatalogRef = catalog;
		lotNumber.lotNum = "a";
		lotNumbers.add(lotNumber);
		
		SlepLotNumber lotNumber2 = new SlepLotNumber();
		lotNumber2.setId(LOT_ID_2);
		SlepCatalogRef catalog2 = new SlepCatalogRef();
		catalog2.nsn = "2";
		lotNumber2.slepCatalogRef = catalog2;
		lotNumber2.lotNum = "b";
		lotNumbers.add(lotNumber2);
		
		SlepLotNumber lotNumber3 = new SlepLotNumber();
		lotNumber3.setId(LOT_ID_3);
		SlepCatalogRef catalog3 = new SlepCatalogRef();
		catalog3.nsn = "3";
		lotNumber3.slepCatalogRef = catalog3;
		lotNumber3.lotNum = "c";
		lotNumbers.add(lotNumber3);
		
		SlepLotNumber lotNumber4 = new SlepLotNumber();
		lotNumber4.setId(LOT_ID_4);
		SlepCatalogRef catalog4 = new SlepCatalogRef();
		catalog4.nsn = "4";
		lotNumber4.slepCatalogRef = catalog4;
		lotNumber4.lotNum = "d";
		lotNumbers.add(lotNumber4);
		
		SlepLotNumber lotNumber5 = new SlepLotNumber();
		lotNumber5.setId(LOT_ID_5);
		SlepCatalogRef catalog5 = new SlepCatalogRef();
		catalog5.nsn = "5";
		lotNumber5.slepCatalogRef = catalog5;
		lotNumber5.lotNum = "e";
		lotNumbers.add(lotNumber5);
		
		SlepLotNumber lotNumber6 = new SlepLotNumber();
		lotNumber6.setId(LOT_ID_6);
		SlepCatalogRef catalog6 = new SlepCatalogRef();
		catalog6.nsn = "6";
		lotNumber6.slepCatalogRef = catalog6;
		lotNumber6.lotNum = "f";
		lotNumbers.add(lotNumber6);
		
		SlepLotNumber lotNumber7 = new SlepLotNumber();
		lotNumber7.setId(LOT_ID_7);
		SlepCatalogRef catalog7 = new SlepCatalogRef();
		catalog7.nsn = "7";
		lotNumber7.slepCatalogRef = catalog7;
		lotNumber7.lotNum = "g";
		lotNumbers.add(lotNumber7);
		
		// Create existing inventory with 6 lots
		// 4 lots will be updated, 1 lot will be added, 1 lot will remain the same
		SlepInventory inventoryDO = new SlepInventory();
		
		InventoryLotNumber inventoryLotNumber = new InventoryLotNumber();
		inventoryLotNumber.id = LOT_ID_1;
		inventoryLotNumber.ohQuantity = 456;
		inventoryDO.addLotNumber(inventoryLotNumber);
		
		InventoryLotNumber inventoryLotNumber2 = new InventoryLotNumber();
		inventoryLotNumber2.id = LOT_ID_2;
		inventoryLotNumber2.comment = "Updated Lot";
		inventoryLotNumber2.ohQuantity = 987;
		inventoryDO.addLotNumber(inventoryLotNumber2);
		
		InventoryLotNumber inventoryLotNumber3 = new InventoryLotNumber();
		inventoryLotNumber3.id = LOT_ID_3;
		inventoryLotNumber3.ohQuantity = 100;
		inventoryDO.addLotNumber(inventoryLotNumber3);
		
		InventoryLotNumber inventoryLotNumber4 = new InventoryLotNumber();
		inventoryLotNumber4.id = LOT_ID_4;
		inventoryDO.addLotNumber(inventoryLotNumber4);
		
		InventoryLotNumber inventoryLotNumber5 = new InventoryLotNumber();
		inventoryLotNumber5.id = LOT_ID_5;
		inventoryLotNumber5.ohQuantity = 123;
		inventoryDO.addLotNumber(inventoryLotNumber5);
		
		InventoryLotNumber inventoryLotNumber6 = new InventoryLotNumber();
		inventoryLotNumber6.id = LOT_ID_6;
		inventoryLotNumber6.ohQuantity = 888;
		inventoryDO.addLotNumber(inventoryLotNumber6);
		
		// All all lots to be added
		List<SlepLotNumber> LotNumberList = new ArrayList<>();
		LotNumberList.add(LotNumber);
		LotNumberList.add(LotNumber2);
		LotNumberList.add(LotNumber3);
		LotNumberList.add(LotNumber4);
		LotNumberList.add(LotNumber5);
		LotNumberList.add(LotNumber6);
		LotNumberList.add(LotNumber7);

		// Restrict the lots that can be added
		List<SlepLotNumber> LotNumberList2 = new ArrayList<>();
		LotNumberList2.add(LotNumber);
		
		// ApplicationException expected
		try {
			manager.editInventory(inventory);
			Assert.fail("Should have thrown exception due to inproper priveleges");
		} catch (ApplicationException e){
			Assert.assertEquals(DODAAC_ACCESS_ERR, e.getMessage());
		}
		
		// Error expected: DoDAAC does not exist		
		Mockito.when(dodaacManager.getUserDodaacIdList()).thenReturn(null);
		try {
			manager.editInventory(inventory);
			Assert.fail("Should have thrown exception due to DoDAAC not existing");
		} catch (ApplicationException e) {
			Assert.assertEquals(ErrMsgStr.STR_ERR_INVENTORY_DODAAC_NOT_EXISTS, e.getMessage());
		}
		
		SlepDodaac slepDodaac = new SlepDodaac();
		slepDodaac.dodaacId = dodaacId;
		
		// Error expected: Lot number does not exists
		Mockito.when(dodaacManager.getDodaacDOByDodaacId(Mockito.any())).thenReturn(slepDodaac);
		Mockito.when(lotManager.getLotNumberListByLotNumberIdentifiers(Mockito.any())).thenReturn(new ArrayList<>());
		Mockito.when(lotManager.getInventoriedLotNumberListExcludeIds(Mockito.any())).thenReturn(LotNumberList);
		Mockito.when(requestData.hasCurrentUserRef()).thenReturn(true);
		Mockito.when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());

		Mockito.when(inventoryDao.getInventoryByDodaacId(ArgumentMatchers.anyString())).thenReturn(inventory);

		try {
			manager.editInventory(inventory);
			Assert.fail("Should have thrown exception due to Lot Number not existing");
		} catch (ApplicationException e) {
			Assert.assertEquals(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS, e.getMessage());
		}
		
		Mockito.when(lotManager.getLotNumberListByLotNumberIdentifiers(Mockito.any())).thenReturn(lotNumbers);
		manager.editInventory(inventory);
		
		// Error expected: Lot number is not addable
		Mockito.when(lotManager.getInventoriedLotNumberListExcludeIds(Mockito.any())).thenReturn(LotNumberList2);
		Mockito.doNothing().when(manager).validateInventoryList(inventory);
		Mockito.doReturn("FN").when(manager).getCurrentUserFullName();

		try {
			manager.editInventory(inventory);
			Assert.fail("Should have thrown exception due to Lot Number not being addable");
		} catch (ApplicationException e) {
			Assert.assertEquals(ErrMsgStr.STR_ERR_INVENTORY_LOTNUMBER_NOT_ADDABLE, e.getMessage());
		}
		
		Mockito.when(inventoryDao.getInventoryByDodaacId(null)).thenReturn(inventoryDO);
		Mockito.when(lotManager.getInventoriedLotNumberListExcludeIds(Mockito.any())).thenReturn(LotNumberList);
		manager.editInventory(inventory);
		
		Mockito.when(inventoryDao.getInventoryByDodaacId(Mockito.any())).thenReturn(new SlepInventory());
		manager.editInventory(inventory);
	}
}
