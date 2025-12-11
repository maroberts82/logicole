package logicole.common.datamodels.order.buyer;

import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.order.cart.AdviceCodeRef;
import logicole.common.datamodels.order.cart.DemandCodeRef;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.ArrayList;
import java.util.List;

public class BuyerDTO {
    public String id;
    public String name;
    public String description;
    public boolean isAutoReceipts;
    public boolean isVerifyOrders;
    public boolean isIssueIndicator;
    public boolean isRetired;
    public String drugEnforcementData;
    public String acceptedDocumentType;
    public Float maxOrderLimit;
    public boolean isCostCenterRequired;
    public String costCenter;
//    public Boolean _isDeleted;
    public String level;
    public String hierarchy;
    public OrganizationRef organizationRef = new OrganizationRef();
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    public List<Address> Address = new ArrayList<>();
    public List<Contact> Contact = new ArrayList<>();
    public AdviceCodeRef adviceCodeRef;
    public DemandCodeRef demandCodeRef;

    public BuyerDTO() {}
    public BuyerDTO(Buyer buyer) {
        this.id = buyer.getId();
        this.name = buyer.name;
        this.description = buyer.description;
        this.isAutoReceipts = buyer.isAutoReceipts;
        this.isVerifyOrders = buyer.isVerifyOrders;
        this.isIssueIndicator = buyer.isIssueIndicator;
        this.isRetired = buyer.isRetired;
        this.drugEnforcementData = buyer.drugEnforcementData;
        this.acceptedDocumentType = buyer.acceptedDocumentType;
        this.maxOrderLimit = buyer.maxOrderLimit;
        this.organizationRef = buyer.nodeRef;
        this.managedByNodeRef = buyer.managedByNodeRef;
        this.Address = buyer.Address;
        this.Contact = buyer.Contact;
        this.costCenter = buyer.costCenter;
        this.isCostCenterRequired = false;
        this.adviceCodeRef = buyer.adviceCodeRef;
        this.demandCodeRef = buyer.demandCodeRef;
    }

}
