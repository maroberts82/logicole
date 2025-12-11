package logicole.servers.abi.business.item;

import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.common.datamodels.catalog.update.FieldChange;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.item.ItemChangeHistoryDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ItemChangeHistoryManager extends BaseManager {
    @Inject
    private ItemChangeHistoryDao changeHistoryDao;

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
        List<ChangeHistory> historyRecords = changeHistoryDao.getAllHistoryRecords(changedRecordId);
        return filterDefaultRecords(historyRecords);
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
