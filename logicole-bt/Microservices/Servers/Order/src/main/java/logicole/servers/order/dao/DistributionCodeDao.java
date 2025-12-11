package logicole.servers.order.dao;

import logicole.common.datamodels.order.cart.DistributionCode;

import javax.enterprise.context.Dependent;

@Dependent
public class DistributionCodeDao extends BaseOrderDao<DistributionCode>{
    private static final String COLLECTION_NAME = "DistributionCode";
    public DistributionCodeDao(){
        super(DistributionCode.class, COLLECTION_NAME);
    }
}
