package logicole.servers.maintenance.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class MaintenanceConfigurationDao extends BaseMaintenanceDao<Configuration> {
    private static final String COLLECTION_NAME = "Configuration";
    private static final Boolean ALLOW_DELETE = false;

    public MaintenanceConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public Configuration getConfigProperty(String propertyName ) {
        Query<Configuration> query = this.getQuery();
        query.field("property").equal(propertyName);
        return query.get();
    }

    public Configuration getMaxUploadSize() {
        Query<Configuration> query = this.getQuery();
        query.field("property").equal("maximumFileUploadSize");
        return query.get();
    }

}
