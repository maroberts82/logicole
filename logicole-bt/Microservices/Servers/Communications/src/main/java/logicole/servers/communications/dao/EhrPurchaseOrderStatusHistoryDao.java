package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class EhrPurchaseOrderStatusHistoryDao extends BaseCommunicationsDao<EhrPurchaseOrderStatusHistory> {
    private static final String COLLECTION_NAME = "EhrPurchaseOrderStatusHistory";

    public EhrPurchaseOrderStatusHistoryDao() {
        super(EhrPurchaseOrderStatusHistory.class, COLLECTION_NAME);
    }

    public EhrPurchaseOrderStatusHistory findByRequestId(String requestId) {
        Query<EhrPurchaseOrderStatusHistory> query = this.getQuery();
        query.criteria("requestInfo.stagingRequestId").equal(requestId);

        return query.get();
    }

    public List<EhrPurchaseOrderStatusHistory> getStatusMessages(DateRange dateRange,
                                                                 String siteOrgId,
                                                                 String customerOrgId,
                                                                 Integer responseCode) {
        Query<EhrPurchaseOrderStatusHistory> query = this.getQuery();
        if (dateRange.startDate != null) {
            query.criteria("actionDate").greaterThanOrEq(dateRange.startDate);
        }
        if (dateRange.endDate != null) {
            query.criteria("actionDate").lessThan(dateRange.endDate);
        }
        if (!StringUtil.isEmptyOrNull(siteOrgId)) {
            query.criteria("siteOrgId").equal(siteOrgId);
        }
        if (!StringUtil.isEmptyOrNull(customerOrgId)) {
            query.criteria("customerOrgId").equal(customerOrgId);
        }
        if (responseCode != null) {
            query.criteria("lastResponseCode").equal(responseCode);
        }

        return query.asList();
    }
}
