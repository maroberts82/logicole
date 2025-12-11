package logicole.common.servers.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class ModelClass extends PersistedEntity implements IReferencedData {

    public String identifier;
    public String modelName;
    public String description;
    public ComplexNestedObject complexNestedObject;

    @Override
    @JsonIgnore
    @BsonIgnore
    public ModelClassRef getRef() {
        ModelClassRef ref = new ModelClassRef();
        ref.id = this.getId();
        ref.identifier = this.identifier;
        ref.modelName = this.modelName;
        ref.description = this.description;
        ref.dangThisIsComplex = this.complexNestedObject.dangThisIsComplex;
        ref.endpointRef = this.complexNestedObject.endpointRef;
        ref.nestedNestedName = this.complexNestedObject.complexNestedNestedObject.nestedNestedName;
        ref.roleRef = this.complexNestedObject.complexNestedNestedObject.roleRef;
        return ref;
    }

}
