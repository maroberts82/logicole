package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.ProcessCode;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class ProcessCodeCommunicationsDao extends BaseCommunicationsDao<ProcessCode> {
    private static final String COLLECTION_NAME = "ProcessCode";
    public ProcessCodeCommunicationsDao() {
        super( ProcessCode.class, COLLECTION_NAME);
    }

    public List<ProcessCode> getProcessCodeList() {
        Query<ProcessCode> query = getQuery();
//        query.order("code");      // !!! ordering does not work at the moment
        return query.asList();
    }

    public List<ProcessCode> getProcessCodeListByProcessCode(String code) {
        Query<ProcessCode> query = getQuery();

       query.field("code").equal(code);

        return query.asList();
    }

    public ProcessCode getProcessCodeByProcessCode(String code) {
        Query<ProcessCode> query = getQuery();
        query.field("code").equal(code);

        return query.get();
    }

    public ProcessCode getProcessCodeById(String id) {
        return findById(id);
    }
}
