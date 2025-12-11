package logicole.servers.finance.dao;

import com.mongodb.BasicDBObject;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Dependent
public class FundingSourceDao  extends BaseFinanceDao<FundingSource> {
    private static final String OWNINGORG_ID = "owningOrg.id";
    private static final String OWNINGORG_ANCESTRY = "owningOrg.ancestry";
    private static final String STARTFISCALYEAR = "startFiscalYear";
    private static final String ENDFISCALYEAR = "endFiscalYear";
    private static final String COLLECTION_NAME = "FundingSource";
    private static final String RETIRED_DATE = "retiredDate";
    private static final String EXPIRED_DATE = "expiredDate";
    private static final String STATUS = "status";
    private static final String TYPE = "type";
    private static final String SUBTYPE = "subType";
    private static final String IS_ROLLOVER = "isRollover";
    private static final String ROLLOVER_TO_ID = "rolloverToId";

    public FundingSourceDao() {
        super(FundingSource.class, COLLECTION_NAME, FundingSourceRef.class);
    }

    public List<FundingSource> findByIdsAndYear(List<String> fundingSourceIds, String currentOrgId, String fiscalYear) {
        List<ObjectId> objIds = fundingSourceIds.stream().map(ObjectId::new).collect(Collectors.toList());
        Query<FundingSource> query = getQuery();
        query.or(
            query.field("_id").in(objIds),
            query.and(
                query.field(OWNINGORG_ID).equal(currentOrgId),
                query.or(
                    query.field(STARTFISCALYEAR).lessThanOrEqual(fiscalYear),
                    query.field(STARTFISCALYEAR).isEmpty()
                ),
                query.or(
                    query.field(ENDFISCALYEAR).greaterThanOrEq(fiscalYear),
                        query.field(ENDFISCALYEAR).doesNotExist(),
                        query.field(ENDFISCALYEAR).isEmpty()
                )
            )
        );
        return query.asList();
    }

    public List<String> getStartFiscalYearsByOwningOrg(List<String> owningOrgIds) {
        Query<FundingSource> query = getQuery();
        query.field(OWNINGORG_ID).hasAnyOf(owningOrgIds);
        query.and(
                query.criteria(STARTFISCALYEAR).exists(),
                query.criteria(STARTFISCALYEAR).notEqual(""),
                query.criteria(STARTFISCALYEAR).greaterThan("0"));
        return query.distinct(STARTFISCALYEAR, new BasicDBObject());
    }

    public List<String> getEndFiscalYearsByOwningOrg(List<String> owningOrgIds) {
        Query<FundingSource> query = getQuery();
        query.field(OWNINGORG_ID).hasAnyOf(owningOrgIds);
        query.and(
                query.criteria(ENDFISCALYEAR).exists(),
                query.criteria(ENDFISCALYEAR).notEqual(""),
                query.criteria(ENDFISCALYEAR).greaterThan("0"));
        return query.distinct(ENDFISCALYEAR, new BasicDBObject());
    }

    public List<FundingSource> findByOwningOrgTypeSubtypeActive(String orgId, EFundingSourceType fundingSourceType,
                                                                EFundingSourceSubType fundingSourceSubType) {

        Query<FundingSource> query = getQuery();

        query.field(OWNINGORG_ID).equal(orgId);
        query.field(TYPE).equal(fundingSourceType.name());
        query.field(SUBTYPE).equal(fundingSourceSubType.name());
        query.field(EXPIRED_DATE).greaterThan(new Date());

        return query.asList();
    }

    public List<FundingSource> findByOwningOrgTypeSubtypeExpired(String orgId, EFundingSourceType fundingSourceType,
                                                                 EFundingSourceSubType fundingSourceSubType) {

        Query<FundingSource> query = getQuery();

        query.field(OWNINGORG_ID).equal(orgId);
        query.field(TYPE).equal(fundingSourceType.name());
        query.field(SUBTYPE).equal(fundingSourceSubType.name());
        query.field(EXPIRED_DATE).lessThan(new Date());

        return query.asList();
    }

    public List<FundingSource> findByByProgramNameAndFiscalYear(String programName, String fiscalYear) {
        Query<FundingSource> query = getQuery();

        query.field("financialSystemFields.$.name").equal(programName);
        query.field(STARTFISCALYEAR).equal(fiscalYear);

        return query.asList();
    }

    public List<FundingSource> findByOrgTypeYearStatus(String orgId, String fundingSourceType,
                                                       EFundingSourceSubType fundingSourceSubType, String year) {
        Query<FundingSource> query = getQuery();
        query.field(OWNINGORG_ID).equal(orgId);
        query.field(TYPE).equal(fundingSourceType);
        query.field(SUBTYPE).equal(fundingSourceSubType);
        query.field(ENDFISCALYEAR).equal(year);
        query.field("rolloverToId").doesNotExist();

        List<? extends FundingSource> list = query.asList();
        return (List<FundingSource>) list;
    }

