package logicole.servers.sale.dao;

import logicole.common.datamodels.sale.seller.BuyerSellerAccount;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class BuyerSellerAccountDao extends BaseSaleDao<BuyerSellerAccount> {
    private static final String COLLECTION_NAME = "buyerSellerAccount";

    public BuyerSellerAccountDao() {
        super(BuyerSellerAccount.class, COLLECTION_NAME);
    }
    public BuyerSellerAccount findById(String id) {
        Query<BuyerSellerAccount> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        return query.get();
    }

    public List<BuyerSellerAccount> findListByBuyerId(String buyerId) {
        Query<BuyerSellerAccount> query = getQuery();
        query.field("buyerId").equal(buyerId);
        return query.asList();
    }

    public List<BuyerSellerAccount> findListBySellerId(String sellerId) {
        Query<BuyerSellerAccount> query = getQuery();
        query.field("sellerId").equal(sellerId);
        return query.asList();
    }

    public List<BuyerSellerAccount> findListByContractId(String contractId) {
        Query<BuyerSellerAccount> query = getQuery();
        query.field("contractId").equal(contractId);
        return query.asList();
    }

    public BuyerSellerAccount getBuyerSellerAccount(String buyerId, String sellerId) {
        Query<BuyerSellerAccount> query = getQuery();
        query.field("buyerId").equal(buyerId);
        query.field("sellerId").equal(sellerId);
        return query.get();
    }
}
