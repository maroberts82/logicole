package logicole.servers.system.business;

import logicole.common.datamodels.general.customizabletype.CustomizableType;
import logicole.common.servers.business.BaseManager;
import logicole.servers.system.dao.CustomizableTypeDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CustomizableTypeManager extends BaseManager {

    @Inject
    private CustomizableTypeDao customizableTypeDao;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = customizableTypeDao;
    }

    public List<CustomizableType> getCustomizableTypes() {
        return customizableTypeDao.findAll();
    }
}
