package logicole.servers.businessintelligence;

import logicole.apis.businessintelligence.IBusinessIntelligenceMicroserviceApi;
import logicole.common.datamodels.Configuration;
import logicole.common.servers.servers.Microservice;
import logicole.servers.businessintelligence.business.BIManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class BIMicroservice extends Microservice implements IBusinessIntelligenceMicroserviceApi {
    @Inject
    private BIManager biManager;

    public BIMicroservice() {
        super("Business Intelligence");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = biManager;
    }

    @Override
    public String getJmarToken() {
        return biManager.getJmarToken();
    }

    @Override
    public String getBcsToken(String bcsToken, String bcsUsername) {
        return biManager.getBcsToken(bcsToken, bcsUsername);
    }

    @Override
    public Boolean getBcsSsoEnabled() {
        return biManager.getBcsSsoEnabled();
    }

    @Override
    public String getBcsSsoUrl() {
        return biManager.getBcsSsoUrl();
    }

    @Override
    public String getBcsLandingUrl() {
        return biManager.getBcsLandingUrl();
    }

    @Override
    public Configuration addUpdateConfiguration(Configuration configuration) {
        return biManager.addUpdateConfiguration(configuration);
    }

    @Override
    public List<Configuration> getAllConfigurations() {
        return biManager.getAllConfigurations();
    }

    @Override
    public Configuration getConfigurationByName(String name) {
        return biManager.getConfigurationByName(name);
    }
}
