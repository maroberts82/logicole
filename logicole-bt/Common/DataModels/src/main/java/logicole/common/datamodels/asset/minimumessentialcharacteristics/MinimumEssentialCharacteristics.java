package logicole.common.datamodels.asset.minimumessentialcharacteristics;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MinimumEssentialCharacteristics extends PersistedEntity implements IReferencedData {
    public String jsn;
    public List<String> deviceCodes;
    public String nomenclature;
    public String description;
    public OrganizationRef managedByNodeRef;

    @Override
    @JsonIgnore
    @BsonIgnore
    public MinimumEssentialCharacteristicsRef getRef() {
        return new MinimumEssentialCharacteristicsRef(getId(), jsn, nomenclature, description);
    }

}
