package logicole.common.datamodels.realproperty;

import java.util.Objects;

import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.FundingNodeRef;

public class RealPropertyFundingNodeSummary {
    public String id;
    public String name;
    public String description;
    public EFundingStatus status;

    public RealPropertyFundingNodeSummary() {}
    public RealPropertyFundingNodeSummary(FundingNodeRef src) {
    	this.id = src.id;
    	this.name = src.name;
    	this.description = src.description;
    }
    public RealPropertyFundingNodeSummary(FundingNodeRef src, EFundingStatus status) {
        this.id = src.id;
        this.name = src.name;
        this.description = src.description;
        this.status = status;
    }
  
    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (!(o instanceof RealPropertyFundingNodeSummary)) return false;

        RealPropertyFundingNodeSummary fundingNode = (RealPropertyFundingNodeSummary) o;
        return Objects.equals(fundingNode.id, this.id);
    }

    @Override
    public int hashCode(){
        return Objects.hash(id);
    }

}
