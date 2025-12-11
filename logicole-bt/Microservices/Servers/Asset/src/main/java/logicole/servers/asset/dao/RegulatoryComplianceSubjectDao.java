package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceSubject;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;
import static com.mongodb.client.model.Filters.*;
import java.util.regex.Pattern;

@Dependent
public class RegulatoryComplianceSubjectDao extends BaseAssetDao<RegulatoryComplianceSubject> {

    private static final String COLLECTION_NAME = "RegulatoryComplianceSubject";
    private static final boolean ALLOW_DELETE = false;
    
    public RegulatoryComplianceSubjectDao() {  super(RegulatoryComplianceSubject.class, COLLECTION_NAME, ALLOW_DELETE); }

    public List<RegulatoryComplianceSubject> findAll() {
        Query<RegulatoryComplianceSubject> query = this.getQuery();
        return query.asList();
    }
}
