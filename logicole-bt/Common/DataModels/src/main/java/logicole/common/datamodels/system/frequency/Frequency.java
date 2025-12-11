package logicole.common.datamodels.system.frequency;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.recurrence.ERecurrenceType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Frequency extends PersistedEntity implements IReferencedData {
    public String name;
    public String searchName;
    public int recurEvery;
    public ERecurrenceType recurrenceType;
    public OrganizationRef managedByNodeRef = new OrganizationRef();
    public Integer rollupPriority;

    @Override
    @BsonIgnore
    @JsonIgnore
    public FrequencyRef getRef() {
        FrequencyRef ref = new FrequencyRef();
        ref.id = this.getId();
        ref.name = this.name;
        ref.recurEvery = this.recurEvery;
        ref.recurrenceType = this.recurrenceType;
        ref.managedByNodeRef = this.managedByNodeRef;
        ref.rollupPriority = this.rollupPriority;
        return ref;
    }
}
