package logicole.servers.user.business;

import logicole.common.datamodels.user.FunctionalArea;
import logicole.common.servers.business.BaseManager;
import logicole.servers.user.dao.FunctionalAreaDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class FunctionalAreaManager extends BaseManager {

    @Inject
    private FunctionalAreaDao functionalAreaDao;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  functionalAreaDao;
    }

    public FunctionalArea getFunctionalAreaById(String id){
        return functionalAreaDao.findById(id);
    }

    public List<FunctionalArea> getFunctionalAreasByNames(List<String> names){
        return functionalAreaDao.getFunctionalAreasByNames(names);
    }

}
