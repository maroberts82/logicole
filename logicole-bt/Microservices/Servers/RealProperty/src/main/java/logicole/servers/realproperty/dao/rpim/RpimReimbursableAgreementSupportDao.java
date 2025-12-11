package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimReimbursableAgreementSupport;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimReimbursableAgreementSupportDao extends BaseLookUpDataDao<RpimReimbursableAgreementSupport> {

    private static final String COLLECTION_NAME = "RpimReimbursableAgreementSupport";
    private static final boolean ALLOW_DELETE = true;

    public RpimReimbursableAgreementSupportDao() {
        super(RpimReimbursableAgreementSupport.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimReimbursableAgreementSupport findByCode(String code) {

        Query<RpimReimbursableAgreementSupport> query = getQuery();
        query.field("code").equal(code);
        RpimReimbursableAgreementSupport rpimReimbursableAgreementSupportDO = query.get();

        return rpimReimbursableAgreementSupportDO;
    }
}
