package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.ReimbursableAgreementSupport;
import logicole.common.datamodels.realproperty.lookupdata.facility.ReimbursableAgreementSupportRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ReimbursableAgreementSupportDao extends BaseLookUpDataDao<ReimbursableAgreementSupport> {

    private static final String COLLECTION_NAME = "ReimbursableAgreementSupport";
    private static final boolean ALLOW_DELETE = true;

    public ReimbursableAgreementSupportDao() {
        super(ReimbursableAgreementSupport.class, COLLECTION_NAME, ReimbursableAgreementSupportRef.class, ALLOW_DELETE);
    }

    public ReimbursableAgreementSupport findByCode(String code) {

        Query<ReimbursableAgreementSupport> query = getQuery();
        query.field("code").equal(code);

        return query.get();
    }

    public ReimbursableAgreementSupport findByCodeIgnoreCase(String code) {

        Query<ReimbursableAgreementSupport> query = getQuery();
        query.field("code").equalIgnoreCase(code);

        return query.get();
    }
}
