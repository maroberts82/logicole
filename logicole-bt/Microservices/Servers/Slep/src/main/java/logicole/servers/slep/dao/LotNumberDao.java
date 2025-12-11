package logicole.servers.slep.dao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.enterprise.context.Dependent;

import org.bson.types.ObjectId;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.LotNumberIdentifier;
import logicole.common.datamodels.slep.LotStatus;
import logicole.common.datamodels.slep.SlepLotNumber;
import logicole.common.datamodels.slep.SlepLotStatus;
import logicole.common.general.util.ListUtil;
import logicole.common.datamodels.slep.LotStatusHistory;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.EFilterOperator;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;

@Dependent
public class LotNumberDao extends BaseSlepDao<SlepLotNumber, String> {

	private static final String COLLECTION_NAME = "SlepLotNumber";
	
	private static final String CATALOG_REF_PATH = "slepCatalogRef";
	private static final String NSN_PATH = CATALOG_REF_PATH + ".nsn";
	private static final String LOT_NUM_PATH = "lotNum";
	private static final String MANUFACTURER_NAME_PATH = "manufacturerName";
	private static final String CURR_PROJECT_ID_PATH = "currentProjectId";
	private static final String LOT_STATUS_REF_PATH = "lotStatusRef";
	private static final String LOT_STATUS_CD_PATH = LOT_STATUS_REF_PATH + ".statusCode";
	private static final String LOT_STATUS_DESC_PATH = LOT_STATUS_REF_PATH + ".statusDescription";
	private static final String LOT_STATUS_HISTORY_PATH = "lotStatusHistory";
	private static final String PREV_PROJ_PATH = "previousProjectId";
	private static final String UPDATED_BY_PATH = "updatedBy";
	private static final String UPDATED_DATE_PATH = "updatedDate";
	
	
	public LotNumberDao() {
		super(SlepLotNumber.class, COLLECTION_NAME);
	}

	public List<SlepLotNumber> getLotNumbersWithFilter(
			List<String> nsnsToInclude, APIFetchListFilter filter, boolean includeAllFields) {
		
		Query<SlepLotNumber> query = getQueryByNsns(nsnsToInclude);
		
		if (!includeAllFields) {
			projectRequiredFieldsForLotManagement(query);
		}
		
		return DaoUtil.getEntityListWithFilter(filter, query);
	}


	public List<SlepLotNumber> getLotNumbers(List<String> nsnsToInclude, boolean includeAllFields) {
		Query<SlepLotNumber> query = getQueryByNsns(nsnsToInclude);
		
		if (!includeAllFields) {
			projectRequiredFieldsForLotManagement(query);
		}
		
		return query.asList();
	}
	
	public SlepLotNumber getLotNumberByNsnAndLotNum(String nsn, String lotNum) {
		Query<SlepLotNumber> query = getQuery();
		query.field(NSN_PATH).equalIgnoreCase(nsn);
		query.field(LOT_NUM_PATH).equalIgnoreCase(lotNum);
		
		query.filter(NSN_PATH, nsn);
		query.filter(LOT_NUM_PATH, lotNum);
		
		return query.get();
	}
	
	public List<SlepLotNumber> getLotNumbersByLotNumberIdentifier(List<LotNumberIdentifier> ids) {
		if (ids == null || ids.isEmpty()) {
			return Collections.emptyList();
		}

		Query<SlepLotNumber> query = getQuery();

		Constraint[] constraints = new Constraint[ids.size()];
		List<Constraint> lotConstraints = null;
		for (int idx = 0; idx < ids.size(); idx++) {
			lotConstraints = new ArrayList<>(2);
			lotConstraints.add(new Constraint(NSN_PATH).equalIgnoreCase(ids.get(idx).getNsn()));
			lotConstraints.add(new Constraint(LOT_NUM_PATH).equalIgnoreCase(ids.get(idx).getLotNum()));

			constraints[idx] = new Constraint(lotConstraints, EFilterOperator.AND);
		}

		query.or(constraints);
		return query.asList();
	}
	
	public List<SlepLotNumber> getLotNumbersByStatusCdsAndNsnsExcludeIds(
			List<Integer> statusCodes,
			List<String> nsnsToInclude,
			List<String> idsToExclude) {
		
		Query<SlepLotNumber> query = getQueryByStatusCdsNsns(statusCodes, nsnsToInclude);
		
		if ( !ListUtil.isEmpty(idsToExclude) ) {
			//dmles Contraint class does not have the $nin operator at this time -- 2018-06-19
			Constraint[] excludeIds = new Constraint[ idsToExclude.size() ];
			for (int idx=0; idx<idsToExclude.size(); idx++) {
				ObjectId id = new ObjectId(idsToExclude.get(idx));
				excludeIds[idx] = new Constraint("_id").notEqual(id);
			}

			query.and(excludeIds);
		}
		
		projectRequiredFieldsForLotManagement(query, false);
		
		addDefaultSort(query);
		
		return query.asList();
	}

