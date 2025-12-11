package logicole.servers.inventory.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ConfigurationDao extends BaseInventoryDao<Configuration> {
    private static final String COLLECTION_NAME = "Configuration";
    private static final String PROPERTY = "property";

    public ConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME);
    }

    public Configuration getConfigProperty(String propertyName) {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal(propertyName);
        return query.get();
    }

    public Configuration getMaxInventoryRecordAttachmentSize() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("maxFileUploadSizeInBytes");
        return query.get();
    }
}
