package logicole.servers.sale.dao;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.sale.seller.OrganizationSellerAccountNumber;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.servers.persistence.query.Query;
import javax.enterprise.context.Dependent;

@Dependent
public class OrganizationSellerAccountNumberDao extends BaseSaleDao<OrganizationSellerAccountNumber> {
    private static final String COLLECTION_NAME = "OrganizationSellerAccountNumber";
    private static final String ORGANIZATION_REF = "organizationRef";
    private static final String SELLER_REF = "sellerRef";

    public OrganizationSellerAccountNumberDao() {
        super(OrganizationSellerAccountNumber.class, COLLECTION_NAME);
    }

    public OrganizationSellerAccountNumber getOrganizationSellerAccountNumber(String managedByOrgNodeId, String sellerId) {
        Query<OrganizationSellerAccountNumber> query = getQuery();
        query.field("organizationRef.id").equal(managedByOrgNodeId);
        query.field("sellerRef.id").equal(sellerId);
        return query.get();
    }

    public void updateOrganizationRef(OrganizationRef organizationRef) {
        updateRefs(ORGANIZATION_REF, organizationRef);
    }

    public void updateSellerRef(SellerRef sellerRef) {
        updateRefs(SELLER_REF, sellerRef);
    }
}
