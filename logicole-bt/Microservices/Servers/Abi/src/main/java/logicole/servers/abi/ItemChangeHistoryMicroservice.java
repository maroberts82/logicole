package logicole.servers.abi;

import logicole.apis.abi.item.IItemChangeHistoryMicroserviceApi;
import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.item.ItemChangeHistoryManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class ItemChangeHistoryMicroservice extends Microservice implements IItemChangeHistoryMicroserviceApi {

    @Inject
    private ItemChangeHistoryManager changeHistoryManager;

    public ItemChangeHistoryMicroservice() {
        super("Item Change History");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = changeHistoryManager;
    }

    @Override
    public Long getRecordCount(String changedRecordId) {
        return changeHistoryManager.getRecordCount(changedRecordId);
    }


    @Override
    public List<ChangeHistory> getHistoryRecords(String changedRecordId,
                                                 Long start,
                                                 Long maxRecords) {
        return changeHistoryManager.getHistoryRecords(changedRecordId, start, maxRecords);
    }

    @Override
    public List<ChangeHistory> getAllHistoryRecords(String changedRecordId) {
        return changeHistoryManager.getAllHistoryRecords(changedRecordId);
    }

    @Override
    public ChangeHistory addHistory(ChangeHistory newHistoryRecord) {
        return changeHistoryManager.addHistory(newHistoryRecord);
    }


}
