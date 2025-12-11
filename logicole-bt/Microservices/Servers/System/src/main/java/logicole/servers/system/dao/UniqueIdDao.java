package logicole.servers.system.dao;


import logicole.common.datamodels.system.EUniqueIdType;
import logicole.common.datamodels.system.UniqueId;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class UniqueIdDao extends BaseSystemDao<UniqueId> {

    private static final String COLLECTION_NAME = "UniqueId";

    public UniqueIdDao() {
        super(UniqueId.class, COLLECTION_NAME);
    }

    public UniqueId getNewUniqueId(EUniqueIdType uniqueIdType) {
        Query<UniqueId> query = getQuery();
        query.field("name").equal("CommonUniqueId");
        query.field(uniqueIdType.name()).exists();

        UniqueId uniqueId = query.get();
        if (uniqueId != null) {
            uniqueId.fundingNodeId += 1;
            this.update(uniqueId);
        } else {
            throw new FatalProcessingException("id Type not found");
        }
        return uniqueId;

    }
}
