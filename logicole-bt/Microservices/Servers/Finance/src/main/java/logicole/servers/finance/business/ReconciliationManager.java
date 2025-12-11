package logicole.servers.finance.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.purchasecard.EReconciliationState;
import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRegister;
import logicole.common.datamodels.finance.purchasecard.ReconciliationHistory;
import logicole.common.datamodels.finance.purchasecard.ReconciliationPeriod;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.finance.dao.PurchaseCardRegisterDao;
import logicole.servers.finance.dao.ReconciliationHistoryDao;
import logicole.servers.finance.dao.ReconciliationPeriodDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class ReconciliationManager extends BaseManager {

    @Inject
    private ReconciliationPeriodDao reconciliationPeriodDao;
    @Inject
    private PurchaseCardRegisterDao purchaseCardRegisterDao;
    @Inject
    private PurchaseCardManager purchaseCardManager;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private ReconciliationHistoryDao reconciliationHisotryDao;

    @PostConstruct
    public void postConstruct() {
        this.baseMongoDao = reconciliationPeriodDao;
    }

    public ReconciliationPeriod getCurrentReconciliationPeriod(String purchaseCardId) {
        ReconciliationPeriod reconciliationPeriod = reconciliationPeriodDao.getCurrentReconciliationPeriod(purchaseCardId);
        if (reconciliationPeriod == null) {
            PurchaseCard purchaseCard = purchaseCardManager.findById(purchaseCardId);
            if (purchaseCard == null) {
                throw new ApplicationException("Purchase Card not found");
            }
            reconciliationPeriod = new ReconciliationPeriod();
            reconciliationPeriod.startDate = getStartDate(purchaseCard.statementBeginDay, LocalDate.now());
            reconciliationPeriod.endDate = getEndDate(reconciliationPeriod.startDate, purchaseCard);
            reconciliationPeriod.userProfileRef = purchaseCard.userProfileRef;
            reconciliationPeriod.purchaseCardRef = purchaseCard.getRef();
            reconciliationPeriod = reconciliationPeriodDao.insert(reconciliationPeriod);
        }
        return reconciliationPeriod;
    }

    Date getStartDate(int statementBeginDay, LocalDate currentdate) {

        Date startDate;
        int todayDayOfMonth = currentdate.getDayOfMonth();
        if (todayDayOfMonth > statementBeginDay) {
            LocalDate localStartDate = LocalDate.of(currentdate.getYear(), currentdate.getMonthValue(), statementBeginDay);
            startDate = dateUtil.dateFromLocalDate(localStartDate);
        } else {
            int month = currentdate.getMonthValue();
            int year = currentdate.getYear();
            if (month == 1) {
                month = 12;
                year = year - 1;
            } else {
                month = month -1;
            }
            LocalDate localStartDate = LocalDate.of(year, month, statementBeginDay);
            startDate = DateUtil.dateFromLocalDate(localStartDate);
        }
        return startDate;
    }

    Date getEndDate(Date startDate, PurchaseCard purchaseCard) {
        int endDay = purchaseCard.statementEndDay;
        Date endDate = dateUtil.manipulateDate(startDate, Calendar.MONTH, 1);
        endDate = dateUtil.setDate(endDate, Calendar.DAY_OF_MONTH, endDay);
        return endDate;
    }

    public List<ReconciliationPeriod> getReconciliationPeriods(String purchaseCardId) {
        return reconciliationPeriodDao.getReconciliationPeriods(purchaseCardId);
    }

    public List<PurchaseCardRegister> getUnreconciledRegister(String purchaseCardId) {
        return purchaseCardRegisterDao.getUnreconciledRegister(purchaseCardId);
    }

    public PurchaseCardRegister reconcile(String registerId, String amountStr) {
        PurchaseCardRegister persisted = purchaseCardRegisterDao.findById(registerId);

        MonetaryValue amount = new MonetaryValue(amountStr);
        PurchaseCardRegister updated = updateRegister(persisted, amount, ReconciliationHistory.EReconciliationAction.PAYMENT);

        ReconciliationPeriod currentPeriod = getCurrentReconciliationPeriod(updated.purchaseCardRef.id);
        updateReconciliationPeriod(currentPeriod.getId(), amount);
        return updated;
    }

    void updateReconciliationPeriod(String reconciliationPeriodId, MonetaryValue amount) {
        ReconciliationPeriod reconciliationPeriod = reconciliationPeriodDao.findById(reconciliationPeriodId);
        reconciliationPeriod.paymentTotal = reconciliationPeriod.paymentTotal.add(amount);
        MonetaryValue remaining = reconciliationPeriod.statementTotal.subtract(reconciliationPeriod.paymentTotal);
        if (remaining.equals(new MonetaryValue())) {
            reconciliationPeriod.reconciledDate = new Date();
        }

        reconciliationPeriodDao.updateOutstandingTotal(reconciliationPeriod.getId(), amount, reconciliationPeriod.reconciledDate);
    }

    PurchaseCardRegister updateRegister(PurchaseCardRegister register, MonetaryValue amount
            , ReconciliationHistory.EReconciliationAction action) {
        return updateRegister(register, amount, action, true);
    }

    PurchaseCardRegister updateRegister(PurchaseCardRegister register, MonetaryValue amount
            , ReconciliationHistory.EReconciliationAction action
            , boolean createHistory) {
        register.outstandingTotal = register.outstandingTotal.subtract(amount);
        register.reconciledTotal = register.reconciledTotal.add(amount);
        if (register.outstandingTotal.equals(new MonetaryValue())) {
            register.reconciliationState = EReconciliationState.COMPLETE;
        } else {
            register.reconciliationState = EReconciliationState.PARTIAL;
        }
        ReconciliationPeriod currentPeriod = getCurrentReconciliationPeriod(register.purchaseCardRef.id);

        if (createHistory) {
            addReconciliationHistory(currentPeriod, register, amount, action);
        }
        return purchaseCardRegisterDao.update(register);
    }

    void addReconciliationHistory(ReconciliationPeriod currentPeriod,
                                  PurchaseCardRegister register, MonetaryValue amount,
                                  ReconciliationHistory.EReconciliationAction action) {
        var history = new ReconciliationHistory();
        history.bankStatementAmount = amount;
        history.bankStatementDate = currentPeriod.endDate;
        history.byUser = new UserProfileRef();
        history.byUser.fullName = getCurrentUser().fullName;
        history.occurredDate = new Date();
        history.purchaseCardRegisterRef = register.getRef();
        history.reconciliationAction = action;
        history.reconciliationPeriodRef = currentPeriod.getRef();
        reconciliationHisotryDao.insert(history);
    }

    public ReconciliationHistory voidReconciliationHistory(String reconciliationHistoryId) {
        ReconciliationHistory history = reconciliationHisotryDao.findById(reconciliationHistoryId);
        MonetaryValue amount = history.bankStatementAmount.multiply(-1);
        PurchaseCardRegister register = purchaseCardRegisterDao.findById(history.purchaseCardRegisterRef.id);

        updateRegister(register,amount, ReconciliationHistory.EReconciliationAction.PAYMENT, false);
        updateReconciliationPeriod(history.reconciliationPeriodRef.id, amount);


        return reconciliationHisotryDao.voidReconciliationHistory(reconciliationHistoryId, getCurrentUser());
    }

    public PurchaseCardRegister disputeRegister(String registerId, String amount) {
        PurchaseCardRegister register = purchaseCardRegisterDao.findById(registerId);
        ReconciliationPeriod currentPeriod = getCurrentReconciliationPeriod(register.purchaseCardRef.id);

        MonetaryValue value = new MonetaryValue(amount);
        addReconciliationHistory(currentPeriod, register, value, ReconciliationHistory.EReconciliationAction.DISPUTE);
        return purchaseCardRegisterDao.updateState(currentPeriod, registerId, EReconciliationState.DISPUTE);
    }

    public ReconciliationPeriod updateStatementTotal(String reconciliationPeriodId, String amount) {
        // TODO: Is ReconciliationHistory needed here?

        return reconciliationPeriodDao.updateStatementTotal(reconciliationPeriodId, amount);
    }

    public List<ReconciliationHistory> getReconciliationHistories(String purchaseCardRegisterId) {
        return reconciliationHisotryDao.getReconciliationHistories(purchaseCardRegisterId);
    }

    public List<PurchaseCardRegister> getRegisterForPeriod(String purchaseCardId, String periodId) {
        ReconciliationPeriod currentPeriod = getCurrentReconciliationPeriod(purchaseCardId);
        String currentPeriodId = currentPeriod.getId();
        List<PurchaseCardRegister> registers;

        if (periodId == null || currentPeriodId.equals(periodId)) {
            registers = purchaseCardRegisterDao.getCurrentRegisters(purchaseCardId, currentPeriodId);
        } else {
            registers = purchaseCardRegisterDao.getRegisterForPeriod(periodId);
        }

        return registers;
    }
}
