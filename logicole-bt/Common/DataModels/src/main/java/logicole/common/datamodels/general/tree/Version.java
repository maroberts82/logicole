package logicole.common.datamodels.general.tree;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

public class Version<T> extends PersistedEntity implements IReferencedData {
    public Integer versionNumber = 1;
    public String purpose = "Original Value";
    public List<T> changes = new ArrayList<>();

    @Override
    @BsonIgnore
    @JsonIgnore
    public VersionRef getRef() {
        VersionRef ref = new VersionRef();
        ref.id = getId();
        ref.versionNumber = versionNumber;
        ref.purpose = purpose;

        return ref;
    }
}
