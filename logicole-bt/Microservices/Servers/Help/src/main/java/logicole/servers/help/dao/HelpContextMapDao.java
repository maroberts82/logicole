package logicole.servers.help.dao;

import java.util.List;

import javax.enterprise.context.Dependent;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.help.HelpContextMap;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.help.business.HelpManager;

@Dependent
public class HelpContextMapDao extends BaseMongoDao<HelpContextMap> {

    private static final String DBNAME = "dmlesHelp";
    private static final String COLLECTION_NAME = "HelpContextMap";

    private static final String APPLIES_TO_STATE_FLD = "appliesToState";
    private static final String STATUS_FLD = "status";

    public HelpContextMapDao() {
        super(HelpContextMap.class, DBNAME, COLLECTION_NAME);
    }

    public List<HelpContextMap> getAllHelpContextMaps() {
        Query<HelpContextMap> query = getQuery();
        return query.asList();
    }

    public List<HelpContextMap> getAllPubOrDevMaps() {
        Query<HelpContextMap> query = getQuery();
        query.or(
                query.criteria(STATUS_FLD).equal(HelpManager.PUBLISHED),
                query.criteria(STATUS_FLD).equal(HelpManager.IN_DEVELOPMENT)
        );
        return query.asList();
    }

    public List<HelpContextMap> getAllPublishedMaps() {
        Query<HelpContextMap> query = getQuery();
        query.field(STATUS_FLD).equal(HelpManager.PUBLISHED);
        return query.asList();
    }

    public List<HelpContextMap> getHelpContextMapList(String stateBase, int status) {
        Query<HelpContextMap> query = getQuery();
        query.field(APPLIES_TO_STATE_FLD).startsWithIgnoreCase(stateBase);
        if (status == HelpManager.PUB_ONLY) {
            query.field(STATUS_FLD).equal(HelpManager.PUBLISHED);
        } else if (status == HelpManager.PUB_OR_DEV) {
            query.or(
                    query.criteria(STATUS_FLD).equal(HelpManager.PUBLISHED),
                    query.criteria(STATUS_FLD).equal(HelpManager.IN_DEVELOPMENT)
            );
        } // else status == ANY_STATUS
        return query.asList();
    }

    public HelpContextMap deleteHelpContextMap(HelpContextMap helpContextMap) {
        super.delete(helpContextMap);
        return helpContextMap;
    }

    public DeleteResult forceDeleteAllHelpContextMaps() {
        boolean temp = this.allowDelete;
        this.allowDelete = true;
        Query<HelpContextMap> query = getQuery();
        DeleteResult result = super.forceDeleteMany(query.getFilter());
        this.allowDelete = temp;
        return result;
    }

}
