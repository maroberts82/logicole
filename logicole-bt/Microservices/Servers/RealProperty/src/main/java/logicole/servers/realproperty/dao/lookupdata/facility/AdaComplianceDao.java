package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.AdaCompliance;
import logicole.common.datamodels.realproperty.lookupdata.facility.AdaComplianceRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class AdaComplianceDao extends BaseLookUpDataDao<AdaCompliance> {

    private static final String COLLECTION_NAME = "AdaCompliance";
    private static final boolean ALLOW_DELETE = true;

    public AdaComplianceDao() {
        super(AdaCompliance.class, COLLECTION_NAME, AdaComplianceRef.class, ALLOW_DELETE);
    }

    public AdaCompliance findByCode(String code) {

        Query<AdaCompliance> query = getQuery();
        query.field("code").equal(code);
        AdaCompliance adaComplianceDO = query.get();

        return adaComplianceDO;
    }
}
