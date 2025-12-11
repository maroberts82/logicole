package logicole.servers.assemblage.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;

@Dependent
public class ConfigurationDao extends BaseAssemblageDao<Configuration> {
    private static final String COLLECTION_NAME = "Configuration";
    private static final String PROPERTY = "property";
    private static final String VALUE = "value";
    private static final String LAST_UDR_TRANSACTION = "lastUdrTransaction";

    public ConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME);
    }

    public Configuration getConfigProperty(String propertyName ) {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal(propertyName);
        return query.get();
    }

    public Configuration updateLastUdrTransaction(String value) {
        Query<Configuration> query = getQuery();
        query.field(PROPERTY).equal(LAST_UDR_TRANSACTION);
        UpdateOperations<Configuration> updateOperations = getDatabaseOperation();
        updateOperations.set(VALUE, value);
        return this.findOneAndUpdate(query, updateOperations);
    }
}
