package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.general.util.string.StringUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.bson.types.ObjectId;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ItemId {
    @JsonIgnore
    public ObjectId _id;
    public String id;
    public String itemId;

    public ItemId() {
    }

    public String getId() {
        if (id == null && _id != null) {
            id = _id.toHexString();
        }
        return id;
    }

    public void setId(String id) {
        this._id = getIdFromString(id);
        this.id = id;
    }

    private ObjectId getIdFromString(String id) {
        ObjectId objectId;
        if (StringUtil.isBlankOrNull(id)) {
            objectId = new ObjectId();
        } else {
            objectId = new ObjectId(id);
        }
        return objectId;
    }
}
