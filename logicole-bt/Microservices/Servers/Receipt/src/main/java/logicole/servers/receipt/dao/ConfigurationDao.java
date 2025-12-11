package logicole.servers.receipt.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ConfigurationDao extends BaseReceiptDao<Configuration> {
    private static final String COLLECTION_NAME = "Configuration";
    private static final String PROPERTY = "property";

    public ConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME);
    }

    public Configuration getConfigProperty(String propertyName ) {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal(propertyName);
        logicole.common.datamodels.general.Configuration configuration = query.get();
        return configuration;
    }

    public Configuration getMaxAttachmentSize() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("maxFileUploadSizeInBytes");
        return query.get();
    }


    public Configuration getMaxUploadSize() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("maxFileUploadSizeInBytes");
        return query.get();
    }

}
