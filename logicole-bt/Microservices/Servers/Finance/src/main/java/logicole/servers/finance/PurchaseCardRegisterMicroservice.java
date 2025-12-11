package logicole.servers.finance;

import logicole.apis.finance.IPurchaseCardRegisterMicroserviceApi;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRegister;
import logicole.common.datamodels.finance.purchasecard.ReconciliationHistory;
import logicole.common.datamodels.finance.purchasecard.ReconciliationPeriod;
import logicole.common.servers.servers.Microservice;
import logicole.servers.finance.business.PurchaseCardRegisterManager;
import logicole.servers.finance.business.ReconciliationManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class PurchaseCardRegisterMicroservice extends Microservice implements IPurchaseCardRegisterMicroserviceApi {

    @Inject
    private PurchaseCardRegisterManager purchaseCardRegisterManager;
    @Inject
    private ReconciliationManager reconciliationManager;

    public PurchaseCardRegisterMicroservice() {
        super("Purchase Card Register Manager");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = purchaseCardRegisterManager;
    }

    @Override
    public PurchaseCardRegister createPurchaseCardRegister(PurchaseCardRegister purchaseCardRegister) {
        return purchaseCardRegisterManager.createPurchaseCardRegister(purchaseCardRegister);
    }

    @Override
    public PurchaseCardRegister getPurchaseCardRegisterById(String id) {
        return purchaseCardRegisterManager.getPurchaseCardRegisterById(id);
    }

    @Override
    public List<PurchaseCardRegister> getPurchaseCardRegisterByRef(PurchaseCardRef purchaseCardRef) {
        return purchaseCardRegisterManager.getPurchaseCardRegisterByRef(purchaseCardRef);
    }

    @Override
    public ReconciliationPeriod getCurrentReconciliationPeriod(String purchaseCardId) {
        return reconciliationManager.getCurrentReconciliationPeriod(purchaseCardId);
    }

    @Override
    public List<ReconciliationPeriod> getReconciliationPeriods(String purchaseCardId) {
        return reconciliationManager.getReconciliationPeriods(purchaseCardId);
    }

    @Override
    public List<PurchaseCardRegister> getUnreconciledRegister(String purchaseCardId) {
        return reconciliationManager.getUnreconciledRegister(purchaseCardId);
    }

    @Override
    public PurchaseCardRegister reconcile(String registerId, String amount) {
        return reconciliationManager.reconcile(registerId, amount);
    }

    @Override
    public ReconciliationHistory voidReconciliationHistory(String reconciliationHistoryId) {
        return reconciliationManager.voidReconciliationHistory(reconciliationHistoryId);
    }

    @Override
    public PurchaseCardRegister disputeRegister(String registerId, String amount) {
        return reconciliationManager.disputeRegister(registerId, amount);
    }

    @Override
    public ReconciliationPeriod updateStatementTotal(String reconciliationPeriodId, String amount) {
        return reconciliationManager.updateStatementTotal(reconciliationPeriodId, amount);
    }

    @Override
    public List<ReconciliationHistory> getReconciliationHistories(String purchaseCardRegisterId) {
        return reconciliationManager.getReconciliationHistories(purchaseCardRegisterId);
    }

    @Override
    public List<PurchaseCardRegister> getRegisterForPeriod(String purchaseCardId, String periodId) {
        return reconciliationManager.getRegisterForPeriod(purchaseCardId, periodId);
    }
}
