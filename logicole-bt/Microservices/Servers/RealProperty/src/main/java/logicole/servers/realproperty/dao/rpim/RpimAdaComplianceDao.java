package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimAdaCompliance;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimAdaComplianceDao extends BaseLookUpDataDao<RpimAdaCompliance> {

    private static final String COLLECTION_NAME = "RpimAdaCompliance";
    private static final boolean ALLOW_DELETE = true;

    public RpimAdaComplianceDao() {
        super(RpimAdaCompliance.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimAdaCompliance findByCode(String code) {

        Query<RpimAdaCompliance> query = getQuery();
        query.field("code").equal(code);
        RpimAdaCompliance rpimAdaComplianceDO = query.get();

        return rpimAdaComplianceDO;
    }
}
