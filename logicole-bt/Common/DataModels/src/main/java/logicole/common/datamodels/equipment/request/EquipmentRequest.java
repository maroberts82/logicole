package logicole.common.datamodels.equipment.request;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessingRef;
import logicole.common.datamodels.product.SiteCatalogRecord;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentRequest extends PersistedEntity implements IReferencedData<EquipmentRequestRef> {
    public boolean itemIdProvided;
    public String updatedBy;
    @LcJsonFormatDate
    public Date updatedDate;
    public Float totalOtherCost;
    public Float totalRequisitionCost;
    public List<Attachment> attachments = new ArrayList<>();
    public SiteCatalogRecord catalogItem = new SiteCatalogRecord();
    public RequestInformation requestInformation = new RequestInformation();
    public FacilityInformation facilityInformation = new FacilityInformation();
    public SafetyInformation safetyInformation = new SafetyInformation();
    public MaintenanceInformation maintenanceInformation = new MaintenanceInformation();
    public TechnologyInformation technologyInformation = new TechnologyInformation();
    public AcquisitionInformation acquisitionInformation = new AcquisitionInformation();
    public List<Note> notes = new ArrayList<>();
    public String notificationStatus;
    public WorkflowProcessingRef workflowProcessingRef = new WorkflowProcessingRef();


    @Override
    @BsonIgnore
    @JsonIgnore
    public EquipmentRequestRef getRef() {
        EquipmentRequestRef ref = new EquipmentRequestRef();
        ref.id = getId();

        if (this.requestInformation != null){
            ref.requestTitle = requestInformation.requestTitle;
            ref.requestNumber = requestInformation.requestNumber;

            if (this.requestInformation.submitter != null){
                ref.submitterId = this.requestInformation.submitter.userId;
                ref.submittingNodeRef = this.requestInformation.submitter.nodeRef;
            }
        }

        ref.workflowProcessingRef = this.workflowProcessingRef;

        return ref;
    }
}
