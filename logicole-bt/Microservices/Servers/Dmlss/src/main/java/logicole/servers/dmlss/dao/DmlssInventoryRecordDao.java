package logicole.servers.dmlss.dao;

import logicole.common.datamodels.dmlss.DmlssInventoryRecord;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class DmlssInventoryRecordDao extends BaseDmlssDao<DmlssInventoryRecord> {

    public DmlssInventoryRecordDao() {
        super(DmlssInventoryRecord.class, "DmlssInventoryRecord", true);
    }

    public void deleteByDodaac(String dodaac) {
        Query<DmlssInventoryRecord> query = getQuery();
        query.field("siteCatalogRecordRef.siteDodaac").equal(dodaac);
        deleteMany(query.getFilter());
    }
}
