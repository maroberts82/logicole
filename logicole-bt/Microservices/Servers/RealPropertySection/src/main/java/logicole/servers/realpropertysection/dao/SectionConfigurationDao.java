package logicole.servers.realpropertysection.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class SectionConfigurationDao extends BaseSectionDao<Configuration> {
    private static final String COLLECTION_NAME = "Configuration";
    private static final Boolean ALLOW_DELETE = false;
    private static final String PROPERTY = "property";

    public SectionConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public Configuration getConfigProperty(String propertyName ) {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal(propertyName);
        return query.get();
    }

    public Configuration getMaxSectionAttachmentSize() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("maxFileUploadSizeInBytes");
        return query.get();
    }

}
