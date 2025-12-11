package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Element extends PersistedEntity implements IReferencedData, NamedItem{

    public String name;
    public String functionalArea;

    @Override
    public String getName() {
        return name;
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public ElementRef getRef() {
        ElementRef ref = new ElementRef();
        ref.id = getId();
        ref.name = this.name;
        return ref;
    }

 
}
