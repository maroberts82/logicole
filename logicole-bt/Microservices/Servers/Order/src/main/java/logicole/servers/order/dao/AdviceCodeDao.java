package logicole.servers.order.dao;

import logicole.common.datamodels.order.cart.AdviceCode;

import javax.enterprise.context.Dependent;

@Dependent
public class AdviceCodeDao extends BaseOrderDao<AdviceCode>{
    private static final String COLLECTION_NAME = "AdviceCode";
    public AdviceCodeDao(){
        super(AdviceCode.class, COLLECTION_NAME);
    }
}
