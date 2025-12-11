package logicole.common.crossservice.sync;

import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.logging.ILogger;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class SyncUtil {
    @Inject
    private ILogger logger;

    public <T extends ReferenceObject> boolean refObjectsHaveUpdates(List<T> list, T newRef) {

        boolean anyUpdated = false;

        if (list != null && !list.isEmpty() && newRef != null) {
            for (int i = 0; i < list.size(); i++) {
                T dbRef = (T) list.get(i);
                if (refShouldBeUpdated(dbRef, newRef)) {
                    list.set(i, newRef);
                    anyUpdated = true;
                }
            }
        }
        return anyUpdated;
    }

    public boolean refShouldBeUpdated(ReferenceObject dbRef, ReferenceObject newRef) {
        boolean updated = false;
        if (newRef != null && newRef.getId() != null && newRef.getId().equals(dbRef.id)) {
            updated = true;
        }
        return updated;
    }

    public <T extends ReferenceObject> boolean refObjectsHaveDeletes(List<T> list, T newRef) {

        boolean anyDeleted = false;
        List<T> refsToDelete = new ArrayList();

        if (list != null && !list.isEmpty() && newRef != null) {
            for (int i = 0; i < list.size(); i++) {
                T dbRef = (T) list.get(i);
                if (refShouldBeUpdated(dbRef, newRef)) {
                    refsToDelete.add(dbRef);
                }
            }
        }
        // Handling actual removal here, rather than in original loop, to avoid 'concurrent modification' issues
        if (!refsToDelete.isEmpty()) {
            for (T ref : refsToDelete) {
                list.remove(ref);
            }
            anyDeleted = true;
        }
        return anyDeleted;
    }

    public void logQueryResults(int listSize, String searchCollection, String refType, String id) {
        if (listSize == 0) {
            logger.info("No {} records found for {} id of {}", searchCollection, refType, id);
        } else {
            logger.info(
                    "Found {} {} records with {} id of {}...Processing.",
                    listSize, searchCollection, refType, id);
        }

    }
}
