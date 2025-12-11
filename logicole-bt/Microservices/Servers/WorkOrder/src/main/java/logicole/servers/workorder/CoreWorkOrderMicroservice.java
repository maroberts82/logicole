package logicole.servers.workorder;

import logicole.apis.workorder.ICoreWorkOrderMicroserviceApi;
import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.servers.Microservice;
import logicole.servers.workorder.business.CoreWorkOrderManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CoreWorkOrderMicroservice extends Microservice implements ICoreWorkOrderMicroserviceApi {
    @Inject
    private CoreWorkOrderManager coreWorkOrderDao;

    public CoreWorkOrderMicroservice() {
        super("Core Work Order");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        this.manager = coreWorkOrderDao;
    }

    @Override
    public WorkOrder findById(String id) {
        return coreWorkOrderDao.findById(id);
    }

    @Override
    public List<Configuration> getAllConfigurations() {
        return null;
    }

    @Override
    public Configuration addUpdateConfiguration(Configuration configuration) {
        return null;
    }

    @Override
    public Configuration getConfiguration(String id) {
        return null;
    }

    @Override
    public Configuration getConfigurationByName(String name) {
        return null;
    }

    @Override
    public List<WorkOrder> getAssociateWorkOrders(String workOrderId) {
        return coreWorkOrderDao.getAssociateWorkOrders(workOrderId);
    }

    @Override
    public List<WorkOrder> getAssociateAndNonAssociateWorkOrders(String workOrderId) {
        return coreWorkOrderDao.getAssociateAndNonAssociateWorkOrders(workOrderId);
    }

    @Override
    public WorkOrder updateAssociateWorkOrders(WorkOrder workOrder) {
        return coreWorkOrderDao.updateAssociateWorkOrders(workOrder);
    }

    @Override
    public ESearchEngine getWorkOrderSearchEngine() {
        return coreWorkOrderDao.getWorkOrderSearchEngine();
    }

    @Override
    public SearchResult<WorkOrder> getWorkOrderSearchResults(SearchInput searchInput) {
        return coreWorkOrderDao.getWorkOrderSearchResults(searchInput);
    }
}
