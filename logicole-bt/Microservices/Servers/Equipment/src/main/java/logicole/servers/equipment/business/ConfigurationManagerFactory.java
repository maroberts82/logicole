package logicole.servers.equipment.business;

import logicole.common.servers.business.BaseConfigurationManagerFactory;
import logicole.servers.equipment.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;

@ApplicationScoped
public class ConfigurationManagerFactory extends BaseConfigurationManagerFactory {

    @Inject
    private ConfigurationDao configurationDao;

    @Produces
    public EquipmentConfigurationManager buildConfigurationManager() {
        return new EquipmentConfigurationManager(configurationDao);
    }

}
