package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.commssequence.CommunicationsSequence;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.Date;

@Dependent
public class CommunicationsSequenceDao extends BaseCommunicationsDao<CommunicationsSequence> {
    private static final String COLLECTION_NAME = "CommsSequence";

    public CommunicationsSequenceDao() {
        super(CommunicationsSequence.class, COLLECTION_NAME);
    }

    public CommunicationsSequence getNextSequence(String sequenceName) {
        CommunicationsSequence commsSequence;
        Query<CommunicationsSequence> query = getQuery();

        query.and(
                query.criteria("sequenceName").equal(sequenceName)
        );

        UpdateOperations<CommunicationsSequence> ops = getDatabaseOperation();
        ops.inc("sequence");
        commsSequence = findOneAndUpdate(query, ops);

        if (commsSequence == null) {
            commsSequence = new CommunicationsSequence();
            commsSequence.sequenceName = sequenceName;
            commsSequence.sequence = 1L;
            this.insert(commsSequence);
        }

        return commsSequence;
    }
}
