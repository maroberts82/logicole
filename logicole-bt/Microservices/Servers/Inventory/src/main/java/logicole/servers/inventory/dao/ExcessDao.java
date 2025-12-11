package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.inventory.Excess;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Dependent
public class ExcessDao extends BaseInventoryDao<Excess> {

    @Inject
    ObjectMapper objectMapper;

    @Inject DateUtil dateUtil;
    
    private static final String COLLECTION_NAME = "Excess";

    public static final boolean ALLOW_DELETE = false;

    public static final String SHIPPING_STATUS_NONE = "None";
    public static final String SHIPPING_STATUS_DELINQUENT = "Delinquent";
    public static final String SHIPPING_STATUS_RECEIVED = "Received";
    public static final String SHIPPING_STATUS_SHIPPED = "Shipped";

    private static final String FIELD_IS_ACTIVE = "isActive";
    private static final String FIELD_IS_REQUEST_FOR_LOG = "excessRequests.isRequestForLog";
    private static final String FIELD_REPORTED_DATE = "reportedDate";
    private static final String FIELD_EXCESS_REQUEST_IS_ACTIVE = "excessRequests.isActive";
    private static final String FIELD_EXCESS_REQUEST_SHIPPING_STATUS = "excessRequests.shippingStatus";

    private static final Integer DAYS_UNTIL_ALL_SERVICES = 20;

    public ExcessDao() {
        super(Excess.class, COLLECTION_NAME);
    }

    public List<Excess> getExcessReportsByOrgId(String reportingOrganizationId) {
        Query<Excess> query = getQuery();
        // TODO Update to inv system
        query.field("inventoryOwnerRef.id").equal(reportingOrganizationId);
        query.field(FIELD_IS_ACTIVE).equal(true);
        return query.asList();
    }

    public List<Excess> getExcessRequestsByOrgId(String requestingOrganizationId) {
        Query<Excess> query = getQuery();
        query.field("excessRequests.requestingOrgRef.id").equal(requestingOrganizationId);
        query.field(FIELD_IS_ACTIVE).equal(true);
        return query.asList();
    }

    public List<Excess> getAllActiveExcessReports() {
        Query<Excess> query = getQuery();
        query.field(FIELD_IS_ACTIVE).equal(true);
        return query.asList();
    }

    public List<Excess> getAllExcessRequests() {
        Query<Excess> query = getQuery();
        query.field(FIELD_EXCESS_REQUEST_SHIPPING_STATUS).notEqual(SHIPPING_STATUS_RECEIVED);
        return query.asList();
    }

    public List<Excess> getMyExcessReportsWithActiveRequests(String myOrganizationId) {
        Query<Excess> query = getQuery();
        query.field(FIELD_IS_ACTIVE).equal(true);
        query.field("reportingOrgRef.id").equal(myOrganizationId);
        query.field(FIELD_EXCESS_REQUEST_IS_ACTIVE).equal(true);
        return query.asList();
    }

    public List<Excess> getActiveRequestsFromLogsCustomers(String logsOrgId) {
        Query<Excess> query = getQuery();
        query.field(FIELD_IS_ACTIVE).equal(true);
        query.field(FIELD_EXCESS_REQUEST_IS_ACTIVE).equal(true);
        query.field(FIELD_IS_REQUEST_FOR_LOG).equal(false);
        return query.asList();
    }

