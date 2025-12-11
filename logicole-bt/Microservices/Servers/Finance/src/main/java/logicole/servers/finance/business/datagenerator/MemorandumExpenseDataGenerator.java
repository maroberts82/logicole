package logicole.servers.finance.business.datagenerator;

import logicole.common.datamodels.finance.EFundingSequenceType;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingSequences;
import logicole.servers.finance.dao.FundingSequencesDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("memorandumExpenseDataGenerator")
public class MemorandumExpenseDataGenerator implements IFundingNodeDataGenerator {

    @Inject
    FundingSequencesDao fundingSequencesDao;

    @Override
    public String generateChildName(FundingNodeChild child) {

        int sequence = fundingSequencesDao.getNextSequence(EFundingSequenceType.CHILD_NAME,
                child.fundingSourceRef.owningOrg.id, child.fiscalYear);

        if (sequence == 0) {
            FundingSequences fundingSequences = new FundingSequences();
            fundingSequences.sequence = 1;
            fundingSequences.fiscalYear = child.fiscalYear;
            fundingSequences.type = EFundingSequenceType.CHILD_NAME;
            fundingSequences.organizationRef = child.fundingSourceRef.owningOrg;
            fundingSequences = fundingSequencesDao.insert(fundingSequences);
            sequence = fundingSequences.sequence;
        }
        String sequenceString = String.format("%03d", sequence);
        String fy = child.fiscalYear.substring(3,4);

        return String.format("%s%s%s", child.fundingSourceRef.owningOrg.nodeIdentifier, fy, sequenceString);
    }
}
