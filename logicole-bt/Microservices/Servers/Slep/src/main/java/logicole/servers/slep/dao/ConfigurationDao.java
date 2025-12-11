package logicole.servers.slep.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ConfigurationDao extends BaseSlepDao<Configuration, String> {

    private static final String COLLECTION_NAME = "Configuration";

    public ConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME);
    }

    public Configuration getMaxUploadSize() {
        Query<Configuration> query = this.getQuery();
        query.field("property").equal("maxFileUploadSizeInBytes");
        return query.get();
    }

    public Configuration getProjectDocumentTypes() {
        Query<Configuration> query = this.getQuery();
        query.field("property").equal("projectDocumentTypes");
        return query.get();
    }
}
