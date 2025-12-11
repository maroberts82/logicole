package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.ehr.EhrEndpoint;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class EhrEndpointDao extends BaseCommunicationsDao<EhrEndpoint> {
    private static final String COLLECTION_NAME = "EhrEndpoint";

    public EhrEndpointDao() {
        super(EhrEndpoint.class, COLLECTION_NAME);
    }

    public EhrEndpoint getEndpointById(String id) {
        return this.findById(id);
    }

    public List<EhrEndpoint> getEhrEndpoints() {
        Query<EhrEndpoint> query = this.getQuery();

        return query.asList();
    }

    public EhrEndpoint saveEhrEndpoint(EhrEndpoint ehrEndpoint) {
        EhrEndpoint returnEhrEndpoint;

        if (StringUtil.isBlankOrNull(ehrEndpoint.getId())) {
            returnEhrEndpoint = save(ehrEndpoint);
        } else {
            returnEhrEndpoint = update(ehrEndpoint);
        }

        return returnEhrEndpoint;
    }
}
