package logicole.gateway.services.abi.item;

import logicole.apis.abi.item.IItemChangeHistoryMicroserviceApi;
import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ItemChangeHistoryService extends BaseGatewayService<IItemChangeHistoryMicroserviceApi> {

    public ItemChangeHistoryService() {
        super("Abi");
    }

    public Long getRecordCount(String changedRecordId) {
        return microservice.getRecordCount(changedRecordId);
    }

    public List<ChangeHistory> getHistoryRecords(String changedRecordId,
                                                 Long start,
                                                 Long maxRecords) {
        return microservice.getHistoryRecords(changedRecordId, start, maxRecords);
    }

    public List<ChangeHistory> getAllHistoryRecords(String changedRecordId) {
        return microservice.getAllHistoryRecords(changedRecordId);
    }

    public ChangeHistory addHistory(ChangeHistory newHistoryRecord) {
        return microservice.addHistory(newHistoryRecord);
    }
}
