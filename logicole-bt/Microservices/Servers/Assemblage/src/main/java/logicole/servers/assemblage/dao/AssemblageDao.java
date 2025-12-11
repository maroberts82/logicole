package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.Assemblage;
import logicole.common.datamodels.assemblage.AssemblageConstants;
import logicole.common.datamodels.assemblage.Inventory;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;
import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Dependent
public class AssemblageDao extends BaseAssemblageDao<Assemblage> {

    private static final String COLLECTION_NAME = "Assemblage";
    private static final String ID_FIELD = "_id";
    private static final String IDENTIFIER = "identifier";
    private static final String INCREMENT = "increment";
    private static final String BUILD_CONTROL_NUMBER = "buildControlNumber";
    private static final String SUB_ASSEMBLAGE = "subAssemblage";
    private static final String MANAGED_BY_NODE_REF_ANCESTRY = "managedByNodeRef.ancestry";
    private static final String CUSTOMER_NODE_REF_ID = "customerNodeRef.id";
    private static final String INSTANCE = "instance";
    private static final String CREATED_DATE = "_metadata.createdDate";
    private static final String INVENTORY = "inventory";
    private static final String INVENTORY_CYCLE = "inventory.cycle";
    private static final String NEXT_INVENTORY_DATE = "inventory.nextDate";
    private static final String FUND_NAME = "expenseCenter.name";
    private static final String SCOPE = "scope";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String CUSTOMER_NODE_REF = "customerNodeRef";

    public AssemblageDao() {  super(Assemblage.class, COLLECTION_NAME); }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        int count = 0;
        count += updateRefs(MANAGED_BY_NODE_REF, organizationRef);
        count += updateRefs(CUSTOMER_NODE_REF, organizationRef);
        return count;
    }

    public int getLastInstanceForIdentifierIncrementSubAssemblage(String identifier, String increment, String subAssemblage){
        Query<Assemblage> query = getQuery();
        query.field(IDENTIFIER).equal(identifier);
        query.field(INCREMENT).equal(increment);
        query.field(SUB_ASSEMBLAGE).equal(subAssemblage);
        query.order(Sort.descending(CREATED_DATE));
        List<Assemblage> assemblages = query.asList();
        return !assemblages.isEmpty() ? Integer.parseInt(assemblages.get(0).instance) : 0;
    }

    public List<Assemblage> getAssemblages(String identifier, String increment, String subAssemblage) {
        Query<Assemblage> query = getQuery();

        query.field(IDENTIFIER).equal(identifier);

        if (increment != null) {
            query.field(INCREMENT).equal(increment);
        }

        if (subAssemblage != null) {
            query.field(SUB_ASSEMBLAGE).equal(subAssemblage);
        }

        return query.asList();
    }

    public List<Assemblage> getSubAssemblages(String identifier, String increment, String instance) {
        Query<Assemblage> query = getQuery();

        query.field(IDENTIFIER).equal(identifier);

        if (increment != null) {
            query.field(INCREMENT).equal(increment);
        }

        if (instance != null) {
            query.field(INSTANCE).equal(instance);
        }

        return query.asList();
    }

    public void updateInventory(String id, Inventory inventory) {
        Query<Assemblage> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Assemblage> op = getDatabaseOperation();
        op.set(INVENTORY, inventory);

        this.update(query, op);
    }

    public int getMissingBuildControlNumberCount(String currentOrgId, String orgTypeId, String currentNodeAncestry, boolean isLog) {
        List<String> listToCheck = new ArrayList<>();
        listToCheck.add("");
        listToCheck.add(null);
        return getCountIn(currentOrgId, listToCheck, BUILD_CONTROL_NUMBER, orgTypeId, currentNodeAncestry, isLog);
    }

    public int getMissingInventoryCycleCount(String currentOrgId, String orgTypeId, String currentNodeAncestry, boolean isLog) {
        List<String> listToCheck = new ArrayList<>();
        listToCheck.add("");
        listToCheck.add(null);
        return getCountIn(currentOrgId, listToCheck, INVENTORY_CYCLE, orgTypeId, currentNodeAncestry, isLog);
    }

    public int getMissingFundCountLog(String currentOrgId, String orgTypeId, String currentNodeAncestry) {
        Query<Assemblage> query = getQuery();

        List<String> listToCheck = new ArrayList<>();
        listToCheck.add("");
        listToCheck.add(null);
        query.field(SCOPE).equal("LOG");
        query.field(FUND_NAME).in(listToCheck);

        buildSearchCriteria(query, currentOrgId, orgTypeId, currentNodeAncestry, true);

        return ((Number) query.count()).intValue();
    }

    public int getInventoryDueCount(String currentOrgId, Date dateToCheck, String orgTypeId, String currentNodeAncestry, boolean isLog) {
        Query<Assemblage> query = getQuery();
        query.field(NEXT_INVENTORY_DATE).lessThanOrEqual(dateToCheck);

        buildSearchCriteria(query, currentOrgId, orgTypeId, currentNodeAncestry, isLog);

        return ((Number) query.count()).intValue();
    }

    private int getCountIn(String currentOrgId, List<String> listToCheck, String fieldToQuery, String orgTypeId, String currentNodeAncestry, boolean isLog) {
        Query<Assemblage> query = getQuery();
        query.field(fieldToQuery).in(listToCheck);

        buildSearchCriteria(query, currentOrgId, orgTypeId, currentNodeAncestry, isLog);

        return ((Number) query.count()).intValue();
    }

    private void buildSearchCriteria(Query<Assemblage> query, String currentOrgId, String orgTypeId, String currentNodeAncestry, boolean isLog) {
        if (!OrganizationConstants.isRootOrDevUser(currentOrgId)) {
            if (AssemblageConstants.CUSTOMER_ORG_TYPE_ID.equalsIgnoreCase(orgTypeId)) {
                if (isLog) {
                    // if the user searching is a log customer
                    List<String> currentNodeAncestorIds = StringUtil.convertCsvToList(currentNodeAncestry, StringUtil.EIncludeEmpty.No);
                    currentOrgId = currentNodeAncestorIds.get(currentNodeAncestorIds.size() - 2);
                    query.field(MANAGED_BY_NODE_REF_ANCESTRY).regexMatch(currentOrgId);
                } else {
                    // if the user searching is a non-log customer
                    query.field(CUSTOMER_NODE_REF_ID).equal(currentOrgId);
                }
            }
            else {
                query.field(MANAGED_BY_NODE_REF_ANCESTRY).regexMatch(currentOrgId);
            }
        }
    }
}
