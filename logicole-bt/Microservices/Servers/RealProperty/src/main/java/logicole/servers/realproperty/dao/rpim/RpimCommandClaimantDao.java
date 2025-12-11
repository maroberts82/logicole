package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimCommandClaimant;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimCommandClaimantDao extends BaseLookUpDataDao<RpimCommandClaimant> {

    private static final String COLLECTION_NAME = "RpimCommandClaimant";
    private static final boolean ALLOW_DELETE = true;

    public RpimCommandClaimantDao() {
        super(RpimCommandClaimant.class, COLLECTION_NAME, ALLOW_DELETE);
    }


    public RpimCommandClaimant findByCode(String code) {

        Query<RpimCommandClaimant> query = getQuery();
        query.field("code").equal(code);
        RpimCommandClaimant rpimCommandClaimant = query.get();

        return rpimCommandClaimant;
    }

    public RpimCommandClaimant findByReportingComponentCode(String code) {

        Query<RpimCommandClaimant> query = getQuery();
        query.field("reportingComponentCode").equal(code);
        RpimCommandClaimant rpimCommandClaimant = query.get();

        return rpimCommandClaimant;
    }
}
