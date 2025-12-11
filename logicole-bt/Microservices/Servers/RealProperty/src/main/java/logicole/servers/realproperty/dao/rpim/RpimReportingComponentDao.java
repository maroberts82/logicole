package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimReportingComponent;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimReportingComponentDao extends BaseLookUpDataDao<RpimReportingComponent> {

    private static final String COLLECTION_NAME = "RpimReportingComponent";
    private static final boolean ALLOW_DELETE = true;

    public RpimReportingComponentDao() {
        super(RpimReportingComponent.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimReportingComponent findByCode(String code) {

        Query<RpimReportingComponent> query = getQuery();
        query.field("code").equal(code);
        RpimReportingComponent rpimReportingComponent = query.get();

        return rpimReportingComponent;
    }
}
