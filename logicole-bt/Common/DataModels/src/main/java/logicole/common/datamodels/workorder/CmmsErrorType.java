package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CmmsErrorType extends PersistedEntity implements IReferencedData {
    public String errorType;
    public String description;
    public boolean actionFailed;

    @Override
    @JsonIgnore
    @BsonIgnore
    public CmmsErrorTypeRef getRef() {
        CmmsErrorTypeRef ref = new CmmsErrorTypeRef();
        ref.id = getId();
        ref.errorType = this.errorType;
        ref.description = this.description;
        ref.actionFailed = this.actionFailed;
        return ref;
    }

}
