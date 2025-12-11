package logicole.servers.receipt.dao;

import logicole.common.datamodels.receipt.Receipt;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ReceiptDao extends BaseReceiptDao<Receipt> {

    private static final String COLLECTION_NAME = "Receipt";

    public ReceiptDao() {
        super(Receipt.class, COLLECTION_NAME);
    }


    public List<Receipt> getDueInsByBuyerId(String id){
        Query<Receipt> query = getQuery();
        query.filter("dueIn.buyerRef.id", id);
        return query.asList();
    }

    public Receipt getReceiptByDueInId(String id) {
        Query<Receipt> query = this.getQuery();
        query.or(
                query.field("duein.id").equal(id)
        );
        return query.get();

    }

    public List<Receipt> getDueInsBySellerId(String id){
        Query<Receipt> query = getQuery();
        query.filter("dueIn.sellerRef.id", id);
        return query.asList();
    }

    public List<Receipt> getDueInsByPartialEnterpriseProductIdentifier(String partialProductIdentifier) {
        Query<Receipt> query = this.getQuery();
        //query.field("organizationIdentifier").equal(organizationIdentifier);
        query.field("dueIn.customerItemSourcing.enterpriseProductIdentifier").startsWith(partialProductIdentifier);
        return query.asList();
    }

}