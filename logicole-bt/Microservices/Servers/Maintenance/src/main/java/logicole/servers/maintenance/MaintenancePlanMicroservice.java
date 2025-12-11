package logicole.servers.maintenance;

import logicole.apis.maintenance.IMaintenancePlanMicroserviceApi;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.plan.MaintenanceInterval;
import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanUpdateWrapper;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.servers.servers.Microservice;
import logicole.servers.maintenance.business.MaintenancePlanManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MaintenancePlanMicroservice extends Microservice implements IMaintenancePlanMicroserviceApi {

    public MaintenancePlanMicroservice() {
        super("Maintenance Plan");
    }

    @Inject
    private MaintenancePlanManager maintenancePlanManager;

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = maintenancePlanManager;
    }

    @Override
    public MaintenancePlan findById(String id) {
        return maintenancePlanManager.findById(id);
    }

    @Override
    public MaintenancePlan createMaintenancePlan(MaintenancePlan maintenancePlan) {
        return maintenancePlanManager.createMaintenancePlan(maintenancePlan);
    }

    @Override
    public MaintenancePlanUpdateWrapper updateMaintenancePlanDetail(MaintenancePlan maintenancePlan) {
        return maintenancePlanManager.updateMaintenancePlanDetail(maintenancePlan);
    }

    @Override
    public MaintenancePlanUpdateWrapper updateSiteProcedureForAgencyPlan(MaintenancePlan maintenancePlan, String ancestry) {
        return maintenancePlanManager.updateSiteProcedureForAgencyPlan(maintenancePlan, ancestry);
    }

    @Override
    public MaintenancePlan cloneMaintenancePlan(String id, Integer level) {
        return maintenancePlanManager.cloneMaintenancePlan(id, level);
    }

    @Override
    public SearchResult<MaintenancePlan> getMaintenancePlanSearchResults(SearchInput searchInput, String ancestry, Integer level) {
        return maintenancePlanManager.getMaintenancePlanSearchResults(searchInput, ancestry, level);
    }

    @Override
    public List<MaintenanceInterval> getMaintenanceIntervals() {
        return maintenancePlanManager.getMaintenanceIntervals();
    }

    @Override
    public MaintenancePlan deleteById(String id) {
        return maintenancePlanManager.deleteById(id);
    }

    @Override
    public List<MaintenancePlan> getMaintenancePlansForMaintenanceProcedure(String id) {
        return maintenancePlanManager.getMaintenancePlansForMaintenanceProcedure(id);
    }

    @Override
    public void updateMaintenanceProcedureReferences(MaintenanceProcedure maintenanceProcedure) {
        maintenancePlanManager.updateMaintenanceProcedureReferences(maintenanceProcedure);
    }
}
