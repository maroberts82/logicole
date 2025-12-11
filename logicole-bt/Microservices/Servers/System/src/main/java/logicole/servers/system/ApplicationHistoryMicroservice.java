package logicole.servers.system;

import logicole.apis.system.IApplicationHistoryMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.history.ApplicationHistory;
import logicole.common.datamodels.system.ApplicationHistorySearch;
import logicole.common.general.exception.InvalidDataException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.system.business.ApplicationHistoryManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ApplicationHistoryMicroservice extends Microservice implements IApplicationHistoryMicroserviceApi {
    @Inject
    private ApplicationHistoryManager applicationHistoryManager;

    public ApplicationHistoryMicroservice() {
        super("System Application History");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = applicationHistoryManager;
    }

    @Override
    public List<ApplicationHistory> findByInputParameterId(String id) {
        return applicationHistoryManager.findByInputParameterId(id);
    }

    @Override
    public String getApplicationHistory(ApplicationHistorySearch applicationHistorySearch)  {
        return applicationHistoryManager.getApplicationHistory(applicationHistorySearch);
    }

    @Override
    public List<ApplicationHistory> findByApplication(String application) {
        return applicationHistoryManager.findByApplication(application);
    }

    @Override
    public List<ApplicationHistory> findByUser(String userId) {
        return applicationHistoryManager.findByUser(userId);
    }

}
