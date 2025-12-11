package logicole.common.datamodels.general.tree;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.HashMap;
import java.util.Map;

public class Versioned<T> {
    public T current;
    public Map<String, T> history = new HashMap<>();
    public VersionRef versionRef;

    public Versioned(){}

    public Versioned(VersionRef versionRef, T data) {
        this.versionRef = versionRef;
        current = data;
    }

    @BsonIgnore
    @JsonIgnore
    public void setCurrent(VersionRef versionRef, T theObject) {
        history.put(this.versionRef.toString(), current);
        current = theObject;
        this.versionRef = versionRef;
    }
}
