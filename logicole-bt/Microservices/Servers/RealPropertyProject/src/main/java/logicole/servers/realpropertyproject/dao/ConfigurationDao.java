package logicole.servers.realpropertyproject.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ConfigurationDao extends BaseProjectDao<Configuration> {

    public static final String COLLECTION_NAME = "Configuration";

    public ConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME);
    }

    public Configuration getMaxRequirementAttachmentSize() {
        Query<Configuration> query = this.getQuery();
        query.field("property").equal("maxRequirementAttachmentSizeInBytes");
        return query.get();
    }

    public Configuration getConfigProperty(String propertyName) {
        Query<Configuration> query = this.getQuery();
        query.field("property").equal(propertyName);
        return query.get();
    }

    public Configuration getMaxProjectAttachmentSize() {
        Query<Configuration> query = this.getQuery();
        query.field("property").equal("maxProjectAttachmentSizeInBytes");
        return query.get();
    }

}
