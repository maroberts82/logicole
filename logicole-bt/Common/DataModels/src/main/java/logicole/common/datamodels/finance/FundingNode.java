package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundingNode extends PersistedEntity implements IReferencedData, IDynamicStatus {
    public String name;
    public String description;
    public MonetaryValue target = new MonetaryValue();
    public String targetLevel;
    public String fiscalYear;
    public String fundingNodeType;

    public String migrationKey;
    @BsonIgnore
    public EFundingStatus status;

    public Boolean isDefault = false;
    public List<FundingSourceRef> fundingSourceRefs = new ArrayList<>();
    public List<FundingNodeChild> children = new ArrayList<>();
    public List<AuthorizedOrg> authorizedOrgs = new ArrayList<>();
    public List<FundingCategory> categories = new ArrayList<>();
    public OrganizationRef managedByNodeRef = new OrganizationRef();
    public Balances balances = new Balances();
    @LcJsonFormatDate
    public Date closedDate;
    @LcJsonFormatDate
    public Date expiredDate;
    @LcJsonFormatDate
    public Date retiredDate;
    public List<String> usage = new ArrayList<>();
    public Boolean isEditable;

    public FundingNode() {}
    public FundingNode(FundingNode src) {
        this.setId(src.getId());
        this.name = src.name;
        this.description = src.description;
        this.target = src.target;
        this.targetLevel = src.targetLevel;
        this.fiscalYear = src.fiscalYear;
        this.fundingNodeType = src.fundingNodeType;
        this.status = src.status;
        this.isDefault = src.isDefault;
        this.fundingSourceRefs = new ArrayList<>(src.fundingSourceRefs);
        if (src.children != null) {
            this.children = new ArrayList<>(src.children);
        }
        this.authorizedOrgs = new ArrayList<>(src.authorizedOrgs);
        this.categories = new ArrayList<>(src.categories);
        this.migrationKey = src.migrationKey;
        this.managedByNodeRef = src.managedByNodeRef;
        this.balances = src.balances;
        if (src.usage != null) {
            this.usage = new ArrayList<>(src.usage);
        }
        this.closedDate = src.closedDate;
        this.expiredDate = src.expiredDate;
        this.retiredDate = src.retiredDate;
    }

    @Override
    @JsonIgnore
    @BsonIgnore
    public FundingNodeRef getRef() {
        FundingNodeRef ref = new FundingNodeRef();
        ref.fundingSourceRefs = this.fundingSourceRefs;
        ref.id = getId();
        ref.name = name;
        ref.target = target;
        ref.description = description;
        ref.fiscalYear = fiscalYear;
        return ref;
    }

    @Override
    public Date getClosedDate() {
        return closedDate;
    }

    @Override
    public Date getExpiredDate() {
        return expiredDate;
    }

    @Override
    public Date getRetiredDate() {
        return retiredDate;
    }

    @Override
    public void setStatus(EFundingStatus status) {
        this.status = status;
    }

}
