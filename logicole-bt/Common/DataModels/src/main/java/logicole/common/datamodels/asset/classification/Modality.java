package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Modality extends PersistedEntity implements IReferencedData {
    public Boolean isActive;

    public String name;
    public String revisedBy;

    public OrganizationRef managedByNodeRef;

    public List<ModalityDocumentation> documentationRequirements = new ArrayList<>();

    @LcJsonFormatDate
    public Date revisedByDate;

    @Override
    @JsonIgnore
    @BsonIgnore
    public ModalityRef getRef() {
        return new ModalityRef(getId(), name);
    }
}
