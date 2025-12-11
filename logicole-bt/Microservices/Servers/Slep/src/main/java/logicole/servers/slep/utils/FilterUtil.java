package logicole.servers.slep.utils;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.commons.lang3.StringUtils;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import org.bson.types.ObjectId;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

import javassist.Modifier;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SearchCriterion;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;


@ApplicationScoped
public class FilterUtil {
	@Inject
	private ILogger logger;

	private static final List<Class<?>> NOT_EMBEDDED = Arrays.asList(
	        Boolean.class, Date.class, Number.class, String.class, MonetaryValue.class, ObjectId.class);


    public <T> List<T> filterList(Class<T> clazz,  APIFetchListFilter filter, List<T> uList) {
    	if (ListUtil.isEmpty(uList))
    		return uList;
    	
		Predicate<T> predicate = buildPredicate(clazz, filter);
		if ( predicate == null ) {
			return uList;
		}
		else
			return uList.stream().filter( predicate ).collect(Collectors.<T>toList());
	}
    
	private <T> Predicate<T> buildPredicate(Class<T> clazz,  APIFetchListFilter filter) {
		Predicate<T> constrains = null;
		if ( filter.hasSearchCriteria() ) {
			Predicate<T> criteria = null;
			for ( SearchCriterion search : filter.searchCriteria ) {
				criteria = createCriteria(clazz, search);
				if ( criteria != null ) {
					if (  constrains == null )
						constrains = criteria;
					else
						constrains = constrains.and(criteria);
				}
			}
		}
		
		return constrains;
	}
	
	private <T> Predicate<T> createCriteria(Class<T> clazz, SearchCriterion search) {
		String method = search.method;
		String propName =  search.propName;

		if ( StringUtil.isEmptyOrNull(propName)) {
			return null;
		}
		
		Object[] propValues = search.propValues;
        if ( propValues == null || propValues.length < 1 ) {
            return null;
        }

		List<Field> fieldChain = getFieldChain(clazz, propName);
		
		if ( ListUtil.isEmpty(fieldChain) ) {
		    List<Method> methodChain = getMethodChain(clazz, propName);
		    
		    if ( ListUtil.isEmpty(methodChain) ) {
	            return null;
	        }
		    
		    return createPredicate(method, methodChain, search, propValues);
		}
		
		
		return createPredicate(method, fieldChain, search, propValues);
	}
	
	private <T> Predicate<T> createPredicate(
            String method, List<? extends AccessibleObject> accessChain, SearchCriterion search, Object[] propValues
    ) {
        
        Predicate<T> predicate = null;
        
        switch ( method ) {
            case SearchCriterion.DEFAULT_SEARCH_METHOD_BETWEEN :
                predicate = predicateGreatThanEqual( accessChain, propValues[0]);
                predicate.and(predicateLessThanEqual(accessChain, propValues[1]));
                break;
            case SearchCriterion.DEFAULT_SEARCH_METHOD_EQUAL: 
                predicate = getEqualPredicate(accessChain, propValues, search, "^", "$");
                break;
            case SearchCriterion.DEFAULT_SEARCH_METHOD_START_WITH: 
                predicate = getEqualPredicate(accessChain, propValues, search, "^", "");
                break;
            case SearchCriterion.DEFAULT_SEARCH_METHOD_END_WITH: 
                predicate = getEqualPredicate(accessChain, propValues, search, "", "$");
                break;
            case SearchCriterion.DEFAULT_SEARCH_METHOD_LIKE : 
                predicate =  getContainPredicate(accessChain, propValues, search);
                break;
            case SearchCriterion.DEFAULT_SEARCH_METHOD_IN:
                predicate = predicateContains( accessChain, propValues, search.include);
                break;
            case SearchCriterion.DEFAULT_SEARCH_METHOD_LESS_THAN:
                predicate = predicateLessThan( accessChain, propValues[0]);
                break;
            case SearchCriterion.DEFAULT_SEARCH_METHOD_LESS_EQUAL:
                predicate = predicateLessThanEqual( accessChain, propValues[0]);
                break;
            case SearchCriterion.DEFAULT_SEARCH_METHOD_GREAT_THAN:  
                predicate = predicateGreatThan( accessChain, propValues[0]);
                break;
            case SearchCriterion.DEFAULT_SEARCH_METHOD_GREAT_EQUAL: 
                predicate = predicateGreatThanEqual( accessChain, propValues[0]);
                break;
                
            default:
                break;
        }
        
        return predicate;
    }
	
	private <T> Predicate<T> getContainPredicate(List<? extends AccessibleObject> accessChain, Object[] propValues, SearchCriterion search) {
		Object[] modifiedValues = new Object[propValues.length];
		if ( propValues instanceof String[] ) {
			for (int i=0; i<propValues.length; i++ ) {
				if ( search.caseSensitive ) {
					modifiedValues[i] = Pattern.compile((String)propValues[i]);
				}
				else {
					modifiedValues[i] = Pattern.compile((String)propValues[i], Pattern.CASE_INSENSITIVE);
				}
			}
		}
		else {
			modifiedValues = propValues;
		}
		return predicateContains( accessChain, modifiedValues, search.include);
	}
	
