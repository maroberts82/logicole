package logicole.servers.realproperty.dao.lookupdata;

import logicole.common.datamodels.realproperty.lookupdata.CommandClaimant;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimantRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class CommandClaimantDao extends BaseLookUpDataDao<CommandClaimant> {

    private static final String COLLECTION_NAME = "CommandClaimant";
    private static final boolean ALLOW_DELETE = true;

    public CommandClaimantDao() {
        super(CommandClaimant.class, COLLECTION_NAME, CommandClaimantRef.class, ALLOW_DELETE);
    }


    public CommandClaimant findByCode(String code) {

        Query<CommandClaimant> query = getQuery();
        query.field("code").equal(code);

        return query.get();
    }

    public CommandClaimant findByCodeIgnoreCase(String code) {

        Query<CommandClaimant> query = getQuery();
        query.field("code").equalIgnoreCase(code);

        return query.get();
    }

}
