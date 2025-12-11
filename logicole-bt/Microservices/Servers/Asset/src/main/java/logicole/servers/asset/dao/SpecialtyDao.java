package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.Specialty;
import logicole.common.datamodels.asset.classification.SpecialtyRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class SpecialtyDao extends BaseAssetDao<Specialty> {

    private static final String COLLECTION_NAME = "Specialty";
    private static final boolean ALLOW_DELETE = false;
    
    public SpecialtyDao() {  super(Specialty.class, COLLECTION_NAME, SpecialtyRef.class, ALLOW_DELETE); }
    
    public List<Specialty> getAllSpecialtyRecords() {
        Query<Specialty> query = getQuery();
        query.order(Sort.ascending("name"));
        return query.asList();
    }

    public Specialty findByCode(String code) {
        Query<Specialty> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }
}
