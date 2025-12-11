package logicole.servers.abi.business.item;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.abi.item.ItemUpdateRequest;
import logicole.common.datamodels.abi.item.ItemUpdateResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.servers.business.RequestData;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.SearchTextValuesManager;
import logicole.servers.abi.dao.item.ItemDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ItemUpdateManagerTest {
    @InjectMocks
    private ItemUpdateManager itemUpdateManager;
    @Mock
    private ItemDao itemDao;
    @Mock
    private PostProcessManager postProcessManager;
    @Mock
    private ItemManager itemManager;
    @Mock
    protected RequestData requestData;
    @Mock
    protected ItemChangeHistoryManager itemChangeHistoryManager;
    @Mock
    protected SearchTextValuesManager searchTextValuesManager;

    private List<String> fieldNames;

    @Before
    public void before() {
        fieldNames = new ArrayList<>();
        fieldNames.add("enterpriseProductIdentifier");
        fieldNames.add("manufacturer");
        fieldNames.add("manufacturerCatalogNumber");
        fieldNames.add("ndc");

        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Spanky McFardle, Esquire";
        currentUserBtRef.currentOrgId = "McFardle Industries";
        currentUserBtRef.pkiDn = "pkidn.for.spanky";
        currentUserBtRef.orgTypeId = "commercial";
        currentUserBtRef.correlationId = "spanky.corr";
        currentUserBtRef.organizationRef = new OrganizationRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
    }

    @Test
    public void testUpdateItemFieldsNoChanges() {
        ItemUpdateRequest itemUpdateRequest = new ItemUpdateRequest();
        itemUpdateRequest.initialItem = createItemRecord("epi100", "mfr100", "catnum100", "000000");
        itemUpdateRequest.updatedItem = createItemRecord("epi100", "mfr100", "catnum100", "000000");

        when(postProcessManager.postProcessItem(any(), any())).thenReturn(itemUpdateRequest.updatedItem);
        ItemUpdateResult result = itemUpdateManager.updateItemFields(itemUpdateRequest, fieldNames);

        System.out.println("testUpdateItemFieldsNoChanges() Result: " + jsonStringify(result));
        Assert.assertTrue("updatedSuccessfully should be true.", result.updatedSuccessfully);
        Assert.assertTrue("updatedFieldCount should be 0", result.updatedFieldCount == 0);
    }

    @Test
    public void testUpdateItemFieldsNoBackgroundChanges() {
        ItemUpdateRequest itemUpdateRequest = new ItemUpdateRequest();
        itemUpdateRequest.initialItem = createItemRecord("epi100", "mfr100", "catnum100", "000000");
        itemUpdateRequest.updatedItem = createItemRecord("epi100a", "mfr100", "catnum100", "000200");

        Item databaseItem = createItemRecord("epi100", "mfr100", "catnum100", "000000");
        CurrentUserBtRef currentUser = mock(CurrentUserBtRef.class);
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUser);
        when(postProcessManager.postProcessItem(any(), any())).thenReturn(itemUpdateRequest.updatedItem);
        when(itemDao.findById(any())).thenReturn(databaseItem);
        ItemUpdateResult result = itemUpdateManager.updateItemFields(itemUpdateRequest, fieldNames);
        System.out.println("testUpdateItemFieldsNoBackgroundChanges() Result: " + jsonStringify(result));

        Assert.assertTrue("updatedSuccessfully should be true.", result.updatedSuccessfully);
        Assert.assertTrue("updatedFieldCount should be 2", result.updatedFieldCount == 2);
    }

    @Test
    public void testUpdateItemFieldsBackgroundChanges() {
        ItemUpdateRequest itemUpdateRequest = new ItemUpdateRequest();
        itemUpdateRequest.initialItem = createItemRecord("epi100", "mfr100", "catnum100", "000000");
        itemUpdateRequest.updatedItem = createItemRecord("epi100a", "mfr100", "catnum100", "000200");

        Item databaseItem = createItemRecord("epi100b", "mfr100b", "catnum100b", "000000");

        when(postProcessManager.postProcessItem(any(), any())).thenReturn(itemUpdateRequest.updatedItem);
        when(itemDao.findById(any())).thenReturn(databaseItem);
        ItemUpdateResult result = itemUpdateManager.updateItemFields(itemUpdateRequest, fieldNames);
        System.out.println("testUpdateItemFieldsBackgroundChanges() Result: " + jsonStringify(result));

        Assert.assertFalse("updatedSuccessfully should be false.", result.updatedSuccessfully);
        Assert.assertTrue("updatedFieldCount should be 0", result.updatedFieldCount == 0);
        // both users changed EPI
        Assert.assertTrue("conflictField size should be 1", result.updateConflicts.size() == 1);
    }

    @Test
    public void testSaveItem() {
        Item itemRecord = createItemRecord("aaa-111-222", "Spanky Industries", "aaa11", "11122233344");
        Item updatedItemRecord = itemRecord;
        when(itemDao.save(itemRecord)).thenReturn(updatedItemRecord);
        Item result = itemUpdateManager.saveItem(itemRecord);
    }

    @Test
    public void testGetAllModelFields() {
        List<Field> fields = itemUpdateManager.getAllModelFields();
    }

    @Test
    public void testCreateDefaultItem() {
        Item item = itemUpdateManager.createDefaultItem();
    }

    private Item createItemRecord(String epi, String mfr, String catNum, String ndc) {
        Item item = new Item();
        item.enterpriseProductIdentifier = epi;
        item.manufacturer = mfr;
        item.manufacturerCatalogNumber = catNum;
        item.ndc = ndc;
        return item;
    }

    private String jsonStringify(Object object) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        try {
            return mapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            return "Error serializing object to JSON.";
        }
    }
}
