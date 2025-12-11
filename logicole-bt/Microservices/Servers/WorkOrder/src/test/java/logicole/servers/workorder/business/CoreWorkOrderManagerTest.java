package logicole.servers.workorder.business;

import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.workorder.AssociateWorkOrder;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.workorder.dao.ConfigurationDao;
import logicole.servers.workorder.dao.CoreWorkOrderDao;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CoreWorkOrderManagerTest {

    @Mock
    private CoreWorkOrderDao coreWorkOrderDao;
    @Mock
    private ConfigurationDao workOrderConfigurationDao;
    @Spy
    private SearchHelper searchHelper;

    @Spy
    @InjectMocks
    private CoreWorkOrderManager coreWorkOrderManager;

    private void mockFindById(WorkOrder workOrder) {
        when(coreWorkOrderDao.findById(workOrder.getId())).thenReturn(workOrder);
    }

    private void mockFindByWorkOrderNumber(WorkOrder workOrder) {
        when(coreWorkOrderDao.findByWorkOrderNumber(workOrder.workOrderNumber)).thenReturn(workOrder);
    }

    private WorkOrder createMockWorkOrder(String workOrderNumber) {
        WorkOrder workOrder = new WorkOrder();
        workOrder._id = new ObjectId();
        workOrder.workOrderNumber = workOrderNumber;
        return workOrder;
    }

    private AssociateWorkOrder convertToAssociatedWorkOrder(WorkOrder workOrder) {
        AssociateWorkOrder associateWorkOrder = new AssociateWorkOrder();
        associateWorkOrder.workOrderNumber = workOrder.workOrderNumber;
        return associateWorkOrder;
    }

    private WorkOrder copyWorkOrder(WorkOrder workOrder) {
        WorkOrder copy = new WorkOrder();
        copy.workOrderNumber = workOrder.workOrderNumber;
        copy._id = workOrder._id;
        return copy;
    }

    private void mockGetConfigProperty(String property, String value) {
        Configuration configuration = new Configuration();
        configuration.property = property;
        configuration.value = value;
        when(workOrderConfigurationDao.getConfigProperty(Mockito.eq(property))).thenReturn(configuration);
    }

    private void mockDefaultGetConfigProperty() {
        doReturn(new CurrentUserBtRef()).when(coreWorkOrderManager).getCurrentUser();
        Configuration configuration = new Configuration();
        configuration.property = "default";
        configuration.value = "default";
        when(workOrderConfigurationDao.getConfigProperty(Mockito.any())).thenReturn(configuration);
    }

    @Test
    public void findById_withId_thenReturnWorkOrder() {
        WorkOrder testWorkOrder = new WorkOrder();
        ObjectId testId = new ObjectId();
        testWorkOrder._id = testId;
        when(coreWorkOrderDao.findById(testId.toString())).thenReturn(testWorkOrder);
        WorkOrder actual = coreWorkOrderManager.findById(testId.toString());
        assertEquals(testId.toString(), actual.getId());
    }

    @Test
    public void getAssociateWorkOrders_withId_thenReturnListOfWorkOrders() {
        ObjectId workOrderId = new ObjectId();
        List<WorkOrder> workOrderList = new ArrayList<>();
        when(coreWorkOrderDao.getAssociateWorkOrders(workOrderId.toString())).thenReturn(workOrderList);
        List<WorkOrder> actualWorkOrderList = coreWorkOrderManager.getAssociateWorkOrders(workOrderId.toString());
        assertEquals(workOrderList, actualWorkOrderList);
    }

    @Test
    public void getAssociateAndNonAssociateWorkOrders_withId_thenReturnListOfWorkOrders() {
        ObjectId workOrderId = new ObjectId();
        List<WorkOrder> workOrderList = new ArrayList<>();
        when(coreWorkOrderDao.getAssociateAndNonAssociateWorkOrders(workOrderId.toString())).thenReturn(workOrderList);
        List<WorkOrder> actualWorkOrderList = coreWorkOrderManager.getAssociateAndNonAssociateWorkOrders(workOrderId.toString());
        assertEquals(workOrderList, actualWorkOrderList);
    }

    @Test
    public void updateAssociateWorkOrders_withRemovedWorkOrderAssociation_thenRemoveWorkOrderAssociation() {
        WorkOrder persisted = createMockWorkOrder("persistedNumber");
        WorkOrder associated = createMockWorkOrder("associatedNumber");
        persisted.associateWorkOrders.add(convertToAssociatedWorkOrder(associated));
        mockFindById(persisted);
        mockFindByWorkOrderNumber(associated);
        when(coreWorkOrderDao.updateAssociateWorkOrders(Mockito.any()))
                .thenAnswer((invocation) -> invocation.getArgument(0));

        WorkOrder actual = coreWorkOrderManager.updateAssociateWorkOrders(copyWorkOrder(persisted));
        assertEquals(0, actual.associateWorkOrders.size());
    }

    @Test
    public void updateAssociateWorkOrders_withAddWorkOrderAssociation_thenAddWorkOrderAssociation() {
        WorkOrder persisted = createMockWorkOrder("persistedNumber");
        WorkOrder associated = createMockWorkOrder("associatedNumber");
        mockFindById(persisted);
        mockFindByWorkOrderNumber(associated);
        when(coreWorkOrderDao.updateAssociateWorkOrders(Mockito.any()))
                .thenAnswer((invocation) -> invocation.getArgument(0));

        WorkOrder workOrder = copyWorkOrder(persisted);
        workOrder.associateWorkOrders.add(convertToAssociatedWorkOrder(associated));

        WorkOrder actual = coreWorkOrderManager.updateAssociateWorkOrders(workOrder);
        assertEquals(1, actual.associateWorkOrders.size());
    }


    @Test
    public void addAssociateWorkOrder_withWorkOrdersToBeAdded_thenAddWorkOrderAssociation() {
        WorkOrder persisted = createMockWorkOrder("persistedNumber");
        WorkOrder associated = createMockWorkOrder("associatedNumber");
        mockFindByWorkOrderNumber(persisted);

        when(coreWorkOrderDao.updateAssociateWorkOrders(Mockito.any()))
                .thenAnswer((invocation) -> {
                    WorkOrder actual = invocation.getArgument(0);
                    assertEquals(1, actual.associateWorkOrders.size());
                    return null;
                });

        coreWorkOrderManager.addAssociateWorkOrder(persisted.workOrderNumber, associated.workOrderNumber);
    }

    @Test
    public void removeAssociateWorkOrder_withWorkOrdersToBeRemoved_thenRemoveWorkOrderAssociation() {
        WorkOrder persisted = createMockWorkOrder("persistedNumber");
        WorkOrder associated = createMockWorkOrder("associatedNumber");
        mockFindByWorkOrderNumber(persisted);

        when(coreWorkOrderDao.updateAssociateWorkOrders(Mockito.any()))
                .thenAnswer((invocation) -> {
                    WorkOrder actual = invocation.getArgument(0);
                    assertEquals(0, actual.associateWorkOrders.size());
                    return null;
                });

        coreWorkOrderManager.removeAssociateWorkOrder(persisted.workOrderNumber, associated.workOrderNumber);
    }

    @Test
    public void getWorkOrderSearchEngine_withSearchEngineConfig_thenReturnWorkOrderSearchEngine() {
        mockGetConfigProperty("coreWorkOrderSearchEngine", "Elastic");
        ESearchEngine actual = coreWorkOrderManager.getWorkOrderSearchEngine();
        assertEquals(ESearchEngine.ELASTIC, actual);
    }

    @Test
    public void getWorkOrderSearchEngine_withNoSearchEngineConfig_thenReturnNull() {
        mockGetConfigProperty("coreWorkOrderSearchEngine", null);
        ESearchEngine actual = coreWorkOrderManager.getWorkOrderSearchEngine();
        assertNull(actual);
    }

    @Test
    public void getWorkOrderSearchResults_withSearchInput_thenReturnSearchResults() {
        WorkOrder expected = createMockWorkOrder("expectedNumber");

        doNothing().when(searchHelper).includeAncestrySearchCriteria(Mockito.any(), Mockito.any());
        mockDefaultGetConfigProperty();
        mockGetConfigProperty("coreWorkOrderSearchResultLimit", "100");

        doAnswer((invocation) -> {
            SearchResult<WorkOrder> searchResults = invocation.getArgument(3);
            searchResults.results = new ArrayList<>();
            searchResults.results.add(expected);
            return null;
        }).when(searchHelper).parseSearchResult(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());

        when(coreWorkOrderDao.aggregateSearch(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.anyInt(), Mockito.any())).thenReturn(new ArrayList<>());

        SearchResult<WorkOrder> actualResults = coreWorkOrderManager.getWorkOrderSearchResults(new SearchInput());
        assertEquals(expected.workOrderNumber, actualResults.results.get(0).workOrderNumber);
    }
}