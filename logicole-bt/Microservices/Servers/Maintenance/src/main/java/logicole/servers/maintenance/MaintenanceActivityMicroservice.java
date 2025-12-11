package logicole.servers.maintenance;

import logicole.apis.maintenance.IMaintenanceActivityMicroserviceApi;
import logicole.common.datamodels.maintenance.activity.MaintenanceActivity;
import logicole.common.servers.servers.Microservice;
import logicole.servers.maintenance.business.MaintenanceActivityManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MaintenanceActivityMicroservice extends Microservice implements IMaintenanceActivityMicroserviceApi {

    @Inject
    private MaintenanceActivityManager maintenanceActivityManager;

    public MaintenanceActivityMicroservice() {
        super("MaintenanceActivity");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = maintenanceActivityManager;
    }

    @Override
    public MaintenanceActivity findById(String id) {
        return maintenanceActivityManager.findById(id);
    }

    @Override
    public MaintenanceActivity createMaintenanceActivity(MaintenanceActivity maintenanceActivity) {
        return maintenanceActivityManager.createMaintenanceActivity(maintenanceActivity);
    }

    @Override
    public List<MaintenanceActivity> getMaintenanceActivities() {
        return maintenanceActivityManager.getMaintenanceActivities();
    }

}
