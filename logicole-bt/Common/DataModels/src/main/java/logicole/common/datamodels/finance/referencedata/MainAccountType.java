package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.Duration;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MainAccountType extends PersistedEntity implements IReferencedData {
    public String code;
    public String description;
    public List<Duration> duration;
    public String availabilityTypeCode;
    public OrganizationRef managedByNodeRef;

    @BsonIgnore
    public String getDefaultDuration() {
        for (Duration result : duration) {
            if (result.isDefault) {
                return result.name;
            }
        }
        return "";
    }

    @BsonIgnore
    public List<String> getDurations() {
        List<String> temp = new ArrayList<>();
        for (Duration result : duration) {
            temp.add(result.name);
        }
        return temp;
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public MainAccountTypeRef getRef() {
        MainAccountTypeRef ref = new MainAccountTypeRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}
