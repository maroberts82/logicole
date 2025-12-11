package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundingNodeChild implements IDynamicStatus {
    @BsonProperty
    public String id;
    public String name;
    public String description;
    public MonetaryValue target = new MonetaryValue();
    public String targetLevel;
    public String fiscalYear;
    public String fundingNodeType;
    public String fundingSourceSubType;
    @BsonIgnore
    public EFundingStatus status;
    public boolean isDefault = false;
    public FundingSourceRef fundingSourceRef;
    public List<FundingNodeChild> children = new ArrayList<>();
    public List<AuthorizedOrg> authorizedOrgs = new ArrayList<>();
    public List<FundingCategory> categories = new ArrayList<>();
    public Balances balances = new Balances();
    @LcJsonFormatDate
    public Date closedDate;
    @LcJsonFormatDate
    public Date expiredDate;
    @LcJsonFormatDate
    public Date retiredDate;
    public List<String> usage = new ArrayList<>();
    public Boolean isEditable;
    public String migrationKey;

    public FundingNodeChild() {}
    public FundingNodeChild(FundingNodeChild src) {
        this.id = src.id;
        this.name = src.name;
        this.description = src.description;
        this.target = src.target;
        this.targetLevel = src.targetLevel;
        this.fiscalYear = src.fiscalYear;
        this.fundingNodeType = src.fundingNodeType;
        this.fundingSourceSubType = src.fundingSourceSubType;
        this.status = src.status;
        this.isDefault = src.isDefault;
        this.fundingSourceRef = src.fundingSourceRef;
        this.children = new ArrayList<>(src.children);
        this.authorizedOrgs = new ArrayList<>(src.authorizedOrgs);
        this.categories = new ArrayList<>(src.categories);
        this.balances = src.balances;
        this.usage = new ArrayList<>(src.usage);
        this.closedDate = src.closedDate;
        this.expiredDate = src.expiredDate;
        this.retiredDate = src.retiredDate;
    }

    @JsonIgnore
    @BsonIgnore
    public FundingNodeRef getRef() {
        FundingNodeRef ref = new FundingNodeRef();
        ref.fundingSourceRefs = new ArrayList<>();
        ref.fundingSourceRefs.add(fundingSourceRef);
        ref.id = id;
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
