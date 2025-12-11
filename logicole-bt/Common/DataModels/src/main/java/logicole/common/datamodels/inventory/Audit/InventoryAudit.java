package logicole.common.datamodels.inventory.Audit;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.inventory.StorageLocationRef;
import logicole.common.datamodels.inventory.InventorySystemRef;
import logicole.common.datamodels.ref.*;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryAudit extends PersistedEntity implements IReferencedData {
    public InventorySystemRef inventorySystemRef;
    public String controlNumber;
    public Boolean createdFromIssueException = false;
    public Boolean isOfficial = false;
    public AuditTypeRef auditTypeRef;
    public Integer samplePercentage;
    public Date scheduledStartDate;
    public Date startDate;
    public String countMethod;
    public Contact supervisorPoc;
    public Contact researchSupervisorPoc;
    public Date scheduledEndDate;
    public Date endDate;
    public Integer accuracyPercentage;
    public MonetaryValue valueGained;
    public MonetaryValue valueLost;
    public Boolean auditPassed = false;             // Passed or failed...
    public Boolean isCanceled = false;
    public String cancelledReason;
    public String cancelledBy;
    public AuditStatusRef auditStatusRef;
    public List<Contact> notificationContacts = new ArrayList<>();
    public List<StorageLocationRef> location = new ArrayList<>();
    public String createdBy;
    public Date createdDate;
    public Boolean isActive = true;
    public Date cancelledDate;
    public MonetaryValue netValueChanged;

    //notes: InvNote[];

    @Override
    @JsonIgnore
    @BsonIgnore
    public InventoryAuditRef getRef() {
        InventoryAuditRef ref = new InventoryAuditRef();
        ref.id = getId();
        ref.name = controlNumber;
        return ref;
    }

}
