package logicole.servers.realpropertyproject.dao.lookup;

import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementFundingSource;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementFundingSourceRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RequirementFundingSourceDao extends BaseProjectDao<RequirementFundingSource> {
    private static final String COLLECTION_NAME = "RequirementFundingSource";

    public RequirementFundingSourceDao() {
        super(RequirementFundingSource.class, COLLECTION_NAME, RequirementFundingSourceRef.class, false);
    }

    public RequirementFundingSource findByCode(String code) {
        Query<RequirementFundingSource> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }
}
