package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.SiteNerCustomer;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class SiteNerCustomerDao extends BaseEquipmentDao<SiteNerCustomer> {

    private static final String COLLECTION_NAME = "SiteNerCustomer";
    private static final Boolean ALLOW_DELETE = false;

    public SiteNerCustomerDao() {
        super(SiteNerCustomer.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<SiteNerCustomer> getCustomersBySiteDodaac(String siteDodaac) {
        Query<SiteNerCustomer> query = this.getQuery();
        query.filter("siteDodaac", siteDodaac);
        query.order("customerName");
        return query.asList();
    }

    public List<SiteNerCustomer> findExisitingNerCustomer(SiteNerCustomer siteNerCustomer) {
        SiteNerCustomer siteNerCustomerReturn = new SiteNerCustomer();
        Query<SiteNerCustomer> query = getQuery();
        query.field("siteDodaac").equal(siteNerCustomer.siteDodaac);
        query.field("customerSerial").equal(siteNerCustomer.customerSerial);
        List<SiteNerCustomer> existingRecords = query.asList();
        return existingRecords;
    }
}
