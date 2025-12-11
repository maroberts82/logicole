package logicole.servers.order.dao;

import logicole.common.servers.persistence.query.Query;
import logicole.common.datamodels.order.order.ExternalOrderConfiguration;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;

@Dependent
public class ExternalOrderConfigurationDao extends BaseOrderDao<ExternalOrderConfiguration> {

    private static final String COLLECTION_NAME = "ExternalOrderConfiguration";

    public ExternalOrderConfigurationDao() {
        super(ExternalOrderConfiguration.class, COLLECTION_NAME);
    }

    public ExternalOrderConfiguration findById(String id) {
        Query<ExternalOrderConfiguration> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        return query.get();
    }
    public ExternalOrderConfiguration findByOrganizationLabel(String label) {
        Query<ExternalOrderConfiguration> query = getQuery();
        query.field("organizationLabel").equal(label);
        return query.get();
    }
}
