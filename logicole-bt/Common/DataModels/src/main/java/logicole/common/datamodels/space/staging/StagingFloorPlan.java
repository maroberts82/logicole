package logicole.common.datamodels.space.staging;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.FloorRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class StagingFloorPlan extends PersistedEntity implements IReferencedData {

    // public FacilityRef facilityRef;
    public Attachment floorPlanToConvert;
    public FloorRef floorRef;
    public String unitOfMeasure;
    public EFloorPlanConversionStatus conversionStatus;
    public FloorPlanConversionHistory floorPlanConversionHistory;
    public List<String> conversionInformation = new ArrayList<>();
    public List<String> information = new ArrayList<>();
    public List<String> warnings = new ArrayList<>();
    public List<String> errors = new ArrayList<>();
    public List<String> diagnostics = new ArrayList<>();

    @Override
    @BsonIgnore
    @JsonIgnore
    public StagingFloorPlanRef getRef() {
        StagingFloorPlanRef ref = new StagingFloorPlanRef();
        ref.id = getId();
        if (floorPlanToConvert != null && floorPlanToConvert.fileRef != null) {
            ref.fileManagerId = floorPlanToConvert.fileRef.fileId;
            ref.uploadDateTime = floorPlanToConvert.fileRef.uploadDateTime;
            ref.uploadedByName = floorPlanToConvert.fileRef.uploadedByName;
            ref.uploadedFileName = floorPlanToConvert.fileRef.uploadedFileName;
        }

        return ref;
    }
}