    public List<SlepLotNumber> getLotNumbersByStatusCdsAndNsnsAndNsnAndLotNumberExcludeIds(
            List<Integer> statusCodes,
            List<String> nsnsToInclude,
            List<String> idsToExclude,
            String nsn,
            String lotNumber) {

        Query<SlepLotNumber> query = getQueryByStatusCdsNsnAndLotNumber(statusCodes, nsnsToInclude, nsn, lotNumber);

        if ( !ListUtil.isEmpty(idsToExclude) ) {

			List objectsToExclude = new ArrayList<Object>();
			for(int idx=0; idx< idsToExclude.size(); idx++) {
				objectsToExclude.add(new ObjectId(idsToExclude.get(idx)));
			}
			query.field("id").hasNoneOf(objectsToExclude);
		}

        projectRequiredFieldsForLotManagement(query, false);

        addDefaultSort(query);

        return query.asList();
    }

	public Long getLotNumbersByStatusCdsAndNsnsAndNsnAndLotNumberExcludeIdsCount(
			List<Integer> statusCodes,
			List<String> idsToExclude,
			List<String> nsnsToInclude,
			String nsn,
			String lotNumber) {

		Query<SlepLotNumber> query = getQueryByStatusCdsNsnAndLotNumber(statusCodes, nsnsToInclude, nsn, lotNumber);

		if ( !ListUtil.isEmpty(idsToExclude) ) {

			List objectsToExclude = new ArrayList<Object>();
			for(int idx=0; idx< idsToExclude.size(); idx++) {
				objectsToExclude.add(new ObjectId(idsToExclude.get(idx)));
			}
			query.field("id").hasNoneOf(objectsToExclude);
		}
		Long lotCount = query.count();
		return lotCount;
	}
	
	public List<SlepLotNumber> getLotNumbersNotInProject(List<Integer> statusCodes, List<String> nsnsToInclude) {
		if ( statusCodes==null || statusCodes.isEmpty() ||
				nsnsToInclude==null || nsnsToInclude.isEmpty() ) {
			return Collections.emptyList();
		}
		
		Query<SlepLotNumber> query = getQueryByStatusCdsNsns(statusCodes,	nsnsToInclude);
		
		Constraint projIsEmpty = new Constraint(CURR_PROJECT_ID_PATH).equal("");
		Constraint projNotExist = new Constraint(CURR_PROJECT_ID_PATH).doesNotExist();
		
		query.or(projIsEmpty, projNotExist);
		
		projectRequiredFieldsNoProjectIds(query, true);
		
		addDefaultSort(query);
		
		return query.asList();
	}
	
	public void addLotNumber(SlepLotNumber lotNum) {
		String addedBy = getCurrentUserFullName();
		Date addedDate = new Date();
		
		lotNum.addedDate = addedDate;
		lotNum.addedByUserName = addedBy;
		lotNum.updatedDate = addedDate;
		lotNum.updatedBy = addedBy;
		
		lotNum.lotNum = lotNum.lotNum.toUpperCase();
		
		insert(lotNum);
	}

	public void editLotNumber(SlepLotNumber lotNum) {
		lotNum.updatedDate = new Date();
		lotNum.updatedBy = getCurrentUserFullName();
		
		update(lotNum);
	}
	
	public List<SlepLotNumber> getLotNumbersForInventoryByIds(List<String> ids) {
		List<ObjectId> keys = new ArrayList<>();

        for (String id : ids) {
            keys.add(new ObjectId(id));
        }

        Query<SlepLotNumber> query = getQuery();
        query.field("_id").hasAnyOf(keys);

        projectRequiredFieldsForLotManagement(query, true);
        
        return query.asList();
	}
	
	private Query<SlepLotNumber> getQueryByStatusCdsNsns(
			List<Integer> statusCodes,
			List<String> nsnsToInclude) {
		
		Query<SlepLotNumber> query = getQueryByNsns(nsnsToInclude);
		query.field(LOT_STATUS_CD_PATH).in(statusCodes);
	
		return query;
	}
	private Query<SlepLotNumber> getQueryByStatusCdsNsnAndLotNumber(
			List<Integer> statusCodes,
			List<String> nsnsToInclude,
			String nsn,
			String lotNumber) {

		Query<SlepLotNumber> query = getQueryByNsnAndLotNumber(nsnsToInclude, nsn, lotNumber);
		query.field(LOT_STATUS_CD_PATH).in(statusCodes);

		return query;
	}
	
	public int updateLotNumbersWithProject(List<String> ids, String projectId, LotStatus newStatus) {
		Date now = new Date();
		Query<SlepLotNumber> query = getQueryByIds(ids);
		UpdateOperations<SlepLotNumber> ops = getSetCurrentProjectIdUpdateOperations(projectId, now);
		
		LotStatusHistory statusHistoryDO = new LotStatusHistory(newStatus, now);
		
		ops.set(LOT_STATUS_REF_PATH, newStatus);
		ops.push(LOT_STATUS_HISTORY_PATH, statusHistoryDO);
		
		return update(query, ops);
	}
	