    public List<Excess> textSearch(String searchString,
                                     Boolean hasQuantityAvailable,
                                     Boolean isActive,
                                     String requestorsOrganizationId,
                                     String requestorsMilSvcId) {
        Query<Excess> query = getQuery();
        query.criteria("reportingOrgRef.id").notEqual(requestorsOrganizationId);
        //  We only need to worry about the following bit if we actually have a requester's milSvcId
        if (StringUtil.isEmptyOrNull(requestorsMilSvcId)) {
            query.criteria(FIELD_REPORTED_DATE).lessThan(dateUtil.manipulateDate(new Date(), Calendar.DATE, -DAYS_UNTIL_ALL_SERVICES));
        } else {
            query.or(query.criteria(FIELD_REPORTED_DATE).greaterThanOrEq(dateUtil.manipulateDate(new Date(), Calendar.DATE, -DAYS_UNTIL_ALL_SERVICES)),
                     query.and(query.criteria(FIELD_REPORTED_DATE).lessThan(dateUtil.manipulateDate(new Date(), Calendar.DATE, -DAYS_UNTIL_ALL_SERVICES)),
                               query.criteria("reportingService").equal(requestorsMilSvcId)));
        }

        if (hasQuantityAvailable != null) {
            if (hasQuantityAvailable) {
                query.criteria("availableQty").greaterThan(0);
            } else {
                query.criteria("availableQty").greaterThanOrEq(0);
            }
        }
        
        if (isActive != null) {
            query.criteria(FIELD_IS_ACTIVE).equal(isActive);
        } else {
            query.criteria(FIELD_IS_ACTIVE).equal(true);
        }
        
        if (searchString != null && !searchString.isEmpty()) {
//            query.search(searchString);   //  TODO:  Figure out how to do this with Elastic Search
        }
        return query.asList();
    }

    public List<Excess> getExcessDelinquentLogBayRequests() { //TODO  Name?
        Query<Excess> query = getQuery();
        query.field(FIELD_EXCESS_REQUEST_SHIPPING_STATUS).equal(SHIPPING_STATUS_DELINQUENT);
        return query.asList();
    }

    public List<Excess> getExcessLogBayHistory() {
        Query<Excess> query = getQuery();
        query.field(FIELD_IS_ACTIVE).equal(false);
        return query.asList();
    }

    public List<Excess> getExcessLogBayShippingStatus() {
        Query<Excess> query = getQuery();
        query.field(FIELD_EXCESS_REQUEST_SHIPPING_STATUS).notEqual(SHIPPING_STATUS_NONE);
        return query.asList();
    }

    public Excess getExcessRecord(InventoryRecord inventoryRecord, InventorySystem inventorySystem) {
        Query<Excess> query = getQuery();
        query.field(FIELD_IS_ACTIVE).equal(true);
        query.field("itemId").equal(inventoryRecord.itemRef.getId());
        // DSE-3718: changing orgId to label.  This probably needs review.
        query.field("reportingOrgRef.name").equal(inventorySystem.nodeRef.name);    //  May need more than these three
        return query.get();
    }

    public Integer getExcessReportedQty(PotentialExcess potentialExcess) {
        Integer qtyReportedExcess = 0;
        Query<Excess> query = getQuery();
        query.field(FIELD_IS_ACTIVE).equal(true);
        query.field("itemId").equal(potentialExcess.itemId);
        // DSE-3718: changing orgId to label.  This probably needs review.
        // DSE-8413 nodeIdentifier from inventoryOwnerRef is the DODAAC. org id and owner id are not the same
        query.field("reportingOrgRef.name").equal(potentialExcess.inventorySystemRef.nodeIdentifier);
        Long excessCount = query.count();
        if (excessCount > 0) {
            ArrayList<Excess> excessRecords = (ArrayList)query.asList();
            for (Excess excess : excessRecords) {
                qtyReportedExcess = qtyReportedExcess + excess.reportedQty;
            }
        } else {
            qtyReportedExcess = 0;
        }

        return qtyReportedExcess;
    }

    public Integer getExcessReportedQty(String enterpriseProductIdentifier,
                                        String inventorySystemId,
                                        String inventoryLocationId) {
        Integer qtyReportedExcess = 0;
        Query<Excess> query = getQuery();
        query.field(FIELD_IS_ACTIVE).equal(true);
        // TODO rename and update class to inv system use Item
        query.field("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);
        query.field("inventorySystemRef.id").equal(inventorySystemId);
        Excess excess = query.get();
        if (excess != null) {
            qtyReportedExcess = excess.reportedQty;
        }
        return qtyReportedExcess;
    }

}
