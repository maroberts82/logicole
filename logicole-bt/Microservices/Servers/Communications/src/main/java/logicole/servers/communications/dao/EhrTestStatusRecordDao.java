package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.ehr.EhrTestStatusRecord;
import logicole.common.servers.persistence.query.Query;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class EhrTestStatusRecordDao extends BaseCommunicationsDao<EhrTestStatusRecord> {
    private static final String COLLECTION_NAME = "EhrTestStatusRecord";

    public EhrTestStatusRecordDao() {
        super(EhrTestStatusRecord.class, COLLECTION_NAME);
    }

    public List<EhrTestStatusRecord> getTestStatusRecords(Date startDate, Date endDate) {
        Query<EhrTestStatusRecord> query = this.getQuery();

        if (startDate != null) {
            query.criteria("entryDate").greaterThanOrEq(startDate);
        }
        if (endDate != null) {
            query.criteria("entryDate").lessThan(endDate);
        }

        return query.asList();
    }

    public List<EhrTestStatusRecord> getTestStatusRecords(Date startDate, Date endDate, String dodaac) {
        Query<EhrTestStatusRecord> query = this.getQuery();

        if (startDate != null) {
            query.criteria("entryDate").greaterThanOrEq(startDate);
        }
        if (endDate != null) {
            query.criteria("entryDate").lessThan(endDate);
        }
        if (dodaac != null) {
            query.criteria("dodaac").equal(dodaac);
        }

        return query.asList();
    }

    public List<EhrTestStatusRecord> getTestStatusRecords(Date startDate,
                                                          Date endDate,
                                                          String dodaac,
                                                          String customerId) {
        Query<EhrTestStatusRecord> query = this.getQuery();

        if (startDate != null) {
            query.criteria("entryDate").greaterThanOrEq(startDate);
        }
        if (endDate != null) {
            query.criteria("entryDate").lessThan(endDate);
        }
        if (dodaac != null) {
            query.criteria("dodaac").equal(dodaac);
        }
        if (customerId != null) {
            query.criteria("customerAccountId").equal(customerId);
        }

        return query.asList();
    }
}
