package logicole.servers.realpropertyproject.business;

import logicole.common.datamodels.Journal;
import logicole.common.datamodels.JournalAction;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.realpropertyproject.IJournal;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.persistence.BaseMongoDao;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@Dependent
public class JournalManager<E extends IJournal> extends BaseManager {
    @Inject
    private StringUtil stringUtil;

    public void setBaseDao(BaseMongoDao baseMongoDao) {
        this.baseMongoDao = baseMongoDao;
    }

    public List<Journal> getJournals(String id) {
	     E entity = getEntityById(id);
		 return (entity != null && entity.getJournals() != null) ? entity.getJournals() : null;
	 }

    public E saveJournal(String id, Journal journal) {
        E entity = getEntityById(id);

        if (entity != null && !StringUtil.isBlankOrNull(journal.journalEntry)) {
            addOrUpdateJournal(entity.getJournals(), journal);
            entity = (E) baseMongoDao.update((PersistedEntity) entity);
        }
        return entity;
    }

    private void addOrUpdateJournal(List<Journal> journals, Journal journal) {
        boolean journalExists = false;

        if (null != journal.journalId && null != journals) {
            for (Journal rJournal : journals) {
                if (journal.journalId.equals(rJournal.journalId)) {
                    rJournal.journalSubject = journal.journalSubject;
                    rJournal.journalEntry = journal.journalEntry;
                    addIdsToJournalActions(journal);
                    rJournal.journalActions = journal.journalActions;
                    rJournal.firstName = journal.firstName;
                    rJournal.lastName = journal.lastName;
                    rJournal.userId = journal.userId;
                    rJournal.modifiedDate = new Date();
                    journalExists = true;
                    break;
                }
            }

            if (!journalExists) {
                journal.journalId = stringUtil.getUUID();
                journal.createdDate = new Date();

                addIdsToJournalActions(journal);
                journals.add(journal);
            }
        }
    }

    private void addIdsToJournalActions(Journal journal) {
        // Add ids to Journal Action entries if they do not exist.
        for (JournalAction journalAction: journal.journalActions) {
            if (StringUtils.isEmpty(journalAction.journalActionId)) {
                journalAction.journalActionId = stringUtil.getUUID();
            }
        }
    }

    public E deleteJournal(String id, String journalId) {
        E entity = getEntityById(id);

        if (null != entity) {
            removeJournal(entity.getJournals(), journalId);
            entity = (E) baseMongoDao.update((PersistedEntity) entity);
        }
        return entity;
    }

    private void removeJournal(List<Journal> journals, String journalId) {
        for (Journal journal : journals) {
            if (journal.journalId.equals(journalId)) {
                journals.remove(journal);
                break;
            }
        }
    }

    private E getEntityById(String id) {
        return (E) baseMongoDao.findById(id);
    }
}
