package logicole.servers.finance.dao;

import com.mongodb.BasicDBObject;
import logicole.common.datamodels.finance.EFundingNodeUsage;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.finance.business.balance.ProcessingBalanceFactory;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Dependent
public class FundingNodeDao extends BaseFinanceDao<FundingNode> {

    private static final String CHILDREN_ID = "children.id";
    private static final String COLLECTION_NAME = "FundingNode";
    private static final String FISCAL_YEAR = "fiscalYear";
    private static final String FUND_SOURCE_ID = "fundingSourceRefs.id";
    private static final String CHILDREN_ORG_ID = "children.authorizedOrgs.nodeRef.id";
    private static final String EXPIRED_DATE = "expiredDate";
    private static final String RETIRED_DATE = "retiredDate";

    @Inject
    ProcessingBalanceFactory processingBalanceFactory;

    public FundingNodeDao() {
        super(FundingNode.class, COLLECTION_NAME, FundingNodeRef.class);
    }

    public List<String> getFiscalYearsByOrgId(List<String> fundingSourceIds) {
        Query<FundingNode> query = getQuery();
        query.field("fundingSourceRefs.id").hasAnyOf(fundingSourceIds);
        return query.distinct(FISCAL_YEAR, new BasicDBObject());
    }

    public FundingNode getFundingNodeById(String id) {
        FundingNode fundingNode = null;
        if (ObjectId.isValid(id)) {
            fundingNode = findById(id);
        }

        FundingNode retVal;
        if (fundingNode == null) {
            Query<FundingNode> query = getQuery();
            query.and(query.criteria(CHILDREN_ID).exists(),
                    query.criteria(CHILDREN_ID).equal(id));

            retVal = query.get();
        } else {
            retVal = fundingNode;
        }

        return retVal;
    }

    public List<FundingNodeChild> getFundingNodeChildren(String id) {
        var fundingNode = findById(id);

        List<FundingNodeChild> retVal = new ArrayList<>();
        if (fundingNode != null && fundingNode.children != null) {
            retVal = fundingNode.children;
        }

        return retVal;
    }

    public FundingNode getFundingNodes(String id) {

        Query<FundingNode> query = getQuery();
        query.or(
                query.and(query.criteria(CHILDREN_ID).exists(),
                        query.criteria(CHILDREN_ID).equal(id)),
                query.and(query.criteria("children.children.id").exists(),
                        query.criteria("children.children.id").equal(id)),
                query.and(query.criteria("children.children.children.id").exists(),
                        query.criteria("children.children.children.id").equal(id))
        );

        List<FundingNode> fddos = query.asList();

        FundingNode retVal = null;
        if (fddos != null && !fddos.isEmpty()) {
            retVal = fddos.get(0);
        }
        return retVal;
    }

    public List<FundingNode> getFundingNodes(List<String> ids) {
        Query<FundingNode> query = getQuery();
        query.criteria(CHILDREN_ID).hasAnyOf(ids);

        return query.asList();
    }

    public List<FundingNode> getFundingNodesWithFundingSourceId(String id) {
        Query<FundingNode> query = getQuery();
        query.field(FUND_SOURCE_ID).equal(id);

        return query.asList();
    }

    public List<FundingNode> findByFundingSource(List<String> fundingSourceIds) {
        Query<FundingNode> query = getQuery();
        query.field(FUND_SOURCE_ID).hasAnyOf(fundingSourceIds);

        return query.asList();
    }

    public List<FundingNode> findByFundingSourceFiscalYear(String nodeId, String fiscalYear) {
        Query<FundingNode> query = getQuery();
        query.or(
                query.criteria("children.authorizedOrgs.nodeRef.ancestry").contains(nodeId),
                query.criteria("fundingSourceRefs.owningOrg.ancestry").contains(nodeId)
        );
        query.or(
                query.criteria(FISCAL_YEAR).equal(fiscalYear),
                query.criteria(FISCAL_YEAR).equal("")
        );
        return query.asList();
    }

    public List<FundingNode> getDefaultFundingNode(String organizationNodeId) {

        Query<FundingNode> query = getQuery();
        query.field(CHILDREN_ORG_ID).equal(organizationNodeId);
        query.field("children.isDefault").equal(true);

        return query.asList();
    }

    public List<FundingNode> findByAuthorizedOrgId(String orgId) {
        Query<FundingNode> query = getQuery();
        query.field("children.authorizedOrgs.nodeRef.orgId").equal(orgId);

        return query.asList();
    }

    public List<FundingNode> findProjectCentersByOrgId(String orgId) {
        Query<FundingNode> query = getQuery();
        query.field("fundingSourceRefs.owningOrg.id").equal(orgId);
        return query.asList();
    }

    public FundingNode updateFundingNodeChildStatus(ObjectId nodeid, String childId, EFundingStatus status) {
        Date now = new Date();
        Query<FundingNode> query = getQuery();
        query.field("_id").equal(nodeid);
        query.field("children.$.id").equal(childId);

        UpdateOperations<FundingNode> ops = getDatabaseOperation();
        switch (status) {
            case RETIRED:
                ops.set("children.$.retiredDate", now);
                break;
            case EXPIRED:
                ops.set("children.$.expiredDate", now);
                break;
            default:
                break;
        }

        return findOneAndUpdate(query, ops);
    }

    public FundingNode updateFundingNodeStatus(ObjectId nodeid, EFundingStatus status, boolean hasChildren) {
        Date now = new Date();
        Query<FundingNode> query = getQuery();
        query.field("_id").equal(nodeid);

        UpdateOperations<FundingNode> ops = getDatabaseOperation();
        switch (status) {
            case RETIRED:
                ops.set(RETIRED_DATE, now);
                if (hasChildren) {
                    ops.set("children.$[].retiredDate", now);
                }
                break;
            case EXPIRED:
                ops.set(EXPIRED_DATE, now);
                if (hasChildren) {
                    ops.set("children.$[].expiredDate", now);
                }
                break;
            default:
                break;
        }

        FundingNode updated = findOneAndUpdate(query, ops);
        if (updated == null) {
            throw new ApplicationException("The Update didn't find the data on the database");
        }
        return updated;
    }

