package logicole.servers.finance.dao;

import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import logicole.common.datamodels.finance.EFundingSequenceType;
import logicole.common.datamodels.finance.FundingSequences;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;

@Dependent
public class FundingSequencesDao extends BaseFinanceDao<FundingSequences> {

    private static final String COLLECTION_NAME = "FundingSequences";

    public FundingSequencesDao() {
        super(FundingSequences.class, COLLECTION_NAME);
    }


    public int getNextSequence(EFundingSequenceType type, String organizationId, String fiscalYear) {
        Query<FundingSequences> query = getQuery();
        query.field("type").equal(type.name()   );
        query.field("fiscalYear").equal(fiscalYear);
        query.field("organizationRef.id").equal(organizationId);

        UpdateOperations<FundingSequences> updateOperation = getDatabaseOperation();
        updateOperation.inc("sequence", 1);

        FindOneAndUpdateOptions updateOptions = new FindOneAndUpdateOptions();
        updateOptions.returnDocument(ReturnDocument.AFTER);

        FundingSequences seq = findOneAndUpdate(query, updateOperation, updateOptions);
        int retval = 0;
        if (seq != null) {
            retval = seq.sequence;
        }
        return retval;
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("organizationRef", organizationRef);
    }
}
