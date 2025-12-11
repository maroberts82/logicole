package logicole.servers.realproperty.dao.lookupdata.installation;

import logicole.common.datamodels.realproperty.lookupdata.installation.ReportingComponent;
import logicole.common.datamodels.realproperty.lookupdata.installation.ReportingComponentRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ReportingComponentDao extends BaseLookUpDataDao<ReportingComponent> {

    private static final String COLLECTION_NAME = "ReportingComponent";
    private static final boolean ALLOW_DELETE = true;

    public ReportingComponentDao() {
        super(ReportingComponent.class, COLLECTION_NAME, ReportingComponentRef.class, ALLOW_DELETE);
    }

    public ReportingComponent findByCode(String code) {

        Query<ReportingComponent> query = getQuery();
        query.field("code").equal(code);
        ReportingComponent reportingComponent = query.get();

        return reportingComponent;
    }
}
