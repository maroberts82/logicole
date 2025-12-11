package logicole.servers.order.dao;

import logicole.common.datamodels.order.cart.PriorityCode;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class PriorityCodeDao extends BaseOrderDao<PriorityCode>{
    private static final String COLLECTION_NAME = "Priority";
    public PriorityCodeDao(){
        super(PriorityCode.class, COLLECTION_NAME);
    }

    public List<PriorityCode> getPriorityCodesByDesignator(String designator) {
        Query<PriorityCode> query = getQuery();
        query.field("designator").equal(designator);
        return query.asList();
    }
}
