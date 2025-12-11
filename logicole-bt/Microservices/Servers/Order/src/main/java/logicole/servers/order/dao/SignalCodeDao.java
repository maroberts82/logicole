package logicole.servers.order.dao;

import logicole.common.datamodels.order.cart.SignalCode;

import javax.enterprise.context.Dependent;

@Dependent
public class SignalCodeDao extends BaseOrderDao<SignalCode>{
    private static final String COLLECTION_NAME = "SignalCode";
    public SignalCodeDao(){
        super(SignalCode.class, COLLECTION_NAME);
    }
}
