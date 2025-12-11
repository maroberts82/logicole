package logicole.servers.sale.dao;

import logicole.common.datamodels.sale.seller.Seller;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class SellerDao extends BaseSaleDao<Seller> {

    private static final String COLLECTION_NAME = "seller";

    public SellerDao() {
        super(Seller.class, COLLECTION_NAME, SellerRef.class);
    }

    public List<Seller> getInternalSellerList() {
        Query<Seller> query = getQuery();
        query.filter("isExternal", false);
        return query.asList();
    }

    public Seller getSellerByName(String sellerName){
        Query<Seller> query = getQuery();
        query.field("sellerName").equal(sellerName);
        return query.get();
    }

    public List<Seller> getSellerByType(String sellerType){
        Query<Seller> query = getQuery();
        query.field("sellerTypeRef.sellerType").equal(sellerType);
        return query.asList();
    }

    public List<Seller> getSellerByTypes(List<String> sellerTypes){
        Query<Seller> query = getQuery();
        query.field("sellerTypeRef.sellerType").hasAnyOf(sellerTypes);
        query.order(Sort.ascending("sellerName"));
        return query.asList();
    }

    public String getSellerIdByName(String sellerName){
        Query<Seller> query = getQuery();
        query.field("sellerName").equal(sellerName);
        return query.get().getId();
    }

    public List<Seller> getSellerList(boolean externalIndicator){
        Query<Seller> query = getQuery();
        query.field("isExternal").equal(externalIndicator);
        return query.asList();
    }

    public Seller getSellerForOrganizationIdentifier(String organizationId){
        Query<Seller> query = getQuery();
        query.field("organizationIdentifier").equal(organizationId);
        return query.get();
    }

    public Seller getSellerByPrimeVendorCode(String primeVendorCode){
        Query<Seller> query = getQuery();
        query.field("primeVendorCd").equalIgnoreCase(primeVendorCode);
        query.field("sellerTypeRef.sellerType").equalIgnoreCase("DPV");
        return query.get();
    }

    public Seller getSellerByRoutingIdentifier(String routingIdentifierCode) {
        Query<Seller> query = getQuery();
        query.field("routingIdentifierCode").equalIgnoreCase(routingIdentifierCode);
        return query.get();
    }
}
