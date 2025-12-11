package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderHistory;
import logicole.common.datamodels.ehr.product.EPurchaseOrderResponseStatusType;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class EhrPurchaseOrderHistoryDao extends BaseCommunicationsDao<EhrPurchaseOrderHistory> {
    private static final String COLLECTION_NAME = "EhrPurchaseOrderHistory";

    public EhrPurchaseOrderHistoryDao() {
        super(EhrPurchaseOrderHistory.class, COLLECTION_NAME);
    }

    public EhrPurchaseOrderHistory findByRequestId(String requestId) {
        Query<EhrPurchaseOrderHistory> query = this.getQuery();
        query.criteria("requestInfo.stagingRequestId").equal(requestId);
        return query.get();
    }

    public List<EhrPurchaseOrderHistory> getMessages(DateRange dateRange,
                                                       String siteOrgId,
                                                       String customerOrgId) {
        Query<EhrPurchaseOrderHistory> query = this.getQuery();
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
        return query.asList();
    }

    public Boolean isPONumberUnique(String purchaseOrderNumber, String dodaac, String customerAccountId) {
        Boolean isPoNumberUnique = false;
        Query<EhrPurchaseOrderHistory> query = this.getQuery();
        query.field("purchaseOrder.purchaseOrderNumber").equal(purchaseOrderNumber);
        query.field("purchaseOrder.dodaac").equal(dodaac);
        query.field("purchaseOrder.customerAccountId").equal(customerAccountId);
        query.field("response.responseStatus").equal(EPurchaseOrderResponseStatusType.ACCEPTED.toString());
        List<EhrPurchaseOrderHistory> list = query.asList();

        if (list == null || list.isEmpty()) {
            isPoNumberUnique = true;
        }

        return isPoNumberUnique;
    }
}
