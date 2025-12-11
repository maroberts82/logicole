package logicole.servers.finance.business.rollover;

import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingNodeConfigChild;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceWrapper;
import logicole.common.general.logging.ILogger;
import logicole.servers.finance.business.FundingNodeFactory;
import logicole.servers.finance.business.FundingNodeManager;
import logicole.servers.finance.business.FundingSourceFactory;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import logicole.servers.finance.business.utils.FundingSourceUtils;
import logicole.servers.finance.dao.FundingNodeDao;
import logicole.servers.finance.dao.FundingSourceDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class RolloverProcessor {

    @Inject
    private FundingNodeManager fundingNodeManager;
    @Inject
    private FundingSourceDao fundingSourceDao;
    @Inject
    private FundingNodeDao fundingNodeDao;
    @Inject
    private FundingSourceFactory fundingSourceFactory;
    @Inject
    private FundingSourceUtils fundingSourceUtils;
    @Inject
    private FundingNodeFactory fundingNodeFactory;
    @Inject
    private ILogger logger;
    @Inject
    FinanceCommonUtil financeCommonUtil;

    public void rollover(FundingSource fundingSource) {

        logger.info("rolling over funding source - " + fundingSource.getId());
        String startFiscalYear = financeCommonUtil.getCurrentFiscalYear();
        FundingSource newFundingSource = fundingSourceFactory.createFundingSource(fundingSource, startFiscalYear, false);
        newFundingSource.rolloverFromId = fundingSource.getId();

        List<FundingSource> duplicates = fundingSourceUtils.checkIsDuplicate(newFundingSource);

        if (duplicates.isEmpty()) {
            newFundingSource = fundingSourceDao.insert(newFundingSource);

            fundingSource.rolloverToId = newFundingSource.getId();
            fundingSourceDao.updateRolloverToId(fundingSource.getId(), newFundingSource.getId());

            List<FundingNode> oldParentNodes = fundingNodeManager.getFundingNodesWithFundingSourceId(fundingSource.getId());

            List<FundingNode> newNodes = rollover(oldParentNodes, newFundingSource);

            for (FundingNode node : newNodes) {
                fundingNodeDao.insert(node);
            }
        }

    }

    List<FundingNode> rollover(List<FundingNode> oldParentNodes, FundingSource newFundingSource) {
        List<FundingNode> newNodes = new ArrayList<>();

        for (FundingNode oldParentNode: oldParentNodes) {
            logger.info("rolling over funding node - " + oldParentNode.getId());
            FundingNodeConfig fundingNodeConfig = financeCommonUtil.getFundingNodeConfig(newFundingSource);
            FundingNodeConfigChild childConfig = fundingNodeConfig.children.get(0);

            FundingNode newParent = fundingNodeFactory.rolloverNode(oldParentNode, newFundingSource, childConfig);
            newParent.children.addAll(rolloverFundingNodeChildren(oldParentNode, newFundingSource, childConfig));
            newNodes.add(newParent);
        }
        return newNodes;
    }

    List<FundingNodeChild> rolloverFundingNodeChildren(FundingNode parent, FundingSource newFundingSource, FundingNodeConfigChild childConfig) {

        List<FundingNodeChild> children = new ArrayList<>();

        for (FundingNodeChild childNode: parent.children) {
            logger.info("rolling over funding node child - " + childNode.id);
            FundingNodeChild newChild = fundingNodeFactory.rolloverChildNode(childNode, newFundingSource, childConfig);
            children.add(newChild);
        }
        return children;
    }
}
