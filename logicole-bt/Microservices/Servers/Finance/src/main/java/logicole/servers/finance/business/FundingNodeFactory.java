package logicole.servers.finance.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.AuthorizedOrg;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeConfigChild;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.response.Balances;
import logicole.servers.finance.business.utils.FundingNodeUtils;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;

@ApplicationScoped
public class FundingNodeFactory {
    @Inject
    FundingNodeUtils fundingNodeUtils;

    public AuthorizedOrg cloneOrg(AuthorizedOrg org) {
        AuthorizedOrg newOrg = new AuthorizedOrg();
        newOrg.isDefault = org.isDefault;
        newOrg.nodeRef = org.nodeRef;

        return newOrg;
    }
    public FundingNode rolloverNode(FundingNode oldNode, FundingSource fundingSource, FundingNodeConfigChild childConfig) {
        FundingNode newNode = new FundingNode();

        newNode.name = fundingNodeUtils.getParentName(childConfig, fundingSource);
        newNode.description = fundingNodeUtils.getParentDesciption(childConfig, fundingSource);
        newNode.balances = new Balances();
        newNode.target = MonetaryValue.ZERO;
        newNode.fundingNodeType = oldNode.fundingNodeType;
        newNode.fundingSourceRefs = new ArrayList<>();
        newNode.fundingSourceRefs.add(fundingSource.getRef());
        newNode.fiscalYear = fundingSource.startFiscalYear;
        newNode.closedDate = fundingSource.closedDate;
        newNode.expiredDate = fundingSource.expiredDate;
        newNode.usage = oldNode.usage;

        return newNode;
    }

    public FundingNodeChild rolloverChildNode(FundingNodeChild oldNode, FundingSource fundingSource, FundingNodeConfigChild childConfig) {
        FundingNodeChild newNode = new FundingNodeChild();
        newNode.id = (new ObjectId()).toString();
        oldNode.fiscalYear = fundingSource.endFiscalYear;

        //TODO - will need to alter this for Assemblage
        newNode.name = fundingNodeUtils.getChildName(oldNode, fundingSource, null, childConfig.children.get(0));
        newNode.description = fundingNodeUtils.getFundingChildDescription(oldNode.fundingSourceRef.owningOrg,
                fundingSource, childConfig.children.get(0));
        newNode.balances = new Balances();
        newNode.target = MonetaryValue.ZERO;
        newNode.fundingNodeType = oldNode.fundingNodeType;
        newNode.fundingSourceSubType = oldNode.fundingSourceSubType;
        newNode.fundingSourceRef = fundingSource.getRef();
        newNode.fiscalYear = fundingSource.startFiscalYear;
        newNode.closedDate = fundingSource.closedDate;
        newNode.expiredDate = fundingSource.expiredDate;
        newNode.usage = oldNode.usage;

        for (AuthorizedOrg org: oldNode.authorizedOrgs) {
            AuthorizedOrg newAuth = cloneOrg(org);
            newNode.authorizedOrgs.add(newAuth);
        }

        return newNode;
    }
}
