package logicole.servers.system.dao;


import logicole.common.servers.persistence.query.Query;
import logicole.servers.system.datamodel.DeploymentHistory;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class DeploymentHistoryDao extends BaseInternalDao<DeploymentHistory> {

    private static final String COLLECTION_NAME = "DeploymentHistory";

    public DeploymentHistoryDao() {
        super(DeploymentHistory.class, COLLECTION_NAME);
    }

    public List<DeploymentHistory> getDeploymentHistories() {

        Query<DeploymentHistory> query = getQuery();
        query.field("deploymentType").equal("software_release");
        query.field("name").regexMatch("^[\\d.]+$");

        return query.asList();
    }
}
