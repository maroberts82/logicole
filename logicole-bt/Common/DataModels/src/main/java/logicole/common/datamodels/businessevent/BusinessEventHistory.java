package logicole.common.datamodels.businessevent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.assemblage.AssemblageBusinessEvent;
import logicole.common.datamodels.asset.management.AssetBusinessEvent;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.finance.FinanceBusinessEvent;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.inventory.InventoryBusinessEvent;
import logicole.common.datamodels.inventory.InventoryRecordBusinessEvent;
import logicole.common.datamodels.order.order.OrderBusinessEvent;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.RPRequirementBusinessEvent;
import logicole.common.datamodels.realpropertyproject.project.RPProjectBusinessEvent;
import logicole.common.general.annotations.LcDmlssFormatDateTime;
import logicole.common.datamodels.receipt.ReceiptBusinessEvent;
import logicole.common.datamodels.workorder.WorkOrderBusinessEvent;
import logicole.common.datamodels.receipt.DueinBusinessEvent;
import logicole.common.datamodels.delivery.DueOutBusinessEvent;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BusinessEventHistory extends PersistedEntity {

    public EMicroservice microservice;
    @LcDmlssFormatDateTime
    public Date eventDate;
    public String referencObjectId;
    public String documentId;
    public EBusinessEventType businessEventType;
    public String fiscalYear;
    public String profileId;
    public String userName;
    public String reversalOfBusinessEventId;
    public ItemRef itemRef;
    public String customerItemIdentifier;
    public OrganizationRef managedByNodeRef;
    public FinanceBusinessEvent financeBusinessEvent;
    public OrderBusinessEvent orderBusinessEvent;
    public ReceiptBusinessEvent receiptBusinessEvent;
    public InventoryBusinessEvent inventoryBusinessEvent;
    public AssetBusinessEvent assetBusinessEvent;
    public InventoryRecordBusinessEvent inventoryRecordBusinessEvent;
    public RPRequirementBusinessEvent rpRequirementBusinessEvent;
    public RPProjectBusinessEvent rpProjectBusinessEvent;
    public DueinBusinessEvent dueinBusinessEvent;
    public WorkOrderBusinessEvent workOrderBusinessEvent;
    public DueOutBusinessEvent dueOutBusinessEvent;

    public AssemblageBusinessEvent assemblageBusinessEvent;

    public BusinessEventHistory() {}

    public BusinessEventHistory(String profileId, String userName, OrganizationRef managedByNodeRef) {
        this.eventDate = new Date();
        this.profileId = profileId;
        this.userName = userName;
        this.managedByNodeRef = managedByNodeRef;
    }

}