    public FundingNode checkParentCategory(String id, String financialSystemId, String commodityType) {
        var fundingNode = findById(id);
        FundingNode retVal = null;
        if (fundingNode != null) {
            Query<FundingNode> query = getQuery();
            query.and(query.criteria("categories.name").equal(commodityType),
                    query.criteria("fundingSourceRefs.financialSystemRef.id").equal(financialSystemId));

            List<FundingNode> fundingNodeList = query.asList();
            if (!fundingNodeList.isEmpty()) {
                retVal = fundingNodeList.get(0);
            }
        }
        return retVal;
    }

    public List<FundingNode> getFundingNodesByBuyer(String id) {
        Query<FundingNode> query = getQuery();
        query.field(CHILDREN_ORG_ID).equal(id);
        addActiveCriteria(query);
        return query.asList();
    }

    public List<FundingNode> getFundingNodesByBuyerAndCommodity(String id, String financialSystemId, CommodityCodeRef commodityCodeRef) {
        Query<FundingNode> query = getQuery();
        query.field(CHILDREN_ORG_ID).equal(id);
        // TODO: Tech Debt Ticket, remove constraints and update FundingNode children with correct usage
        List<Constraint> constraints = new ArrayList<>();
        for (String usageType : commodityCodeRef.usageType) {
            constraints.add(query.field("children.usage").regexMatchIgnoreCase(usageType));
        }
        query.or(constraints);
        query.field("children.fundingSourceRef.financialSystemRef.id").equal(financialSystemId);
        addActiveCriteria(query);
        return query.asList();
    }

    public List<String> getfundingSourceIds(String currentOrgId,String fiscalYear) {
        Query<FundingNode> query = getQuery();
        query.field("children.authorizedOrgs.nodeRef.ancestry").contains(currentOrgId);
        query.field(FISCAL_YEAR).equal(fiscalYear);
        return query.distinct(FUND_SOURCE_ID, query.getFilter(), String.class);
    }

    public List<FundingNode> getFundingNodesWithMemorandumSource(String organizationNodeId) {
        Query<FundingNode> query = getQuery();
        query.field(CHILDREN_ORG_ID).equal(organizationNodeId);
        query.field("fundingSourceRefs.subType").equal(EFundingSourceSubType.MEMORANDUM.toString());

        addActiveCriteria(query);

        return query.asList();
    }

    public List<FundingNode> getFundingNodesByOrgAndCostCenter(String orgId, String cosCenter, List<String> fundingSourceIds) {
        Query<FundingNode> query = getQuery();
        query.field("fundingSourceRefs.owningOrg.id").equal(orgId);
        query.or(
            query.field("fundingSourceRefs.sloa.costCenter").doesNotExist(),
            query.or(
                query.field("fundingSourceRefs.sloa.costCenter").equal(cosCenter),
                query.field("fundingSourceRefs.id").in(fundingSourceIds)
            )
        );
        return query.asList();
    }

    public FundingNode update(FundingNode fundingNode) {
        processingBalanceFactory.calculateAvailableBalanceRecursive(fundingNode);
        return super.update(fundingNode);
    }

    public FundingNode insert(FundingNode fundingNode) {
        processingBalanceFactory.calculateAvailableBalanceRecursive(fundingNode);
        return super.insert(fundingNode);
    }

    public List<FundingNode> getAssemblageDataByOrganization(String organizationId, boolean isLog) {
        Query<FundingNode> query = getQuery();
        query.field(CHILDREN_ORG_ID).equal(organizationId);
        query.field("children.usage").equal(EFundingNodeUsage.ASSEMBLAGE.displayText);
        if (isLog) {
            query.field("fundingSourceRefs.subType").equal(EFundingSourceSubType.ASSEMBLAGE_ADMINISTRATIVE.name());
        }

        addActiveCriteria(query);

        return query.asList();
    }

    public long safeUpdate(FundingNode entity) {
        Query<FundingNode> query = getQuery();
        query.field("_id").equal(entity.getObjectId());
        if (entity._metadata == null) {
            query.field("_metadata").doesNotExist();
        } else {
            query.or(
                    query.field("_metadata.modifiedMillis").doesNotExist(),
                    query.field("_metadata.modifiedMillis").equal(entity._metadata.modifiedMillis)
                    );
        }

        return updateOne(query.getFilter(), entity);
    }

    public void updateOrganizationRefs(OrganizationRef organizatinRef) {
        updateRefs("managedByNodeRef", organizatinRef);
    }

    public void updateFundingSourceRefs(FundingSourceRef fundingSourceRef) {
        updateArrayRefs("fundingSourceRefs", fundingSourceRef);
    }

    public List<FundingNode> findByAuthorizedOrgOrganizationRef(String organizationId) {
        Query<FundingNode> query = getQuery();
        query.field(CHILDREN_ORG_ID).equal(organizationId);
        return query.asList();
    }

    public void updateChildFundingSourceRefs(ObjectId id, List<String> childIds, FundingSourceRef fundingSourceRef) {
        Query<FundingNode> query = getQuery();
        query.field("_id").equal(id);
        query.field(CHILDREN_ID).hasAnyOf(childIds);

        UpdateOperations<FundingNode> ops = getDatabaseOperation();
        ops.set("children.$.fundingSourceRef", fundingSourceRef);
        update(query, ops);
    }
}
