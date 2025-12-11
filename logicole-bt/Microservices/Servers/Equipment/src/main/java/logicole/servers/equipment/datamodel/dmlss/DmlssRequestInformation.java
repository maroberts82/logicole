package logicole.servers.equipment.datamodel.dmlss;

import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.general.constants.DateAndTime;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DmlssRequestInformation implements Serializable {
    private static final long serialVersionUID = 1L;
    public String id;
    public String criticalCode;
    public String description;
    public String missionImpact;
    public String missionImpactDoc;
    public String requestedDeliveryDateReason;
    public String requestedItemId;
    public String requestNumber;
    public String requestTitle;
    public Integer quantityRequested;
    public Float totalCompAccSupplies;
    public Float totalIncludedTrainingCost;
    public Float totalTDYCost;

    public DmlssCatalogItem catalogItem = new DmlssCatalogItem();
    public DmlssCustomer customer = new DmlssCustomer();
    public DmlssRequestedEquipment equipment = new DmlssRequestedEquipment();
    public DmlssOrganization organization = new DmlssOrganization();
    public DmlssPerson requestor = new DmlssPerson();
    public DmlssEquipmentRequestReason requestReason = new DmlssEquipmentRequestReason();
    public DmlssEquipmentRequestType requestType = new DmlssEquipmentRequestType();
    public DmlssSubmitter submitter = new DmlssSubmitter();

    public List<DmlssEquipmentRequirement> equipmentRequirements = new ArrayList<>();
    public List<DmlssReplacementItem> replacedItems = new ArrayList<>();
    public List<DmlssSuggestedSource> suggestedSources = new ArrayList<>();
    public List<DmlssTrainingItem> training = new ArrayList<>();
    public List<DmlssExtraItem> extraItems = new ArrayList<>();

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.TECH_DATE_TIME_PATTERN)
    public Date requestedDeliveryDate;
}
