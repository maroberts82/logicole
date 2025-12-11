package logicole.servers.catalog.business;

import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.common.datamodels.catalog.update.FieldChange;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.catalog.dao.CatalogChangeHistoryDao;
import logicole.servers.catalog.dao.CatalogDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class CatalogChangeHistoryManager extends BaseManager {
    @Inject
    private CatalogChangeHistoryDao changeHistoryDao;
    @Inject
    private CatalogDao catalogDao;


    public Long getRecordCount(String changedRecordId) {
        return changeHistoryDao.getRecordCount(changedRecordId);
    }

    public List<ChangeHistory> getHistoryRecords(String changedRecordId,
                                                 Long start,
                                                 Long maxRecords) {
        List<ChangeHistory> historyRecords =  changeHistoryDao.getHistoryRecords(changedRecordId, start, maxRecords);
        return filterDefaultRecords(historyRecords);
    }

    public List<ChangeHistory> getAllHistoryRecords(String changedRecordId) {
        List<ChangeHistory> historyRecords = new ArrayList<>();
        Catalog catalogRecord = catalogDao.findById(changedRecordId);
        if (!Objects.isNull(catalogRecord)) {
            List<Catalog> catalogSourcingRecordList =
                    catalogDao.getAllRecordsWithCatalogItemIdentifier(catalogRecord.catalogItemIdentifier, catalogRecord.buyerRef.currentNodeRef.id);
            for (Catalog sourcingRecord : catalogSourcingRecordList) {
                historyRecords.addAll(changeHistoryDao.getAllHistoryRecords(sourcingRecord.getId()));
            }
        }
        historyRecords = filterDefaultRecords(historyRecords);
        return historyRecords;
    }

    public ChangeHistory addHistory( ChangeHistory newHistoryRecord){
        return changeHistoryDao.addHistory(newHistoryRecord);
    }

    private List<ChangeHistory> filterDefaultRecords(List<ChangeHistory> historyRecords) {
        List<ChangeHistory> filteredRecords = new ArrayList<>();
        for (ChangeHistory record : historyRecords) {
            List<FieldChange> filteredChanges = new ArrayList<>();
            for (FieldChange change : record.fieldChanges) {
                if (!updatedValueIsDefault(change)) {
                    filteredChanges.add(change);
                }
            }
            record.fieldChanges = filteredChanges;
            filteredRecords.add(record);
        }
        return filteredRecords;
    }

    private boolean updatedValueIsDefault(FieldChange change) {
        boolean updatedValueIsDefault = false;

        switch (change.fieldType) {
            case "string":
                if (isDefaultString(change.initialValue) && isDefaultString(change.updatedValue)) {
                    updatedValueIsDefault = true;
                }
                break;
            case "number":
                if (isDefaultNumber(change.initialValue) && isDefaultNumber(change.updatedValue)) {
                    updatedValueIsDefault = true;
                }
                break;
            case "boolean":
                if (isDefaultBoolean(change.initialValue) && isDefaultBoolean(change.updatedValue)) {
                    updatedValueIsDefault = true;
                }
                break;
            default:
                break;
        }
        return updatedValueIsDefault;
    }

    private boolean isDefaultString(String initialValue) {
        return (StringUtil.isEmptyOrNull(initialValue)) || (initialValue.equalsIgnoreCase("No Value"));
    }

    private boolean isDefaultBoolean(String initialValue) {
        return ("false".equalsIgnoreCase(initialValue)) || (initialValue.equalsIgnoreCase("No Value"));
    }

    private boolean isDefaultNumber(String initialValue) {
        return ("0.0".equals(initialValue)) || (initialValue.equalsIgnoreCase("No Value"));
    }
}
