package logicole.servers.inventory;

import logicole.apis.inventory.IAccountabilityMicroserviceApi;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.inventory.Return.InventoryReturn;
import logicole.common.servers.servers.Microservice;
import logicole.servers.inventory.business.AccountabilityManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class AccountabilityMicroservice extends Microservice<AccountabilityManager> implements IAccountabilityMicroserviceApi {


    @Inject
    private AccountabilityManager accountabilityManager;

    public AccountabilityMicroservice() {
        super("Accountability");
    }

    @Override
    protected void postConstruct() {
        manager = accountabilityManager;

    }

    @Override
    public List<GainType> getGainTypes() {
        return accountabilityManager.getGainTypes();
    }

    @Override
    public Integer recordGain(AccountabilityRecord accountabilityRecord) {
        return accountabilityManager.gainInventory(accountabilityRecord);
    }

    @Override
    public List<AccountabilityLog> getAccountabilityLogsByItemLocationId(String itemLocationId) {
        return accountabilityManager.getAccountabilityLogsByItemLocationId(itemLocationId);
    }

    @Override
    public List<LossType> getLossTypes() {
        return accountabilityManager.getLossTypes();
    }

    @Override
    public Integer recordLoss(AccountabilityRecord accountabilityRecord) {
        return accountabilityManager.lossInventory(accountabilityRecord);
    }

    @Override
    public InventoryReturn recordCommercialReturn(AccountabilityRecord accountabilityRecord) {
        return accountabilityManager.recordCommercialReturn(accountabilityRecord);
    }

    @Override
    public List<DestructionMethod> getDestructionMethods() {
        return accountabilityManager.getDestructionMethods();
    }

    @Override
    public Integer recordDestruction(AccountabilityRecord accountabilityRecord) {
        return accountabilityManager.destructInventory(accountabilityRecord);
    }

    @Override
    public InventoryRecord transferQuantity(AccountabilityRecord accountabilityRecord) {
        return accountabilityManager.transferQuantity(accountabilityRecord);
    }

    @Override
    public Integer recordCustomerReturn(AccountabilityRecord accountabilityRecord) {
        return accountabilityManager.customerReturn(accountabilityRecord);
    }

    @Override
    public AccountabilityLog saveAccountabilityLog(AccountabilityLog accountabilityLog) {
        return accountabilityManager.saveAccountabilityLog(accountabilityLog);
    }

    @Override
    public AccountabilityRecordDTO issueNonRoutine(AccountabilityRecord accountabilityRecord) {
        return accountabilityManager.issueNonRoutine(accountabilityRecord);
    }

}