    public List<FundingSource> getMatching(FundingSource fundingSource) {
        Query<FundingSource> query = getQuery();
        SLOA sloa = fundingSource.sloa;
        query.field("sloa.functionalArea").equal(sloa.functionalArea);
        query.field("sloa.projectIdentifier").equal(sloa.projectIdentifier);
        query.field("sloa.departmentRegular").equal(sloa.departmentRegular);
        query.field("sloa.subAccount").equal(sloa.subAccount);
        query.field("sloa.budgetActivity").equal(sloa.budgetActivity);
        query.field("sloa.budgetSubActivity").equal(sloa.budgetSubActivity);
        query.field("sloa.budgetLineItemId").equal(sloa.budgetLineItemId);
        query.field("sloa.mainAccountCode").equal(sloa.mainAccountCode);
        query.field("sloa.programYear").equal(sloa.programYear);
        query.field("sloa.reimbursable").equal(sloa.reimbursable);
        query.field("sloa.subAllocationHolder").equal(sloa.subAllocationHolder);
        query.field(STARTFISCALYEAR).equal(fundingSource.startFiscalYear);
        query.field(ENDFISCALYEAR).equal(fundingSource.endFiscalYear);

        query.field(OWNINGORG_ID).equal(fundingSource.owningOrg.id);
        query.field("financialSystemRef.id").equal(fundingSource.financialSystemRef.id);
        query.field("financialSystemFields").equal(fundingSource.financialSystemFields);

        return query.asList();
    }

    public List<FundingSource> getMatchingForVA(FundingSource fundingSource) {
        Query<FundingSource> query = getQuery();
        SLOA sloa = fundingSource.sloa;
        query.field("sloa.mainAccountCode").equal(sloa.mainAccountCode);
        query.field("sloa.mainAccountType").equal(sloa.mainAccountType);
        query.field("fundIdentification").equal(fundingSource.fundIdentification);
        query.field(STARTFISCALYEAR).equal(fundingSource.startFiscalYear);
        query.field(ENDFISCALYEAR).equal(fundingSource.endFiscalYear);

        // Cost Center
        query.and(
                query.field("financialSystemFields.name").equal("costCenter"),
                query.field("financialSystemFields.value").equal(fundingSource.getFinancialSystemField("costCenter"))
        );
        // ACC
        query.and(
                query.field("financialSystemFields.name").equal("accountingClassificationCode"),
                query.field("financialSystemFields.value").equal(fundingSource.getFinancialSystemField("accountingClassificationCode"))
        );
        query.field(OWNINGORG_ID).equal(fundingSource.owningOrg.id);
        query.field("financialSystemRef.id").equal(fundingSource.financialSystemRef.id);

        return query.asList();
    }

    public FundingSource findByUniqueHash(int wbsHash) {
        Query<FundingSource> query = getQuery();
        query.field("uniqueHash").equal(wbsHash);
        return query.get();
    }

    public FundingSource getFundingSource(String owningOrgId,
                                          EFundingSourceSubType fundingSourceSubType,
                                          String fiscalYear) {
        Query<FundingSource> query = getQuery();

        query.field("owningOrg.id").equal(owningOrgId);
        query.field("subType").equal(fundingSourceSubType.name());
        query.field("startFiscalYear").equal(fiscalYear);
        addActiveCriteria(query);
        return query.get();
    }

    public List<FundingSource> getActiveFundingSourcesByOrgId(String owningOrgId) {
        Query<FundingSource> query = getQuery();
        query.field("owningOrg.id").equal(owningOrgId);
        addActiveCriteria(query);
        return query.asList();
    }

    public List<FundingSource> getActiveFundedPrograms(String association) {
        Query<FundingSource> query = getQuery();
        query.field("association").equal(association);
        addActiveCriteria(query);
        return query.asList();
    }

    public FundingSource setStatus(String fundingSourceId, EFundingStatus status) {
        UpdateOperations<FundingSource> ops = getDatabaseOperation();
        switch (status) {
            case RETIRED:
                ops.set(RETIRED_DATE, new Date());
                ops.set(STATUS, EFundingStatus.RETIRED.name());
                break;
            case EXPIRED:
                ops.set(EXPIRED_DATE, new Date());
                ops.set(STATUS, EFundingStatus.EXPIRED.name());
                break;
            default:
                break;
        }

        return findOneAndUpdate(fundingSourceId, ops);
    }

    public long getActiveFundedProgramCount(String association, String currentOrgId) {
        Query<FundingSource> query = getQuery();
        query.field(OWNINGORG_ID).equal(currentOrgId);
        query.field("association").equal(association);
        addActiveCriteria(query);
        return query.count();
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        int updates;

        updates = updateRefs("owningOrg", organizationRef);
        logger.info("FundingSource owningOrg updates - " + updates);
        updates = updateRefs("managedByNodeRef", organizationRef);
        logger.info("FundingSource managedByNodeRef updates - " + updates);
    }

    public List<FundingSource> findByOrgRollover(String orgId, String previousFiscalYear) {
        Query<FundingSource> query = getQuery();
        query.field(OWNINGORG_ID).equal(orgId);
        query.field(ENDFISCALYEAR).equal(previousFiscalYear);
        query.field(IS_ROLLOVER).equal(true);
        query.field(ROLLOVER_TO_ID).doesNotExist();
        query.field(RETIRED_DATE).doesNotExist();
        return query.asList();
    }

    public int updateRolloverToId(String id, String rolloverToId) {
        UpdateOperations<FundingSource> ops = getDatabaseOperation();
        ops.set(ROLLOVER_TO_ID, rolloverToId);
        return update(id, ops);
    }

    public void updateRollover(String id, boolean isRollover) {
        UpdateOperations<FundingSource> ops = getDatabaseOperation();
        ops.set("isRollover", isRollover);
        update(id, ops);
    }
}
