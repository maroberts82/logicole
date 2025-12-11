package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Assemblage extends PersistedEntity implements IReferencedData {
    public String legacyDbId;
    public Integer externalReferenceNumber;
    public String description;
    public String identifier;
    public String increment;
    public String type;
    public String buildControlNumber;
    public String stockNumber;
    public String subAssemblage;
    public AuthoritativeAssemblageRef authoritativeAssemblageRef;
    public OrganizationRef managedByNodeRef;
    public OrganizationRef customerNodeRef;
    public String instance;
    public String operationalStatus;
    public EquipmentReportingCodeRef equipmentReportingCodeRef;
    public String scope;
    public String customer;
    public String managed;
    public FundingNodeRef expenseCenter;
    public AssemblageFinanceData financeData;
    public String projectCode;
    public String transOrgId;
    public String reportToJmar;
    public String numberRequired;
    public String warehouseLocation;
    @LcJsonFormatDate
    public Date publishedDate;
    @LcJsonFormatDate
    public Date updateDate;
    public AssociatedOrganizationRef associatedOrganizationRef;
    public String updatedBy;
    public boolean outOfDateFlag;
    public String allowanceStandardManager;
    public String unitTypeCode;
    public OrganizationRef pilotUnitOrganizationRef;
    public String levelOfCare;
    public String manpowerAndEquipmentForcePackaging;
    public List<ChangeLog> changeLog = new ArrayList<>();
    public Inventory inventory;
    public AssemblageOutShipment assemblageOutShipment;

    @Override
    @JsonIgnore
    @BsonIgnore
    public AssemblageRef getRef() {
        AssemblageRef ref = new AssemblageRef();
        ref.id = getId();
        ref.identifier = identifier;
        ref.increment = increment;
        ref.instance = instance;
        ref.subAssemblage = subAssemblage;
        ref.externalReferenceNumber = externalReferenceNumber;
        ref.buildControlNumber = buildControlNumber;
        ref.description = description;
        ref.associatedOrganizationRef = associatedOrganizationRef;
        ref.managedByNodeRef = managedByNodeRef;
        ref.customerNodeRef = customerNodeRef;
        return ref;
    }
}
