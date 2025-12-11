package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.AbiTempData;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.List;
import java.util.UUID;

@Dependent
public class AbiTempDataDao extends BaseAbiDao<AbiTempData> {

    public AbiTempDataDao() {
        super(AbiTempData.class, "abiTempData", true);
    }

    public AbiTempData create(String requestId, String category, String title) {
        AbiTempData d = new AbiTempData();
        d.tempDataId = UUID.randomUUID().toString();
        d.requestId = requestId;
        d.category = category;
        d.title = title;
        return this.insertNewRecord(d);
    }

    public Integer deleteByTempDataId(String tempDataId) {
        Query<AbiTempData> q = this.getQuery();
        q.criteria("tempDataId").equal(tempDataId);
        List<AbiTempData> records = q.asList();
        for (AbiTempData record : records) {
            this.delete(record);
        }

        return records.size();
    }

    public List<AbiTempData> findByTempDataId(String tempDataId) {
        Query<AbiTempData> q = this.getQuery();
        q.criteria("tempDataId").equal(tempDataId);
        List<AbiTempData> records = q.asList();
        return records;
    }
}
