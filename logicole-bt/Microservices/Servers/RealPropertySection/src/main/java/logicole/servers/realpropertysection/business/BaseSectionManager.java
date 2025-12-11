package logicole.servers.realpropertysection.business;

import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.realpropertysection.dao.SectionConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class BaseSectionManager extends BaseManager {

    @Inject
    protected SectionConfigurationDao sectionConfigurationDao;
    @Inject
    protected JSONUtil jsonUtil;

    public ESearchEngine getSearchEngine(String searchEngineName) {
        Configuration config = sectionConfigurationDao.getConfigProperty(searchEngineName);
        ESearchEngine searchEngine = ESearchEngine.MONGO;
        if (config.value.equalsIgnoreCase(ESearchEngine.ELASTIC.getJsonValue()) ) {
            searchEngine = ESearchEngine.ELASTIC;
        } else if (config.value.equalsIgnoreCase(ESearchEngine.MONGO.getJsonValue()) ) {
            searchEngine = ESearchEngine.MONGO;
        }
        return searchEngine;
    }
}
