package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.staging.StagingFloorPlanRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class Floor extends PersistedEntity implements IReferencedData  {
    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public OrganizationRef managedByNodeRef;

    public String identifier;
    public String name;
    public String description;
    public Double height;
    public Double elevation;
    public Boolean isVacant;
    public List<Note> conversionNotes = new ArrayList<>();

    public String drawingName;
    public Boolean isDrawingActive;
    public Attachment drawing;
    public String unitOfMeasure;
    public StagingFloorPlanRef uploadedFileForConversion;

    @Override
    @BsonIgnore
    @JsonIgnore
    public FloorRef getRef() {
        FloorRef ref = new FloorRef();
        ref.id = getId();
        ref.identifier = identifier;
        ref.name = name;
        return ref;
    }
}