	public int removeProjectIdFromLotNumbers(List<String> ids) {
		Query<SlepLotNumber> query = getQueryByIds(ids);
		
		UpdateOperations<SlepLotNumber> ops = getSetCurrentProjectIdUpdateOperations(null);
		
		return update(query, ops);
	}
	
	public int moveProjectIdFromCurrentToPrevious(String projectId) {
		Query<SlepLotNumber> query = getQuery();
		query.field(CURR_PROJECT_ID_PATH).equalIgnoreCase(projectId);
		
		UpdateOperations<SlepLotNumber> ops = getSetCurrentProjectIdUpdateOperations(null);
		ops.set(PREV_PROJ_PATH, projectId);
		
		return update(query, ops);
	}
	
	public List<SlepLotNumber> getLotNumbersWithCatalog(String catalogId) {
	    Query<SlepLotNumber> query = getQuery();
	    query.field(CATALOG_REF_PATH + ".id").equal(catalogId);
	    
	    return query.asList();
	}
	
	private Query<SlepLotNumber> getQueryByIds(List<String> ids) {
		List<ObjectId> objIds = ids.stream().map(ObjectId::new).collect(Collectors.toList());
		
		Query<SlepLotNumber> query = getQuery();
		query.field("_id").in(objIds);
		
		return query;
	}
	
	private Query<SlepLotNumber> getQueryByNsns(List<String> nsns) {
		Query<SlepLotNumber> query = getQuery();
		query.field(NSN_PATH).in(nsns);
		
		return query;
	}
	private Query<SlepLotNumber> getQueryByNsnAndLotNumber(List<String> nsns, String nsn, String lotNumber) {
		Query<SlepLotNumber> query = getQuery();
		query.field(NSN_PATH).in(nsns);
		query.field(NSN_PATH).regexMatch(nsn);
		query.field(LOT_NUM_PATH).regexMatch(lotNumber);


		return query;
	}
	
	private UpdateOperations<SlepLotNumber> getSetCurrentProjectIdUpdateOperations(String projectId) {
		return getSetCurrentProjectIdUpdateOperations( projectId, new Date() );
	}
	
	private UpdateOperations<SlepLotNumber> getSetCurrentProjectIdUpdateOperations(String projectId, Date updatedDate) {
		UpdateOperations<SlepLotNumber> ops = getDatabaseOperation();
		
		if (projectId==null) {
			ops.unset(CURR_PROJECT_ID_PATH);
		} else {
			ops.set(CURR_PROJECT_ID_PATH, projectId);
		}
		
		ops.set( UPDATED_BY_PATH, getCurrentUserFullName() );
		ops.set(UPDATED_DATE_PATH, updatedDate);
		
		return ops;
	}
	
	//improves query performance
	private void projectRequiredFieldsNoProjectIds(Query<SlepLotNumber> query, boolean includeId) {
		query.project("_id", includeId);
		
		query.project(LOT_NUM_PATH, true);
		query.project(NSN_PATH, true);
		query.project(CATALOG_REF_PATH + ".nomenclature", true);
		query.project(MANUFACTURER_NAME_PATH, true);
		query.project("ndc", true);
		query.project("originalExpDate", true);
		
		query.project("currentExpDate", true);
		query.project(LOT_STATUS_DESC_PATH, true);
	}
	
	private void projectRequiredFieldsForLotManagement(Query<SlepLotNumber> query) {
		projectRequiredFieldsForLotManagement(query, false);
	}
	
	private void projectRequiredFieldsForLotManagement(Query<SlepLotNumber> query, boolean includeId) {
		projectRequiredFieldsNoProjectIds(query, includeId);
		
		query.project(PREV_PROJ_PATH, true);
		query.project(CURR_PROJECT_ID_PATH, true);
		
		query.project("_id", includeId);
	}
	
	private void addDefaultSort(Query<SlepLotNumber> query) {
		query.order(
				Sort.ascending(NSN_PATH),
				Sort.ascending(LOT_NUM_PATH) );
	}
	
	public int updateLotNumbers(List<String> ids, SlepLotStatus newStatus) {
		Query<SlepLotNumber> query = getQueryByIds(ids);
		
		LotStatus statusDO = new LotStatus(newStatus.statusCode, newStatus.statusDescription);
		UpdateOperations<SlepLotNumber> ops = getDatabaseOperation();
		Date now = new Date();
		
		ops.set(LOT_STATUS_REF_PATH, statusDO);
		ops.set(UPDATED_BY_PATH, getCurrentUserFullName());
		ops.set( UPDATED_DATE_PATH, now );
		ops.set( LOT_STATUS_REF_PATH, statusDO );
		ops.push( LOT_STATUS_HISTORY_PATH, new LotStatusHistory(statusDO, now) );
		
		return update(query, ops);
	}
}
