package logicole.servers.order.dao;

import logicole.common.datamodels.order.order.OrderItemStatusCode;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class OrderItemStatusCodeDao extends BaseOrderDao<OrderItemStatusCode> {
    private static final String COLLECTION_NAME = "OrderItemStatusCode";

    public OrderItemStatusCodeDao() {
        super(OrderItemStatusCode.class, COLLECTION_NAME);
    }

    public OrderItemStatusCode getStatusByCode(String statusCode) {
        Query<OrderItemStatusCode> query = getQuery();
        query.field("statusCode").equal(statusCode);
        return query.get();
    }

}
