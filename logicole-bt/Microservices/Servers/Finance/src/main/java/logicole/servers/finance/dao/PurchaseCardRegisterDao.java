package logicole.servers.finance.dao;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.purchasecard.EReconciliationState;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRegister;
import logicole.common.datamodels.finance.purchasecard.ReconciliationPeriod;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class PurchaseCardRegisterDao extends BaseFinanceDao<PurchaseCardRegister> {
    private static final String COLLECTION_NAME = "PurchaseCardRegister";

    public PurchaseCardRegisterDao() {
        super(PurchaseCardRegister.class, COLLECTION_NAME);
    }

    public List<PurchaseCardRegister> findAvailablePCRegisterByCardRef(PurchaseCardRef purchaseCardRef) {
        Query<PurchaseCardRegister> query = getQuery();
        query.field("purchaseCardRef.name").equal(purchaseCardRef.name);
        return query.asList();
    }

    public PurchaseCardRegister findByOrderId(String id) {
        Query<PurchaseCardRegister> query = getQuery();
        query.field("orderRef.id").equal(id);
        return query.get();
    }

    public List<PurchaseCardRegister> getRegisterForPeriod(String periodId) {
        Query<PurchaseCardRegister> query = getQuery();
        query.field("reconciliationPeriodRefs.id").equal(periodId);
        return query.asList();
    }

    public List<PurchaseCardRegister> getUnreconciledRegister(String purchaseCardId) {
        Query<PurchaseCardRegister> query = getQuery();
        query.field("purchaseCardRef.id").equal(purchaseCardId);
        query.field("reconciliationPeriodRefs").doesNotExist();
        return query.asList();
    }

    public PurchaseCardRegister updateAmountAndState(String registerId, MonetaryValue outstandingTotal, EReconciliationState state) {
        PurchaseCardRegister register = findById(registerId);
        register.outstandingTotal = outstandingTotal;
        register.reconciliationState = state;
        update(register);
        return register;

    }

    public PurchaseCardRegister updateState(ReconciliationPeriod currentPeriod, String registerId, EReconciliationState state) {
        PurchaseCardRegister register = findById(registerId);
        register.reconciliationState = state;
        register.reconciliationPeriodRefs.add(currentPeriod.getRef());
        update(register);
        return register;
    }

    public void updateOrderInformationRef(OrderInformationRef orderInformationRef) {
        updateRefs("orderInformationRef", orderInformationRef);
    }

    public List<PurchaseCardRegister> getCurrentRegisters(String purchaseCardId, String currentPeriodId) {
        Query<PurchaseCardRegister> query = getQuery();
        query.field("purchaseCardRef.id").equal(purchaseCardId);
        query.or(
            query.criteria("reconciliationPeriodRefs").doesNotExist(),
            query.criteria("reconciliationPeriodRefs").isEmpty(),
            query.criteria("reconciliationPeriodRefs.id").equal(currentPeriodId),
            query.criteria("reconciliationState").notEqual(EReconciliationState.COMPLETE.name())
        );
        return query.asList(); }

}
