package logicole.common.datamodels.finance.purchasecard;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.datamodels.workflow.IWorkflowItem;
import logicole.common.datamodels.workflow.WorkflowState;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseCard extends PersistedEntity implements IWorkflowItem, IReferencedData {
    // Purchase Card Name
    public String name;
    // Profile Name
    public UserProfileRef userProfileRef;
    public String defaultContractId;
    public Date expirationDate;
    public MonetaryValue monthlyLimit = new MonetaryValue();
    public MonetaryValue orderLimit = new MonetaryValue();
    public String bankName;
    public UserProfileRef deletedBy;
    public UserProfileRef approvingOfficial;
    public MonetaryValue availableBalance = new MonetaryValue();
    public EPurchaseCardType type;
    public EPurchaseCardSubType subType;
    // TODO: correct names to include pt
    public EFundingSourceSubType fundingSourceType;
    public OrganizationRef managedByOrganizationRef;
    public FundingNodeRef fundingNodeRef;
    public FundingSourceRef fundingSourceRef;
    // Is this the Primary Card
    public boolean isPrimary;
    public int statementBeginDay;
    public int statementEndDay;
    public boolean isDelinquent;
    public boolean isActive;
    // Last 5 digits of the purchase card number
    public String reconcileInd;
    // What we send to GFEBS - Payment Card name
    public String externalName;
    public WorkflowState workflowState;
    // Used for lookups in transactions
    public String alias;
    // TODO: Place-holder for now.  This will be a Hash Encrypted
    public String cardNumber;

    // TODO: Need to confirm cardNumber & confirmCardNumber are equal.
    public String confirmCardNumber;
    // If 3, then card needs to be re-validated
    public int cardValidationAttempts;
    // If 3, then card needs to be re-validated
    public int cardVerificationAttempts;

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
    public PurchaseCardRef getRef() {
        PurchaseCardRef ref = new PurchaseCardRef();
        ref.id = getId();
        ref.userProfileRef = userProfileRef;
        ref.name = name;
        ref.isPrimary = isPrimary;
        return ref;
    }
}