	private <T> Predicate<T> getEqualPredicate(List<? extends AccessibleObject> accessChain, Object[] propValues, SearchCriterion search, String startStr, String endStr) {
		Object modifiedVal = null;

		if ( propValues[0] instanceof String ) {
			if ( search.caseSensitive ) {
				modifiedVal = Pattern.compile(startStr + propValues[0] + endStr);
			}
			else {
				modifiedVal = Pattern.compile(startStr + propValues[0] + endStr, Pattern.CASE_INSENSITIVE);
			}
		}
		else {
			modifiedVal =  propValues[0];
		}
		return predicateEqual( accessChain, modifiedVal, search.include);
	}
	
	
	private <T> Predicate<T> predicateLessThan(List<? extends AccessibleObject> accessChain, Object val ) {
		return classObj -> {
			Object value = getValue(classObj, accessChain);
			if ( value instanceof Comparable ) {
				return ((Comparable)value).compareTo(val) < 0;
			}
			else {
				return false;
			}
		};
	}
	
	private <T> Predicate<T> predicateLessThanEqual(List<? extends AccessibleObject> accessChain, Object val ) {
		return classObj -> {
			Object value = getValue(classObj, accessChain);
			if ( value instanceof Comparable ) {
				return ((Comparable)value).compareTo(val) <= 0;
			}
			else {
				return false;
			}
		};
	}
	
	private <T> Predicate<T> predicateGreatThan(List<? extends AccessibleObject> accessChain, Object val ) {
		return classObj -> {
			Object value = getValue(classObj, accessChain);
			if ( value instanceof Comparable ) {
				return ((Comparable)value).compareTo(val) > 0;
			}
			else {
				return false;
			}
		};
	}
	
	private <T> Predicate<T> predicateGreatThanEqual( List<? extends AccessibleObject> accessChain, Object val ) {
		return classObj -> {
			Object value = getValue(classObj, accessChain);
			if ( value instanceof Comparable ) {
				return ((Comparable)value).compareTo(val) >= 0;
			}
			else {
				return false;
			}
		};
	}

		
	private <T> Predicate<T> predicateContains( List<? extends AccessibleObject> accessChain, Object[] val, boolean include ) {
		return classObj -> {
			Object value = getValue(classObj, accessChain);
			if ( val != null && val.length > 0 ) {
				boolean rtn = Arrays.asList(val).contains(value);
				if ( include )
					return rtn;
				else
					return !rtn;
			}
			else {
				return false;
			}
		};
	}

	private <T> Predicate<T> predicateEqual( List<? extends AccessibleObject> accessChain, Object val, boolean isEqual ) {
		return classObj -> {
			Object value = getValue(classObj, accessChain);
			if ( isEqual ) {
				return (val != null && val.equals(value)) || val == value;
			}
			else {
				return (value != null && !value.equals(val)) || value != val;
			}
		};
	}
	
	private Object getValue(Object rootObj,  List<? extends AccessibleObject> accessChain ) {
		Object tmpObj = rootObj;
		Object value = null;
		for ( AccessibleObject accessObj : accessChain ) {
			if ( tmpObj == null ) {
				value = null;
			}
			else {
		        try {
		            if (accessObj instanceof Field) {
		                value = ((Field)accessObj).get(tmpObj);
		            }
		            else if (accessObj instanceof Method) {
		                value = ((Method)accessObj).invoke(tmpObj);
		            }
		            
		            tmpObj = value;
		        } catch (Exception e) {
                    logger.error(e.getMessage());
                    value = null;
                }
			}
			
			if ( value == null )
				break;
		}
		
		return value;
	}
	
	private List<Field> getFieldChain(Class<?>topClass, String fieldName) {
	    Field[] topFields = topClass.getFields();
	    
	    String[] hfieldList  = fieldName.split("\\.");
	    List<Field> fieldChain = new ArrayList<>();
	    Field[] allFields = topFields;
	    Class<?> tmpClass = topClass;
	    
	    for ( String hfield: hfieldList ) {
	        boolean found = false;
	        for (Field field : allFields) {
	            if ( field.getName().equals(hfield) ) {
	                fieldChain.add(field);
	                found = true;
	                tmpClass = field.getType();
	                allFields = tmpClass.getFields();
	                break;
	            }
	        }
	        
	        if ( !found ) {
                return Collections.emptyList();
            }
	    }
	    
	    return fieldChain;
	}
	
	private List<Method> getMethodChain(Class<?>topClass, String field) {
		Method[] topMethods = topClass.getMethods();

		String[] hfieldList  = field.split("\\.");
		List<Method> methodChain = new ArrayList<>();
		Method[] allMethods = topMethods;
		Class<?>  tmpClass = topClass;
		
		for ( String hfield : hfieldList ) {
			boolean found = false;
			String methodName = "get" + StringUtils.capitalize(hfield);
			for (Method method : allMethods) {
				if (method.getName().equals(methodName)) {
					methodChain.add(method);
					found = true;
					tmpClass = method.getReturnType();
					allMethods = tmpClass.getMethods();
					break;
				}
			}
		
			if ( !found ) {
				logger.error("failed to convert to Json object: cannot find the method " + methodName + " in class " + tmpClass.getName());
				return Collections.emptyList();
			}
		}
		
		return methodChain;
	}

