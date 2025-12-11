package logicole.servers.order.dao;

import logicole.common.datamodels.order.cart.TransactionPurposeCode;
import logicole.common.datamodels.order.cart.TransactionPurposeCodeRef;

import javax.enterprise.context.Dependent;

@Dependent
public class TransactionPurposeCodeDao extends BaseOrderDao<TransactionPurposeCode> {
    private static final String COLLECTION_NAME = "TransactionPurposeCode";

    public TransactionPurposeCodeDao() {super(TransactionPurposeCode.class, COLLECTION_NAME, TransactionPurposeCodeRef.class);}

}
