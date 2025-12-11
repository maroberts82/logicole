package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.datamodels.workflow.IWorkflowItem;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthoritativeAssemblage extends PersistedEntity implements IReferencedData, IWorkflowItem {

    public Integer externalReferenceNumber;
    public String description;
    public String authoritativeAssemblageDescription;
    public String identifier;
    public String increment;
    public String type;
    public String buildControlNumber;
    public String stockNumber;
    public String subAssemblage;
    public String status;
    public String source;
    public AuthoritativeSourceRef authoritativeSourceRef;
    public OrganizationRef managedByNodeRef;
    @LcJsonFormatDate
    public Date publishedDate;
    @LcJsonFormatDate
    public Date updateDate;
    public String associatedOrganization;
    public WorkflowState workflowState;
    public String rejectComments;
    public String createdBy;
    public String allowanceStandardManager;
    public String productSupportManager;
    public String unitTypeCode;
    public OrganizationRef pilotUnitOrganizationRef;
    public OrganizationRef subjectMatterExpertRef;
    public String levelOfCare;
    public String manpowerAndEquipmentForcePackaging;
    public String responsibleAgency;
    public String capability;
    public String roleOfCare;
    public String assemblageType;
    public String packType;
    public Double logisticianWorkHours;
    public Double maintenanceWorkHours;
    public Double storageReq;
    public Double noOfPallets;
    public Double cube;
    public Double weight;
    public String guidanceURL;
    public String updatedBy;

    @Override
    public WorkflowState getWorkflowState() {
        return workflowState;
    }

    @Override
    public void setWorkflowState(WorkflowState workflowState) {
        this.workflowState = workflowState;
    }


    @Override
    @JsonIgnore
    @BsonIgnore
    public AuthoritativeAssemblageRef getRef() {
        return new AuthoritativeAssemblageRef(getId());
    }
}