	public static Map<String, String> createFilterMap(Class<?> clazz) throws ApplicationException {
        Map<String, String> acceptableFields = new HashMap<>();

        addAcceptableFields(clazz.getDeclaredFields(), acceptableFields, null, null);
        addAcceptableSetters(clazz, acceptableFields, null, null);

        return acceptableFields;
    }

	private static void addAcceptableFields(Field[] fields, Map<String, String> acceptableFields, String propPrefix, String fieldPrefix) throws ApplicationException {
        for (int idx=0; idx<fields.length; idx++) {

            boolean isFieldAcceptable = Modifier.isPublic(fields[idx].getModifiers()) &&
                                        fields[idx].getAnnotation(JsonIgnore.class)==null &&
                                        fields[idx].getAnnotation(BsonIgnore.class)==null;

            if (isFieldAcceptable) {
                addAcceptableField(fields[idx], acceptableFields, propPrefix, fieldPrefix);
            }
        }
    }

    private static void addAcceptableField(Field field, Map<String, String> acceptableFields, String propPrefix, String fieldPrefix) throws ApplicationException {
        JsonProperty prop = field.getAnnotation(JsonProperty.class);
        String propName = prop==null? field.getName() : prop.value();

        Class<?> fieldType = field.getType();

        if ( field.getAnnotation(JsonUnwrapped.class)!=null ) {
            Field[] childFields = fieldType.getDeclaredFields();
            String newFieldPrefix = joinPrefix(propName, fieldPrefix);

            addAcceptableFields(childFields, acceptableFields, propPrefix, newFieldPrefix);
            addAcceptableSetters(fieldType, acceptableFields, propPrefix, newFieldPrefix);

        } else if ( isEmbeddedObject(fieldType) ) {
            if ( List.class.isAssignableFrom(fieldType) ) {
                fieldType = (Class<?>)((ParameterizedType)field.getGenericType()).getActualTypeArguments()[0];
            }

            Field[] childFields = fieldType.getDeclaredFields();
            String newFieldPrefix = joinPrefix(field.getName(), fieldPrefix);
            String newPropPrefix = joinPrefix(propName, propPrefix);

            addAcceptableFields(childFields, acceptableFields, newPropPrefix, newFieldPrefix);
            addAcceptableSetters(fieldType, acceptableFields, newPropPrefix, newFieldPrefix);

        } else {
            addAcceptableProperty(propPrefix, propName, fieldPrefix, field.getName(), fieldType, acceptableFields);
        }
    }

    private static void addAcceptableSetters(Class<?> clazz, Map<String, String> acceptableFields, String propPrefix, String fieldPrefix) throws ApplicationException {

        PropertyDescriptor[] descriptors;
        try {
            descriptors = Introspector.getBeanInfo(clazz).getPropertyDescriptors();
        } catch (IntrospectionException e) {
            throw new ApplicationException(e.getMessage());
        }

        for (int idx=0; idx<descriptors.length; idx++) {
            Method writter = descriptors[idx].getWriteMethod();

            if (writter==null || writter.getAnnotation(JsonIgnore.class)!=null) {
                continue;
            }

            JsonProperty prop = writter.getAnnotation(JsonProperty.class);
            String propName = prop==null? descriptors[idx].getDisplayName() : prop.value();

            addAcceptableProperty(propPrefix, propName, fieldPrefix,
                    descriptors[idx].getDisplayName(), descriptors[idx].getPropertyType(), acceptableFields);
        }
    }

    private static void addAcceptableProperty(
            String propPrefix, String propName, String fieldPrefix,
            String fieldName, Class<?> fieldType, Map<String, String> acceptableFields) {

        StringBuilder mapping = new StringBuilder( joinPrefix(fieldName, fieldPrefix) );

        if ( fieldType.isAssignableFrom(Date.class) ) {
            mapping.append(":DateUtil.convertStrToDate");

        } else if ( fieldType.isAssignableFrom(Double.class) ) {
            mapping.append(":NumberUtil.convertStrToDouble");

        }

        // fully qualified JSON Path
        if (propPrefix!=null) {
            acceptableFields.put( joinPrefix(propName, propPrefix), mapping.toString() );
        }
        
        // allow field (no prefix)
        acceptableFields.computeIfAbsent(propName, k->mapping.toString() );
    }

    private static boolean isEmbeddedObject(Class<?> clazz) {
        return  !clazz.isPrimitive() && NOT_EMBEDDED.stream().noneMatch( c->c.isAssignableFrom(clazz) );
    }

    private static String joinPrefix(String str, String prefix) {
        return prefix==null? str : prefix + "." + str;
    }
}
