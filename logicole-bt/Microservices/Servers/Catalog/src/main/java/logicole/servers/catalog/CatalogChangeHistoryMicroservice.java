package logicole.servers.catalog;

import logicole.apis.catalog.ICatalogChangeHistoryMicroserviceApi;
import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.common.servers.servers.Microservice;
import logicole.servers.catalog.business.CatalogChangeHistoryManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CatalogChangeHistoryMicroservice extends Microservice implements ICatalogChangeHistoryMicroserviceApi {

    @Inject
    private CatalogChangeHistoryManager changeHistoryManager;

    public CatalogChangeHistoryMicroservice() {
        super("Catalog ChangeHistory");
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
