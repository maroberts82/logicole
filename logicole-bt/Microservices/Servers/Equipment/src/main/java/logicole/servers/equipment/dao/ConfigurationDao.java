package logicole.servers.equipment.dao;

import logicole.common.servers.persistence.BaseConfigurationDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ConfigurationDao extends BaseConfigurationDao {

    private static final String DATABASE_NAME = "dmlesEquipment";

    public ConfigurationDao() {
        super(DATABASE_NAME);
    }
}
