package logicole.servers.dmlss.business;

import logicole.common.datamodels.dmlss.DmlssInventoryRecord;
import logicole.common.datamodels.dmlss.SearchInputDmlesInventoryRecord;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.search.request.DmlesSearchSource;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.dmlss.dao.ConfigurationDao;
import logicole.servers.dmlss.dao.DmlssInventoryRecordDao;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class DmlssInventoryManager extends BaseManager {
    @Inject
    private DmlssInventoryRecordDao dmlssInventoryRecordDao;

    @Inject
    private ConfigurationDao configurationDao;

    @PostConstruct
    public void postConstruct() {
        baseMongoDao = configurationDao;
    }

    public List<DmlssInventoryRecord> getDmlssInventoryRecords() {
        return dmlssInventoryRecordDao.findAll();
    }

    public void updateDmlssInventoryRecords(String dodaac, List<DmlssInventoryRecord> dmlssInventoryRecords) {
        dmlssInventoryRecordDao.deleteByDodaac(dodaac);

        for (DmlssInventoryRecord updatedRecord : dmlssInventoryRecords) {
            dmlssInventoryRecordDao.insert(updatedRecord);
        }
    }


    public void clearDmlssInventoryRecordsByDodaac(String dodaac) {
        dmlssInventoryRecordDao.deleteByDodaac(dodaac);
    }
}
