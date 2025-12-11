package logicole.servers.communications.business;

import logicole.common.datamodels.communications.commssequence.CommunicationsSequence;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.CommunicationsSequenceDao;
import logicole.servers.communications.utils.SequenceUtil;

import java.time.LocalDate;
import java.util.Arrays;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class SequenceManager extends BaseManager {
    @Inject
    private CommunicationsSequenceDao communicationsSequenceDao;

    public CommunicationsSequence getNextSequenceForOrgId(String orgIdentifier, String sequencePrefix) {
        char[] zeroArray = new char[3];
        String dayOfYear = SequenceUtil.formattedLongToFixedLengthString(LocalDate.now().getDayOfYear(), 3);
        String completeSequenceName;

        if (StringUtil.isBlankOrNull(sequencePrefix)) {
            completeSequenceName = orgIdentifier + SequenceUtil.SEQUENCE_NAME_POSTFIX + dayOfYear;
        } else {
            completeSequenceName = orgIdentifier + "_" + sequencePrefix.trim() + SequenceUtil.SEQUENCE_NAME_POSTFIX + dayOfYear;
        }

        CommunicationsSequence nextSequence = communicationsSequenceDao.getNextSequence(completeSequenceName);

        String seqnum = SequenceUtil.formattedLongToFixedLengthString(nextSequence.sequence, SequenceUtil.SEQUENCE_LENGTH);

        Arrays.fill(zeroArray, '0');

        // We can't have a sequence number that is all zeros so increment if necessary
        if (seqnum.endsWith(new String(zeroArray))) {
            nextSequence = communicationsSequenceDao.getNextSequence(completeSequenceName);
        }

        return nextSequence;
    }

    public CommunicationsSequence getNextUniqueIdForOrgId(String orgIdentifier) {
        String completeSequenceName = orgIdentifier + SequenceUtil.UNIQUE_ID_POSTFIX;
        return communicationsSequenceDao.getNextSequence(completeSequenceName);
    }

    public CommunicationsSequence getNextCallNumberForOrgId(String orgIdentifier) {
        String completeSequenceName = orgIdentifier + SequenceUtil.CALL_NUMBER_POSTFIX;
        return communicationsSequenceDao.getNextSequence(completeSequenceName);
    }
}
