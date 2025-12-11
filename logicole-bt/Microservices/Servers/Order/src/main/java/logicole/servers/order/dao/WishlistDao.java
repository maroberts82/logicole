package logicole.servers.order.dao;

import logicole.common.datamodels.order.order.Wishlist;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import org.bson.Document;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class WishlistDao extends BaseOrderDao<Wishlist> {

    public WishlistDao() {
        super(Wishlist.class,  "wishlist");
    }

    public Wishlist getWishlistByName(String name, String buyerIdentifier, String userIdentifier) {
        Document filter = new Document("name", name);
        if (!StringUtil.isEmptyOrNull(buyerIdentifier)) {
            filter.append("buyerIdentifier", buyerIdentifier);
        }
        if (!StringUtil.isEmptyOrNull(userIdentifier)) {
            filter.append("userIdentifier", userIdentifier);
        }

        return findFirst(filter, "name");
    }

    public List<Wishlist> getWishlistsByBuyer(String buyerIdentifier) {
        Query<Wishlist> query = getQuery();
        query.filter("buyerIdentifier", buyerIdentifier);
        query.criteria("userIdentifier").doesNotExist();
        query.order(Sort.ascending("name"));
        return query.asList();
    }

    public List<Wishlist> getWishLists(String userIdentifier, String buyerIdentifier) {
        Query<Wishlist> query = getQuery();
        query.filter("buyerIdentifier", buyerIdentifier);
        query.or(
                query.criteria("userIdentifier").equal(userIdentifier),
                query.criteria("userIdentifier").doesNotExist()
        );
        query.order(Sort.ascending("name"));
        return query.asList();
    }

}