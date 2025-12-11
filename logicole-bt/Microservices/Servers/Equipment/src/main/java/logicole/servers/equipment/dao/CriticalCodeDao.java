package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.RequestCriticality;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CriticalCodeDao extends BaseEquipmentDao<RequestCriticality> {

    private static final String COLLECTION_NAME = "RequestCriticality";

    public CriticalCodeDao() {
        super(RequestCriticality.class, COLLECTION_NAME);
    }

    public List<RequestCriticality> findByServiceAgencyCode(String serviceAgencyCode) {
        Query query = this.getQuery();
        query.field("serviceAgency.code").equal(serviceAgencyCode);
        return query.asList();
    }
}
