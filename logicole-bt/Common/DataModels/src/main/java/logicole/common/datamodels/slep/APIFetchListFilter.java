package logicole.common.datamodels.slep;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.inject.Inject;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;


@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
@JsonRootName(value = "filter")
public class APIFetchListFilter  {
	@Inject
	private ILogger logger;

	private static final String TYPE_CONVERTER_PACKAGE_NAME = "logicole.common.general.util.";
	public static final String FILTER_PREFIX_IN_BUNDLE = "FILTER.";
	private static final String FILTER_SEARCH_CRITERIA_TX = "filter.searchCriteria: ";
	
	@JsonProperty("union")
	public boolean union;
	
	@JsonProperty("searchCriteria")
	public List<SearchCriterion> searchCriteria;
	@JsonProperty("sortFields")
	public List<SortCriterion> sortFields;    
	
	
	
	public void addSearchCriterion(SearchCriterion criterion) {
		if ( searchCriteria == null ) {
			searchCriteria = new ArrayList<>();
		}
		searchCriteria.add(criterion);
	}
	
	public boolean hasSearchCriteria() {
		return searchCriteria != null && !searchCriteria.isEmpty() ;
	}
	
	public boolean hasSortFields() {
		return sortFields != null && !sortFields.isEmpty() ;
	}
	
	public String toString() {
		String rtnStr ="";
		if ( sortFields != null )
			rtnStr += ", sortFields=" + Arrays.toString(sortFields.toArray());
		if ( searchCriteria != null )
			rtnStr += ", searchCriteria=" + Arrays.toString(searchCriteria.toArray());
				
		return rtnStr;
	}
	
	/* check if the filter input arguments are valid based on the supported filter parameters, which is defined in bundle */
	public boolean validateInput(Map<String, String> acceptableFields) throws ValidationException {
	    boolean valid = true;
	    StringBuilder errStr = new StringBuilder(100);

        Set<String> allFields = null;
        if ( acceptableFields == null || (allFields = acceptableFields.keySet()) == null ){
            throw new ValidationException("filter: not support filter searching");
        }

        if ( hasSortFields() ) {
            valid = validateSortFields(allFields, acceptableFields, errStr);
        }

        if ( valid &&  hasSearchCriteria() ) {
            valid = validatesearchCriteria(allFields, acceptableFields, errStr);
        }

        if (!valid) {
            throw new ValidationException(errStr.toString());
        }

        return valid;
    }
	
	private boolean validateSortFields(Set<String> allFields, Map<String, String> acceptableFields, StringBuilder errStr) {
	    boolean valid = true;

        String propName = null;

        for ( SortCriterion sortItem : sortFields ) {
            propName = sortItem.propName;
            if ( !allFields.contains(propName)) {
                valid = false;
            }
            else { // convert into internal java object hierachy name
                String value = acceptableFields.get(propName).trim();
                if ( !StringUtil.isEmptyOrNull(value)) {
                    String[] tmp = value.split(":");
                    value = tmp[0].trim();
                    sortItem.propName = value;
                }
                else {
                    valid = false;
                }
            }

            if ( !valid ) {
                break;
            }
        }

        if ( !valid ) {
            errStr.append( "filter.sortFields: " + propName + ": not supported sorting field");
        }

        return valid;
    }
	
	private boolean validatesearchCriteria(Set<String> allFields, Map<String, String> acceptableFields, StringBuilder errStr) {
	    boolean valid = true;

        String propName = null;

        for ( SearchCriterion search :  searchCriteria) {
            propName =  search.propName;

            if ( !allFields.contains(propName)) {
                valid = false;
                errStr.append( FILTER_SEARCH_CRITERIA_TX + propName + ": not supported search field");
                return valid;
            }

          // convert into internal java object hierachy name
            String value = acceptableFields.get(propName).trim();
            if ( !StringUtil.isEmptyOrNull(value)) {
                String[] tmp = value.split(":");
                value = tmp[0].trim();

                // check if search field values need to be converted first
                if ( tmp.length > 1 ) {
                    String convertMethodName = tmp[1].trim();
                    valid = convertPropValues(convertMethodName, search);
                }

                search.propName = value;
            }
            else {
                valid = false;
            }

            if ( !valid ) {
                errStr.append( FILTER_SEARCH_CRITERIA_TX + propName + ": search field value(s) are incorrect");
            }

            if ( !valid ) {
                break;
            }
        }

        return valid;
    }

	private boolean convertPropValues(String convertMethodName, SearchCriterion search) {
		String[] strs = convertMethodName.split("\\.");
		if ( strs.length < 2 )
			return false;
		
		String className = TYPE_CONVERTER_PACKAGE_NAME +strs[0].trim();
		String methodName = strs[1].trim();
		
		Class<?> clazz = null;
		try {
			clazz = Class.forName(className);
		} catch (ClassNotFoundException e) {
			logger.error(e.getMessage());
			return false;
		}
		
		Method method = null;
		try {
			method = clazz.getMethod(methodName, String.class);
		} catch (NoSuchMethodException | SecurityException e) {
			logger.error(e.getMessage());
			return false;
		}

		Object[] values = search.propValues;
		int size = values.length;
		Object[] newValues = new Object[size];
		try {
			for(int i=0; i<size; i++ ) {
				newValues[i] = values[i]==null? null: method.invoke(clazz, values[i]);
			}
		} catch (IllegalAccessException | IllegalArgumentException
				| InvocationTargetException e) {
			logger.error(e.getMessage());
			return false;
		}
		
		search.propValues = newValues;
		
		return true;
		
	}
}
