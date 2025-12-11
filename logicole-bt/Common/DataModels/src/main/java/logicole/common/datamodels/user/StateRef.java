package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.featureflag.IFeatureFlaggedItem;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StateRef extends ReferenceObject implements NamedItem {
    public String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        StateRef stateRef = (StateRef) o;
        return Objects.equals(name, stateRef.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name);
    }

    @Override
    public String getName() {
        return name;
    }

}
