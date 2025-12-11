package logicole.servers.finance.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

@Dependent
public class PurchaseCardDao extends BaseFinanceDao<PurchaseCard> {
    private static final String COLLECTION_NAME = "PurchaseCard";
    private static final String USER_PROFILE_ID = "userProfileRef.id";
    private static final String FUNDING_SOURCE_OWNING_ORG_ID = "fundingSource.owningOrg.id";

    public PurchaseCardDao() {
        super(PurchaseCard.class, COLLECTION_NAME, PurchaseCardRef.class);
    }

    public List<PurchaseCard> getPurchaseCardsByRef(UserProfileRef userProfileRef) {
        Query<PurchaseCard> query = getQuery();
        query.field(USER_PROFILE_ID).equal(userProfileRef.id);
        return query.asList();
    }

    public List<PurchaseCard> getPurchaseCardsBySearchText(String searchText, String id) {
        Query<PurchaseCard> query = this.getQuery();
        if (null != searchText) {
            Pattern regexp = Pattern.compile(searchText, Pattern.CASE_INSENSITIVE | Pattern.LITERAL);
            query.or(
               query.field(USER_PROFILE_ID).equal(id),
               query.field(FUNDING_SOURCE_OWNING_ORG_ID).equal(id)
            );
            query.or(
                    query.field("userProfileRef.fullName").regexMatchIgnoreCase(regexp.pattern()),
                    query.field("bankName").regexMatchIgnoreCase(regexp.pattern()),
                    query.field("defaultContractId").regexMatchIgnoreCase(regexp.pattern()),
                    query.field("externalName").regexMatchIgnoreCase(regexp.pattern()),
                    query.field("name").regexMatchIgnoreCase(regexp.pattern()),
                    query.field("type").regexMatchIgnoreCase(regexp.pattern()),
                    query.field(FUNDING_SOURCE_OWNING_ORG_ID).regexMatchIgnoreCase(regexp.pattern()),
                    query.field("fundingSource.owningOrg.name").regexMatchIgnoreCase(regexp.pattern()));
        }
        return query.asList();
    }

    public List<PurchaseCard> getPurchaseCardsByOrg(OrganizationRef organizationRef) {
        Query<PurchaseCard> query = getQuery();
        query.or(
           query.field("managedByOrganizationRef.id").equal(organizationRef.id),
           query.field(FUNDING_SOURCE_OWNING_ORG_ID).equal(organizationRef.id)
        );
        return query.asList();
    }

    public List<PurchaseCard> getActivePurchaseCardsByFundingNode(String fundingSourceId, String profileId) {
        Query<PurchaseCard> query = getQuery();
        query.or(
                query.field("fundingSourceRef").doesNotExist(),
                query.field("fundingSourceRef.id").equal(fundingSourceId)
        );
        query.field(USER_PROFILE_ID).equal(profileId);
        query.field("isActive").equal(true);
        query.order(Sort.ascending("isPrimary"),Sort.ascending("_metadata.createdDate"));
        return query.asList();
    }

    public long getApprovingOfficialCardCount(List<String> approvingOfficialProfileIds, String purchaseCardId) {
        Query<PurchaseCard> query = getQuery();
        query.field("approvingOfficial.id").hasAnyOf(approvingOfficialProfileIds);
        query.field("workflowState.currentStep.name").equal("Approved");
        query.field("expirationDate").greaterThan(new Date());
        query.field("_id").notEqual(new ObjectId(purchaseCardId));
        return query.count();
    }

    public List<PurchaseCard> getActiveCardsForApprovingOfficial(String profileId) {
        Query<PurchaseCard> query = getQuery();
        query.field("approvingOfficial.id").equal(profileId);
        query.field("expirationDate").greaterThan(new Date());

        return query.asList();
    }

    public int updateOrganizationRef(OrganizationRef organizationRef) {
        int recordsUpdated = 0;
        recordsUpdated = recordsUpdated + updateRefs("workflowState.organizationRef", organizationRef);
        recordsUpdated = recordsUpdated + updateRefs("fundingSourceRef.owningOrg", organizationRef);
        recordsUpdated = recordsUpdated + updateRefs("managedByOrganizationRef", organizationRef);
        recordsUpdated = recordsUpdated + updateRefs("workflowState.currentStep.currentUserBtRef.organizationRef", organizationRef);

        recordsUpdated = recordsUpdated + updateDeepOrgRef(organizationRef, "workflowState.workflowStepHistories.currentUserBtRef.organizationRef.id", "workflowState.workflowStepHistories.$[element].currentUserBtRef.organizationRef", "element.currentUserBtRef.organizationRef.id");
        recordsUpdated = recordsUpdated + updateDeepOrgRef(organizationRef, "fundingNodeRef.fundingSourceRefs.owningOrg.id", "fundingNodeRef.fundingSourceRefs.$[element].owningOrg", "element.owningOrg.id");

        return recordsUpdated;
    }

    public int updateDeepOrgRef(OrganizationRef organizationRef, String orgId, String orgRef, String orgIdFilter) {
        String refId = organizationRef.getId();

        Query<PurchaseCard> query = getQuery();
        query.field(orgId).equal(refId);

        UpdateOperations<PurchaseCard> operations = getDatabaseOperation();
        operations.set(orgRef, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(orgIdFilter, refId)));

        return this.update(query, operations, options);
    }

}
