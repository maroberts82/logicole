package logicole.servers.sale.dao;

import logicole.common.datamodels.sale.seller.CustomerContract;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;

@Dependent
public class CustomerContractDao extends BaseSaleDao<CustomerContract> {

    private static final String COLLECTION_NAME = "CustomerContract";

    public CustomerContractDao() {
        super(CustomerContract.class, COLLECTION_NAME);
    }
    private static final String CUST_DODAAC = "custDodaac";
    private static final String ORDERING_CUST_ID = "orderingCustId";
    private static final String PRIME_VENDOR_CD = "primeVendorCd";

    public CustomerContract findById(String id) {
        Query<CustomerContract> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        return query.get();
    }

    public List<? extends CustomerContract> findByOrderingCustomerId(String id) {
        Query<CustomerContract> query = getQuery();
        query.field(ORDERING_CUST_ID).equal(id);
        return query.asList();
    }

    public List<? extends CustomerContract> findByCustomer(String customerOrganization, String orderingCustomerId) {
        Query<CustomerContract> query = getQuery();
        query.field(CUST_DODAAC).equal(customerOrganization);
        query.field(ORDERING_CUST_ID).equal(orderingCustomerId);
        return query.asList();
    }

    public CustomerContract findForPrimeVendorSeller(String primeVendorCode, String customer, String orderingCustomer) {
        Query<CustomerContract> query = getQuery();
        query.field(CUST_DODAAC).equal(customer);
        query.field(ORDERING_CUST_ID).equal(orderingCustomer);
        query.field(PRIME_VENDOR_CD).equal(primeVendorCode);
        return query.get();
    }

    public List<? extends CustomerContract> findListForPrimeVendorSeller(String primeVendorCode, String customer, String orderingCustomer) {
        Query<CustomerContract> query = getQuery();
        query.field(CUST_DODAAC).equal(customer);
        query.field(ORDERING_CUST_ID).equal(orderingCustomer);
        query.field(PRIME_VENDOR_CD).equal(primeVendorCode);
        return query.asList();
    }

    public List<? extends CustomerContract> getCustomerContractList() {
        Query<CustomerContract> query = getQuery();
        return query.asList();
    }

    public CustomerContract getCurrentCustomerContract(String custDodaac, String orderingCustId, String sosCd, String contractPriorityCd) {
        Date today = new Date();
        Query<CustomerContract> query = getQuery();
        query.field(CUST_DODAAC).equalIgnoreCase(custDodaac);
        query.field(ORDERING_CUST_ID).equalIgnoreCase(orderingCustId);
        query.field("sosCd").equalIgnoreCase(sosCd);
        query.field("contractPriorityCd").equalIgnoreCase(contractPriorityCd);
        query.field("customerOrderEffectiveDate").lessThanOrEqual(today);
        query.field("customerOrderExpirationDate").greaterThanOrEq(today);

        return query.get();
    }
}
