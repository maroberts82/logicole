package logicole.common.servers.persistence;

import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.datamodels.user.RoleRef;

import java.util.Objects;

public class ModelClassRef extends ReferenceObject {
    public String identifier;
    public String modelName;
    public String description;
    public String dangThisIsComplex;
    public EndpointRef endpointRef;
    public String nestedNestedName;
    public RoleRef roleRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ModelClassRef that = (ModelClassRef) o;
        return Objects.equals(identifier, that.identifier) && Objects.equals(modelName, that.modelName) && Objects.equals(description, that.description) && Objects.equals(dangThisIsComplex, that.dangThisIsComplex) && Objects.equals(endpointRef, that.endpointRef) && Objects.equals(nestedNestedName, that.nestedNestedName) && Objects.equals(roleRef, that.roleRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), identifier, modelName, description, dangThisIsComplex, endpointRef, nestedNestedName, roleRef);
    }
}
