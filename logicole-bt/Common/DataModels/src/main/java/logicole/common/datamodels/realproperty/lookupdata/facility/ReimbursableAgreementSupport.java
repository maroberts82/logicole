package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReimbursableAgreementSupport extends PersistedEntity implements IReferencedData {

    public String code;
    public String description;
    public Integer supportPercentage;

    @Override
    @BsonIgnore
    @JsonIgnore
    public ReimbursableAgreementSupportRef getRef() {
        ReimbursableAgreementSupportRef ref = new ReimbursableAgreementSupportRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        ref.supportPercentage = supportPercentage;
        return ref;
    }
}