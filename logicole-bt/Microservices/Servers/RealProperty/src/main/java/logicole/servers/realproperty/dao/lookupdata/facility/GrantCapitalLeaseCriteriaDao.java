package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.GrantCapitalLeaseCriteria;
import logicole.common.datamodels.realproperty.lookupdata.facility.GrantCapitalLeaseCriteriaRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class GrantCapitalLeaseCriteriaDao extends BaseLookUpDataDao<GrantCapitalLeaseCriteria> {

    private static final String COLLECTION_NAME = "GrantCapitalLeaseCriteria";
    private static final boolean ALLOW_DELETE = true;

    public GrantCapitalLeaseCriteriaDao() {
        super(GrantCapitalLeaseCriteria.class, COLLECTION_NAME, GrantCapitalLeaseCriteriaRef.class, ALLOW_DELETE);
    }

    public GrantCapitalLeaseCriteria findByCode(String code) {

        Query<GrantCapitalLeaseCriteria> query = getQuery();
        query.field("code").equal(code);
        return query.get();

    }
}
