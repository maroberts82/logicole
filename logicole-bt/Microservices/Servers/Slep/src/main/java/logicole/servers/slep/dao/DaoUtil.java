package logicole.servers.slep.dao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SearchCriterion;
import logicole.common.datamodels.slep.SortCriterion;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

public class DaoUtil {
	private DaoUtil() {}
	
	public static int buildCriteriaWithFilter(APIFetchListFilter filter,  Query query)  {
		// search
		if ( filter.hasSearchCriteria() ) {
			List<Constraint> searchConstrainList = new ArrayList<>();
			Constraint criteria = null;
			for (SearchCriterion search : filter.searchCriteria) {
				criteria = createCriteria(search, query);
				if ( criteria != null )
					searchConstrainList.add(criteria);
			}
			
			if ( filter.union && !ListUtil.isEmpty(searchConstrainList) ) {
				query.or(searchConstrainList.toArray(new Constraint[searchConstrainList.size()]));
			}
		}
		
		// get Total records first
		long totalRecords = query.count();
		
		// no any records returned 
		if ( totalRecords == 0 ) {
			return 0;
		}

		// sort
		if ( filter.hasSortFields() ) {
			String propName = null;
			Sort[] sorts = new Sort[filter.sortFields.size()];
			int i = 0;
			for (SortCriterion sortItem : filter.sortFields) {
				propName = sortItem.propName;
				if ( sortItem.isDescOrder()) 
					sorts[i++] = Sort.descending(propName);
				else
					sorts[i++] = Sort.ascending(propName);
			}

			query.order(sorts);
		}

		return 1;
	}
	
	private static Constraint createCriteria(SearchCriterion search, Query query) {
        String method = search.method;
		String propName =  search.propName;
		if ( StringUtil.isEmptyOrNull(propName))
			return null;

		Object[] propValues = search.propValues;
		if ( propValues == null || propValues.length < 1 )
			return null;

		Constraint contraint = null;
		switch ( method ) {
		case SearchCriterion.DEFAULT_SEARCH_METHOD_BETWEEN :
			Constraint[] constraints = new Constraint[2];
			Constraint constraint1 = new Constraint(propName);
			constraint1.greaterThanOrEq(propValues[0]);
			constraints[0] = constraint1;

			if ( propValues.length >= 2 ) {
				Constraint constraint2 = new Constraint(propName);
				constraint2.lessThan(propValues[1]);
				constraints[1] = constraint2;
			}
			contraint = query.and(constraints);

			break;
		case SearchCriterion.DEFAULT_SEARCH_METHOD_EQUAL: 
			contraint = query.field(propName);
			fillEqualContraintValue(contraint, propValues[0], search);
			break;
		case SearchCriterion.DEFAULT_SEARCH_METHOD_START_WITH: 
			contraint = query.field(propName);
			
			if ( propValues[0] instanceof String ) {
				if (search.caseSensitive) {
					contraint.startsWith( (String) propValues[0] );
				}
				else {
					contraint.startsWithIgnoreCase( (String) propValues[0] );
				}
			}
			
			break;
		case SearchCriterion.DEFAULT_SEARCH_METHOD_END_WITH: 
			contraint = query.field(propName);
			
			if ( propValues[0] instanceof String ) {
				if (search.caseSensitive) {
					contraint.endsWith( (String) propValues[0] );
				}
				else {
					contraint.endsWithIgnoreCase( (String) propValues[0] );
				}
			}
			
			break;
		case SearchCriterion.DEFAULT_SEARCH_METHOD_LIKE : 
			Object[] modifiedValues = new Object[propValues.length];
			getModifiedValues(modifiedValues, propValues, search);
			contraint = query.field(propName);
			contraint.in(Arrays.asList(modifiedValues));
			break;
		case SearchCriterion.DEFAULT_SEARCH_METHOD_IN:
			contraint = query.field(propName);
			contraint.in(Arrays.asList(propValues));
			break;
		case SearchCriterion.DEFAULT_SEARCH_METHOD_NOT_IN:
			contraint = query.field(propName);
			contraint.hasNoneOf(Arrays.asList(propValues));
			break;
		case SearchCriterion.DEFAULT_SEARCH_METHOD_LESS_THAN:
			contraint = query.field(propName);
			contraint.lessThan(propValues[0]);
			break;
		case SearchCriterion.DEFAULT_SEARCH_METHOD_GREAT_THAN:
			contraint = query.field(propName);
			contraint.greaterThan(propValues[0]);
			break;
		case SearchCriterion.DEFAULT_SEARCH_METHOD_GREAT_EQUAL:
			contraint = query.field(propName);
			contraint.greaterThanOrEq(propValues[0]);
			break;
		default:
			break;
		}

		if (search.includeNull) {
		    Constraint nullConstraint = new Constraint(propName);
		    nullConstraint.equal(null);
		    contraint = query.or(contraint, nullConstraint);
		}
		
        return contraint;
	}

	private static void fillEqualContraintValue(Constraint contraint, Object propValue, SearchCriterion search) {
		
		if ( (propValue instanceof String) && !search.caseSensitive ) {
			if (search.include) {
				contraint.equalIgnoreCase( (String) propValue );
			} else {
				contraint.notEqualIgnoreCase( (String) propValue );
			}
			
			return;
		}
		
		if (search.include) {
			contraint.equal(propValue);
		} else {
			contraint.notEqual(propValue);
		}
	}
	
	private static void getModifiedValues(Object[] modifiedValues, Object[] propValues, SearchCriterion search) {
		for (int i=0; i<propValues.length; i++ ) {
			if ( propValues[i] instanceof String ) {
				if (search.caseSensitive) {
					modifiedValues[i] = Pattern.compile((String)propValues[i]);
				}
				else {
					modifiedValues[i] = Pattern.compile((String)propValues[i], Pattern.CASE_INSENSITIVE);
				}
			}
			else {
				modifiedValues[i] =  propValues[i];
			}
		}
	}
	
	public static <T extends PersistedEntity> List<T> getEntityListWithFilter(APIFetchListFilter filter,  Query<T> query) {
		int count = DaoUtil.buildCriteriaWithFilter(filter, query);
		if ( count > 0 ) {
			return query.asList();
		}
		else {
			return new ArrayList<>(0);
		}
		
	}
	
}
