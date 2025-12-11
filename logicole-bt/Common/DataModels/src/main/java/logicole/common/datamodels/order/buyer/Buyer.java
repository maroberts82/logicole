package logicole.common.datamodels.order.buyer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.order.cart.AdviceCodeRef;
import logicole.common.datamodels.order.cart.DemandCodeRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Buyer extends PersistedEntity implements IReferencedData {
    public String name;
    public String description;
    public boolean isAutoReceipts;
    public boolean isVerifyOrders;
    public boolean isIssueIndicator;
    public boolean isRetired;
    public String drugEnforcementData;
    public String acceptedDocumentType;
    public Float maxOrderLimit;

    public OrganizationRef nodeRef = new OrganizationRef();
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    public List<Address> Address = new ArrayList<>();
    public List<Contact> Contact = new ArrayList<>();
    public String costCenter;
    public AdviceCodeRef adviceCodeRef;
    public DemandCodeRef demandCodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public BuyerRef getRef() {
        BuyerRef ref = new BuyerRef();
        ref.id = getId();
        ref.name = name;
        ref.currentNodeRef = nodeRef;
        ref.managedByNodeRef = managedByNodeRef;
        return ref;
    }
}
