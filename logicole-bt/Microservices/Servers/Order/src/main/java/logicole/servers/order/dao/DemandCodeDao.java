package logicole.servers.order.dao;

import logicole.common.datamodels.order.cart.DemandCode;

import javax.enterprise.context.Dependent;

@Dependent
public class DemandCodeDao  extends BaseOrderDao<DemandCode>{
    private static final String COLLECTION_NAME = "DemandCode";
    public DemandCodeDao(){
        super(DemandCode.class, COLLECTION_NAME);
    }
}
