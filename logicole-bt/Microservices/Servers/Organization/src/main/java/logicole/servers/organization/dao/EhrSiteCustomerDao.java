package logicole.servers.organization.dao;

import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class EhrSiteCustomerDao extends BaseOrganizationDao<EhrSiteCustomer> {

    private static final String COLLECTION_NAME = "EhrSiteCustomer";

    public EhrSiteCustomerDao() {
        super(EhrSiteCustomer.class, COLLECTION_NAME, true);
    }

    public EhrSiteCustomer findBySiteCustomer(String dodaac, Integer customerOrgSer) {
        Query<EhrSiteCustomer> query = getQuery();
        query.field("siteOrgId").equal(dodaac);
        query.field("custOrgSerial").equal(customerOrgSer);

        EhrSiteCustomer retval = null;
        List<EhrSiteCustomer> list = query.asList();
        if (!list.isEmpty()) {
            retval = list.get(0);
        }
        return retval;
    }

    public List<EhrSiteCustomer> getCustomerOrgsBySite(String siteId) {
        Query<EhrSiteCustomer> query = getQuery();
        query.field("siteOrgId").equal(siteId);

        return query.asList();
    }

    public EhrSiteCustomer findBySiteCustomerOrgId(String dodaac, String customerOrgId) {
        Query<EhrSiteCustomer> query = getQuery();
        query.field("siteOrgId").equal(dodaac);
        query.field("customerOrgId").equal(customerOrgId);
        return query.get();
    }

    public List<EhrSiteCustomer> getEhrSiteCustomers(String type) {
        Query<EhrSiteCustomer> query = getQuery();
        if ("Equipment".equals(type)) {
            query.field("sendEquipmentCatalogEnabledFlag").equal("Y");
        } else if ("Item".equals(type)) {
            query.field("sendItemCatalogEnabledFlag").equal("Y");
        }

        return query.asList();
    }

    public void updateLastEquipmentDate(String id, Date updateDate) {
        Query<EhrSiteCustomer> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<EhrSiteCustomer> ops = this.getDatabaseOperation();
        ops.set("ehrLastEquipmentSyncDate", updateDate);

        int updated = this.update(query, ops);
        logger.debug("customers updated - " + updated);
    }


    public Boolean isSiteAndCustomerValid(String dodaac, String customerOrgId) {
        Boolean isValid = false;

        Query<EhrSiteCustomer> query = getQuery();
        query.field("siteOrgId").equal(dodaac);
        query.field("customerOrgId").equal(customerOrgId);

        List<EhrSiteCustomer> list = query.asList();

        if (!list.isEmpty()) {
            isValid = true;
        }

        return isValid;
    }


    public void updateLastItemCatalogDate(String id, Date updateDate) {
        Query<EhrSiteCustomer> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<EhrSiteCustomer> ops = this.getDatabaseOperation();
        ops.set("ehrLastItemSyncDate", updateDate);

        int updated = this.update(query, ops);
        logger.debug("customers updated - " + updated);
    }

    public List<EhrSiteCustomer> getItemMasterEnabledCustomerOrgs() {
        Query<EhrSiteCustomer> query = getQuery();
        query.field("sendItemCatalogEnabledFlag").equal("Y");

        return query.asList();
    }

    public void resetItemCatalogSyncDate(String id) {
        Query<EhrSiteCustomer> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<EhrSiteCustomer> op = getDatabaseOperation();
        op.set("ehrLastItemSyncDate", null);

        this.update(query, op);
    }

    public void resetEquipmentCatalogSyncDate(String id) {
        Query<EhrSiteCustomer> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<EhrSiteCustomer> op = getDatabaseOperation();
        op.set("ehrLastEquipmentSyncDate", null);

        this.update(query, op);
    }

    public EhrSiteCustomer getEhrSiteCustomer(String siteId, String customerId) {
        Query<EhrSiteCustomer> query = getQuery();
        query.field("siteOrgId").equal(siteId);
        query.field("customerOrgId").equal(customerId);

        return query.get();
    }

    public void deleteEhrSiteCustomersNotRefreshed(String siteId, Date dmlssUpdateDate) {
        Query<EhrSiteCustomer> query = getQuery();
        query.field("siteOrgId").equal(siteId);
        query.or(
                query.field("lastDmlssSyncDate").doesNotExist(),
                query.field("lastDmlssSyncDate").notEqual(dmlssUpdateDate));
        List<EhrSiteCustomer> ehrSiteCustomers = query.asList();

        for (EhrSiteCustomer ehrSiteCustomer : ehrSiteCustomers) {
            delete(ehrSiteCustomer);
        }

        logger.debug(siteId + " customers removed after refresh - " + ehrSiteCustomers.size());
    }
}
