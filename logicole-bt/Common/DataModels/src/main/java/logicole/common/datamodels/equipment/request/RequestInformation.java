package logicole.common.datamodels.equipment.request;

import logicole.common.datamodels.organization.Organization;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RequestInformation {

    public String criticalCode;
    public Submitter submitter = new Submitter();
    public Customer customer;
    public String description;
    // equipment field is only for Primary Product. Secondary products are stored in 'products' field
    public RequestedEquipment equipment = new RequestedEquipment();
    public List<ExtraItem> extraItems = new ArrayList<>();
    public String missionImpact;
    public String missionImpactDoc;
    // products array is currently only used for secondary products. Primary Product is stored in the 'equipment' field
    // when dmlss sync is decommissioned, move Primary Product into this array and remove 'equipment' field
    public List<RequestedEquipment> products = new ArrayList<>();
    public Integer quantityRequested;
    public List<ReplacementItem> replacedItems = new ArrayList<>();
    @LcJsonFormatDate
    public Date requestedDeliveryDate;
    public String requestedDeliveryDateReason;
    public Person requestor = new Person();
    public String requestedItemId;
    public String requestNumber;
    public String requestTitle;
    public EquipmentRequestReason requestReason;
    public EquipmentRequestType requestType;
    public List<SuggestedSource> suggestedSources = new ArrayList<>();
    // TODO: Move into a Cost Summary model, GUI Model too
    public Float totalCompAccSupplies;
    public Float totalIncludedTrainingCost;
    public Float totalTDYCost;
    public List<TrainingItem> training = new ArrayList<>();
    public List<EquipmentRequirement> equipmentRequirements = new ArrayList<>();
    public CatalogItem catalogItem = new CatalogItem();  // ?
}
