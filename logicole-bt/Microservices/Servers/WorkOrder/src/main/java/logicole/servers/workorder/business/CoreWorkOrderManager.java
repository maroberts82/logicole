package logicole.servers.workorder.business;

import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.workorder.AssociateWorkOrder;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.servers.workorder.dao.CoreWorkOrderDao;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@ApplicationScoped
public class CoreWorkOrderManager extends BaseWorkOrderManager {

    @Inject
    private CoreWorkOrderDao coreWorkOrderDao;

    @PostConstruct
    private void initialize() {
        this.baseMongoDao = coreWorkOrderDao;
    }

    public WorkOrder findById(String id) {
        return coreWorkOrderDao.findById(id);
    }

    public List<WorkOrder> getAssociateWorkOrders(String workOrderId) {
        return coreWorkOrderDao.getAssociateWorkOrders(workOrderId);
    }

    public List<WorkOrder> getAssociateAndNonAssociateWorkOrders(String workOrderId) {
        return coreWorkOrderDao.getAssociateAndNonAssociateWorkOrders(workOrderId);
    }

    public WorkOrder updateAssociateWorkOrders(WorkOrder workOrder) {
        WorkOrder persisted = coreWorkOrderDao.findById(workOrder.getId());
        List<AssociateWorkOrder> currentAssociateWorkOrders = persisted.associateWorkOrders;
        List<AssociateWorkOrder> newAssociateWorkOrders = workOrder.associateWorkOrders;
        String currentWorkOrderNumber = workOrder.workOrderNumber;
        unassociateWorkOrders(currentWorkOrderNumber, currentAssociateWorkOrders, newAssociateWorkOrders);
        associateWorkOrders(currentWorkOrderNumber, currentAssociateWorkOrders, newAssociateWorkOrders);

        return coreWorkOrderDao.updateAssociateWorkOrders(workOrder);
    }

    private void unassociateWorkOrders(String currentWorkOrderNumber, List<AssociateWorkOrder> currentAssociateWorkOrders, List<AssociateWorkOrder> newAssociateWorkOrders) {
        List<String> workOrderAssociationsToRemove = new ArrayList<>();
        currentAssociateWorkOrders.forEach(currentAssociateWorkOrder -> {
            boolean workOrderNumberInList = isWorkOrderNumberInList(currentAssociateWorkOrder.workOrderNumber, newAssociateWorkOrders);
            if (!workOrderNumberInList) {
                workOrderAssociationsToRemove.add(currentAssociateWorkOrder.workOrderNumber);
            }
        });
        workOrderAssociationsToRemove.forEach(workOrderNeedingRemoving -> removeAssociateWorkOrder(workOrderNeedingRemoving, currentWorkOrderNumber));
    }

    private void associateWorkOrders(String currentWorkOrderNumber, List<AssociateWorkOrder> currentAssociateWorkOrders, List<AssociateWorkOrder> newAssociateWorkOrders) {
        List<String> workOrderAssociationsToAdd = new ArrayList<>();
        newAssociateWorkOrders.forEach(newAssociateWorkOrder -> {
            boolean workOrderNumberInList = isWorkOrderNumberInList(newAssociateWorkOrder.workOrderNumber, currentAssociateWorkOrders);
            if (!workOrderNumberInList) {
                workOrderAssociationsToAdd.add(newAssociateWorkOrder.workOrderNumber);
            }
        });
        workOrderAssociationsToAdd.forEach(workOrderNeedingAssociating -> addAssociateWorkOrder(workOrderNeedingAssociating, currentWorkOrderNumber));
    }

    private boolean isWorkOrderNumberInList(String workOrderNumber, List<AssociateWorkOrder> associateWorkOrders) {
        return associateWorkOrders.stream().anyMatch(associateWorkOrder -> Objects.equals(associateWorkOrder.workOrderNumber, workOrderNumber));
    }

    public void addAssociateWorkOrder(String workOrderNumber, String workOrderNumberToAdd) {
        WorkOrder workOrder = coreWorkOrderDao.findByWorkOrderNumber(workOrderNumber);
        boolean workOrderNumberAlreadyAdded = workOrder.associateWorkOrders.stream().anyMatch(associateWorkOrder -> Objects.equals(associateWorkOrder.workOrderNumber, workOrderNumberToAdd));
        if (!workOrderNumberAlreadyAdded) {
            AssociateWorkOrder associateWorkOrder = new AssociateWorkOrder();
            associateWorkOrder.workOrderNumber = workOrderNumberToAdd;
            workOrder.associateWorkOrders.add(associateWorkOrder);
        }
        coreWorkOrderDao.updateAssociateWorkOrders(workOrder);
    }

    public void removeAssociateWorkOrder(String workOrderNumber, String workOrderNumberToRemove) {
        WorkOrder workOrder = coreWorkOrderDao.findByWorkOrderNumber(workOrderNumber);
        workOrder.associateWorkOrders.removeIf(associateWorkOrder -> Objects.equals(associateWorkOrder.workOrderNumber, workOrderNumberToRemove));
        coreWorkOrderDao.updateAssociateWorkOrders(workOrder);
    }

    public ESearchEngine getWorkOrderSearchEngine() {
        String workOrderSearchEngine = getConfigValue("coreWorkOrderSearchEngine");

        if (workOrderSearchEngine != null) {
            return searchHelper.getSearchEngine(workOrderSearchEngine);
        } else {
            return null;
        }
    }

    public SearchResult<WorkOrder> getWorkOrderSearchResults(SearchInput searchInput) {
        SearchResult<WorkOrder> searchResult = new SearchResult<>();
        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);
        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("coreWorkOrderSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("coreWorkOrderSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("coreWorkOrderTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("coreWorkOrderProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("coreWorkOrderSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("coreWorkOrderSearchResultLimit"));
        List<Document> returnDocuments = coreWorkOrderDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, WorkOrder.class, searchResult);

        return searchResult;
    }
}
