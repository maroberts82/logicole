package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.AbiTempDataRecord;
import logicole.common.datamodels.abi.types.TempDataLineType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;

@Dependent
public class AbiTempDataRecordDao extends BaseAbiDao<AbiTempDataRecord> {
    public AbiTempDataRecordDao() {
        super(AbiTempDataRecord.class, "abiTempDataRecord", true);
    }



    public AbiTempDataRecord createNewRecord(String tempDataId, Integer lineNumber, String lineType, String dataRecord) {
        AbiTempDataRecord record = new AbiTempDataRecord();
        record.tempDataId = tempDataId;
        record.entryDate = new Date();
        record.lineNumber = lineNumber;
        record.lineType = lineType;
        record.dataRecord = dataRecord;
        return this.insertNewRecord(record);
    }


    public List<AbiTempDataRecord> getRecordsByTempDataId(String tempDataId) {
        Query<AbiTempDataRecord> q = this.getQuery();
        q.criteria("tempDataId").equal(tempDataId);
        q.criteria("lineType").equal(TempDataLineType.RECORD);
        return q.asList();
    }
    public List<AbiTempDataRecord> getHeaderByTempDataId(String tempDataId) {
        Query<AbiTempDataRecord> q = this.getQuery();
        q.criteria("tempDataId").equal(tempDataId);
        q.criteria("lineType").equal(TempDataLineType.HEADER);
        q.order("lineNumber");
        return q.asList();
    }
    public List<AbiTempDataRecord> getFooterByTempDataId(String tempDataId) {
        Query<AbiTempDataRecord> q = this.getQuery();
        q.criteria("tempDataId").equal(tempDataId);
        q.criteria("lineType").equal(TempDataLineType.FOOTER);
        q.order("lineNumber");
        return q.asList();
    }


    public Integer deleteRecordsByTempDataId(String tempDataId) {
        Query<AbiTempDataRecord> q = this.getQuery();
        q.criteria("tempDataId").equal(tempDataId);
        List<AbiTempDataRecord> records = q.asList();
        for (AbiTempDataRecord record : records) {
            this.delete(record);
        }

        return records.size();
    }

}
