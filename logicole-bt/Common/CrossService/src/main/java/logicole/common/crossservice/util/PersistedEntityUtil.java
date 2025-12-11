package logicole.common.crossservice.util;

import logicole.common.datamodels.IPersistedEntity;
import logicole.common.datamodels.product.Offer;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PersistedEntityUtil {

    public List<String> getIds(List<? extends IPersistedEntity> entities) {
        List<String> ids = new ArrayList<>();
        for (IPersistedEntity entity: entities) {
            ids.add(entity.getId());
        }
        return ids;
    }

    public List<ObjectId> getObjectIds(List<? extends IPersistedEntity>  entities) {
        List<ObjectId> ids = new ArrayList<>();
        for (IPersistedEntity entity: entities) {
            ids.add(entity.getObjectId());
        }
        return ids;
    }

    public List<ObjectId> getObjectIdsFromStrings(List<String> strIds) {
        List<ObjectId> ids = new ArrayList<>();
        for (String id: strIds) {
            ids.add(new ObjectId(id));
        }
        return ids;
    }
}
