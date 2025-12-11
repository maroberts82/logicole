package logicole.common.servers.business;

import com.fasterxml.jackson.databind.DeserializationFeature;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.general.search.*;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.search.filter.FilterElement;
import logicole.common.datamodels.search.filter.RequestFilter;
import logicole.common.datamodels.search.request.Aggregation;
import logicole.common.datamodels.search.request.SortField;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.general.util.string.StringUtil.EIncludeEmpty;
import org.apache.commons.lang3.ArrayUtils;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class SearchHelper {
    private static final String EMPTY_ARRAY_CRITERION_VALUE = "-empty-array-";
    private static final String EMPTY_ARRAY_QUERY_FORMAT = "{\"%s\": { $size: 0 }}, {\"%<s\": null}";
    private static final String NAME_OPERATION_CLAUSE_QUERY_FORMAT = "\"%s\": { $%s: [%s]}";
    private static final String OR_EMPTY_ARRAY_IN_QUERY_FORMAT = "$or: [%s, {%s}],";
    private static final String NULL_STRING = "null";

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private ILogger logger;

    public int getSearchResultLimit(String configValue) {
        return Integer.parseInt(configValue);
    }

    public Map<String, SearchCategory> getSearchCategoryMap(String configValue) {
        List<String> categories = StringUtil.convertCsvToList(configValue, EIncludeEmpty.No);
        Map<String, SearchCategory> categoryMap = new HashMap<>();

        if (!ListUtil.isEmpty(categories)) {
            String[] categoryItem = null;
            SearchCategory categoryObj;
            for (String category : categories) {
                categoryItem = category.trim().split(":");
                if (categoryItem.length >= 2) {
                    categoryObj = new SearchCategory();
                    categoryObj.name = categoryItem[1].trim();  // internal name
                    if (categoryItem.length == 3 && !StringUtil.isEmptyOrNull(categoryItem[2].trim()))
                        categoryObj.dataType = categoryItem[2].trim();
                    categoryMap.put(categoryItem[0].trim(), categoryObj);
                }
            }
        }

        return categoryMap;
    }

    public List<String> getSearchConfigValue(String configValue) {
        List<String> fields = StringUtil.convertCsvToList(configValue, EIncludeEmpty.No);
        if (fields == null)
            fields = new ArrayList<>(0);
        return fields;
    }

    @SuppressWarnings("rawtypes")
    public Class getCategoryDataType(String categoryName, Map<String, SearchCategory> categoryMap) {
        Class clazz = String.class;

        SearchCategory category = categoryMap.get(categoryName);

        if (category.dataType.equalsIgnoreCase("Boolean") || category.dataType.equalsIgnoreCase("Array-Boolean"))
            clazz = Boolean.class;
        else if (category.dataType.equalsIgnoreCase("Date") || category.dataType.equalsIgnoreCase("Array-Date"))
            clazz = Date.class;
        else if (category.dataType.equalsIgnoreCase("Integer") || category.dataType.equalsIgnoreCase("Array-Integer"))
            clazz = Integer.class;
        else if (category.dataType.equalsIgnoreCase("Long") || category.dataType.equalsIgnoreCase("Array-Long"))
            clazz = Long.class;
        else if (category.dataType.equalsIgnoreCase("Float") || category.dataType.equalsIgnoreCase("Array-Float"))
            clazz = Float.class;
        else if (category.dataType.equalsIgnoreCase("Double") || category.dataType.equalsIgnoreCase("Array-Double"))
            clazz = Double.class;

        return clazz;
    }

    public <T, U> List<T> convertFromDocument(List<Document> docs, Class<T> objectType, Class<U> parameterClazz) {
        List<T> rtnObjectList = new ArrayList<>();

        for (Document doc : docs) {
            String jsonStr = doc.toJson();
            String cleanJsonStr = "";
            try {
                cleanJsonStr = jsonStr.replaceAll("\\\"_id\\\"\\: \\{\\\"\\$oid\\\"\\: (\\\"[0-9 a-f A-F]+\\\")\\}", "\"id\"\\: $1")
                        .replaceAll("\\{\"\\$date\"\\: (-?[0-9]+)\\}", " $1")
                        .replaceAll("\\{\"\\$numberDecimal\"\\: \"(-?[0-9]+(\\.[0-9]+)?)\"\\}", " $1")
                        .replaceAll("\\{\"\\$numberLong\"\\: \"(-?[0-9]+)\"\\}", " $1");

                cleanJsonStr = handleArrayExpression(cleanJsonStr);

                if (parameterClazz == null)
                    rtnObjectList.add(jsonUtil.deserialize(cleanJsonStr, objectType, DeserializationFeature.READ_ENUMS_USING_TO_STRING));
                else
                    rtnObjectList.add(jsonUtil.deserialize(cleanJsonStr, objectType, parameterClazz, DeserializationFeature.READ_ENUMS_USING_TO_STRING));
            } catch (IOException e) {
                logger.error(String.format("SearchHelper.convertFromDocument: Unable to deserialize JSON string to an object of type %s - %s",
                        objectType.getName(), e.getMessage()));
                logger.error(String.format("  # jsonStr is %s", jsonStr));
                logger.error(String.format("  # cleaned jsonStr is %s", cleanJsonStr));
            }

        }
        return rtnObjectList;
    }

    private String handleArrayExpression(String cleanJsonStr) {
        String arrayPatternString = "(.*\"_id\": )(\\[.*\\])(.*)";
        Pattern pattern = Pattern.compile(arrayPatternString);
        Matcher matcher = pattern.matcher(cleanJsonStr);
        if (matcher.matches()) {
            String generatedId = createIdFromArrayValues(matcher.group(2));
            cleanJsonStr = matcher.group(1) + generatedId + matcher.group(3);
        }
        return cleanJsonStr;
    }

    private String createIdFromArrayValues(String arrayValueExpression) {
        arrayValueExpression = arrayValueExpression
                .replaceAll("\\[", "")
                .replaceAll("\\]", "")
                .replaceAll("\\\"", "")
                .replaceAll(", ", "_");
        arrayValueExpression = "\"" + arrayValueExpression + "\"";
        return arrayValueExpression;
    }


    public ESearchEngine getSearchEngine(String configValue) {
        if (configValue.equalsIgnoreCase(ESearchEngine.ELASTIC.displayText))
            return ESearchEngine.ELASTIC;
        else if (configValue.equalsIgnoreCase(ESearchEngine.MONGO.displayText))
            return ESearchEngine.MONGO;
        else
            return ESearchEngine.MONGO;
    }

    public <T> void parseSearchResult(List<Document> rtnDocs, Map<String, SearchCategory> facetCategoryMap, Class<T> objectType, SearchResult<T> searchResult) {
        Set<Entry<String, Object>> docs = rtnDocs.get(0).entrySet();
        for (Entry<String, Object> doc : docs) {
            if (SearchResult.RESULT_DOCUMENT_NAME.equals(doc.getKey())) {
                searchResult.results = convertFromDocument((List<Document>) doc.getValue(), objectType, null);
            } else if ("total".equals(doc.getKey())) {
                if (((List<Document>) doc.getValue()).size() > 0) {
                    searchResult.total = Long.valueOf(((List<Document>) doc.getValue()).get(0).get("count").toString());
                } else {
                    searchResult.total = (long) 0;
                }
            } else {
                SearchCategory category = new SearchCategory();
                category.name = doc.getKey();
                @SuppressWarnings("rawtypes")
                Class parameterClazz = getCategoryDataType(category.name, facetCategoryMap);
                category.dataType = parameterClazz.getSimpleName();
                category.values = convertFromDocument((List<Document>) doc.getValue(), SearchCategoryItem.class, parameterClazz);

                searchResult.aggregations.add(category);
            }
        }
    }

    public static String buildSearchText(String searchInput, List<String> searchFieldNames) {
        return buildSearchText(searchInput, searchFieldNames, null);
    }

    public static String buildSearchText(String searchInput, List<String> searchFieldNames, ISearchTextCallback searchTextCallback) {
        String trimmedSearchData = searchInput.trim();
        String escapedSearchString = StringUtil.escapeRegExSpecialCharacters(trimmedSearchData);
        StringTokenizer tokenizer = new StringTokenizer(escapedSearchString);

        String options = "i";
        String regexWords = "";
        String oneMatchStr = "";
        StringBuilder searchText = new StringBuilder();

        searchText.append("{$match: {$and:[");

        int tokenCount = tokenizer.countTokens();
        int i = 0;

        while (tokenizer.hasMoreTokens()) {
            regexWords = tokenizer.nextToken();
            oneMatchStr = "";

            for (String fieldName : searchFieldNames) {
                oneMatchStr += buildSearchTextForFieldValue(fieldName, regexWords, options);
            }

            if (Objects.nonNull(searchTextCallback)) {
                List<FieldNameValue> additionalCriteria = searchTextCallback.onBuildingTextSearchForWord(regexWords);
                if (Objects.nonNull(additionalCriteria)) {
                    for (FieldNameValue additionalField : additionalCriteria) {
                        oneMatchStr += buildSearchTextForFieldValue(additionalField.fieldName, additionalField.value, options);
                    }
                }
            }

            oneMatchStr = oneMatchStr.substring(0, oneMatchStr.lastIndexOf(','));

            oneMatchStr = "{ $or" + ": [ " + oneMatchStr + "] }";
            if (++i < tokenCount)
                searchText.append(oneMatchStr + ",");
            else
                searchText.append(oneMatchStr);
        }

        searchText.append("]}}");

        return searchText.toString();
    }

    public static String buildSearchTextForFieldValue(String fieldName, String regexWords, String options) {
        String oneMatchStr;
        if (fieldName.endsWith("Integer") && NumberUtil.canParseInteger(regexWords)) {
            if (fieldName.endsWith(":Integer")) {
                fieldName = fieldName.substring(0, fieldName.length() - ":Integer".length());
            }
            oneMatchStr = "{\"" + fieldName.trim() + "\": " + Integer.valueOf(regexWords) + "},";
        } else {
            oneMatchStr = "{\"" + fieldName.trim() + "\": " + "{ $regex: /" + regexWords + "/" + options + "} },";
        }
        return oneMatchStr;
    }

    public static String buildSearchTextUsingPhrase(String searchInput, List<String> searchFieldNames) {
        String trimmedSearchData = searchInput.trim();
        String regexWords = StringUtil.escapeRegExSpecialCharacters(trimmedSearchData);
        String options = "i";
        StringBuilder searchText = new StringBuilder();

        searchText.append("{$match: {$and:[");
        searchText.append("{ $or: [ ");

        for (String fieldName : searchFieldNames) {
            boolean isInteger = fieldName.endsWith("Integer") && NumberUtil.canParseInteger(regexWords);
            searchText.append("{\"" + fieldName.trim() + "\": ");

            if (isInteger) {
                searchText.append(Integer.valueOf(regexWords));
                searchText.append("},");
            } else {
                searchText.append("{ $regex: /");
                searchText.append(regexWords);
                searchText.append("/");
                searchText.append(options);
                searchText.append("}},");
            }
        }

        searchText.deleteCharAt(searchText.length() - 1);
        searchText.append("]}");
        searchText.append("]}}");

        return searchText.toString();
    }

    public static String getSearchCriteria(SearchInput searchInput, Map<String, SearchCategory> categoryMap) {
        return getSearchCriteria(searchInput, categoryMap, null);
    }

    public static String getSearchCriteria(SearchInput searchInput, Map<String, SearchCategory> categoryMap, ILogger logger) {
        String criteria = "";
        List<String> unmappedProperties = new ArrayList<>();

        if (!ListUtil.isEmpty(searchInput.searchCriteria)) {
            SearchCategory category;
            String operation;
            for (SearchCriterion criterion : searchInput.searchCriteria) {
                category = categoryMap.get(criterion.propName.trim());
                String internalName = null;
                if (Objects.nonNull(category)) {
                    internalName = category.name;
                } else {
                    unmappedProperties.add(criterion.propName);
                }
                if (!StringUtil.isEmptyOrNull(internalName) && criterion.propValues != null) {
                    operation = criterion.method.trim();
                    switch (operation) {
                        case SearchCriterion.SEARCH_METHOD_IN:
                        case SearchCriterion.SEARCH_METHOD_NOT_IN: {
                            String inClause = "";
                            boolean isEmptyArraySearchNeeded = false;
                            for (Object value : criterion.propValues) {
                                String criterionValue = getCriterionValue(value, category.dataType);
                                if (EMPTY_ARRAY_CRITERION_VALUE.equalsIgnoreCase(criterionValue)) {
                                    isEmptyArraySearchNeeded = true;
                                    if (category.dataType.startsWith("Array-String") && StringUtil.isEmptyOrNull((String) value)) {
                                        inClause += "null, '', ";
                                    } else {
                                        inClause += ",";
                                    }
                                } else if (NULL_STRING.equalsIgnoreCase(criterionValue)) {
                                    inClause += "null, '', ";
                                } else {
                                    inClause += criterionValue + ", ";
                                }
                            }

                            inClause = inClause.substring(0, inClause.lastIndexOf(','));
                            if (!StringUtil.isEmptyOrNull(category.customizedBson)) {
                                criteria += String.format(category.customizedBson, inClause) + ", ";
                            } else {
                                criteria = getInQueryCriteria(criteria, operation, internalName, inClause, isEmptyArraySearchNeeded);
                            }
                            break;
                        }
                        case SearchCriterion.SEARCH_METHOD_LESS_THAN:
                        case SearchCriterion.SEARCH_METHOD_LESS_EQUAL:
                        case SearchCriterion.SEARCH_METHOD_GREAT_THAN:
                        case SearchCriterion.SEARCH_METHOD_EQUAL:
                        case SearchCriterion.SEARCH_METHOD_GREAT_EQUAL: {
                            criteria += "\"" + internalName + "\": " + "{ $" + operation + ": " + getCriterionValue(criterion.propValues[0], category.dataType) + " },";
                            break;
                        }
                        case SearchCriterion.SEARCH_METHOD_BETWEEN: {
                            if (criterion.propValues[0] != null && criterion.propValues[1] != null)
                                criteria += "\"" + internalName + "\": " + "{ " +
                                        "$" + SearchCriterion.SEARCH_METHOD_GREAT_EQUAL + ": " + getCriterionValue(criterion.propValues[0], category.dataType) + ", " +
                                        "$" + SearchCriterion.SEARCH_METHOD_LESS_EQUAL + ": " + getCriterionValue(criterion.propValues[1], category.dataType) +
                                        " },";
                            break;
                        }
                        case SearchCriterion.SEARCH_METHOD_REGEX: {
                            if (criterion.propValues[0] != null && category.dataType != null) {
                                criteria += "\"" + internalName + "\": " + "{ $" + operation + ": " + getCriterionValue(criterion.propValues[0], category.dataType) + " },";
                            }
                            break;
                        }
                        case SearchCriterion.SEARCH_METHOD_EXISTS: {
                            criteria += "\"" + internalName + "\": {$exists: true}, ";
                            break;
                        }
                        case SearchCriterion.CUSTOM_BSON_ONLY: {
                            criteria += category.customizedBson + ",";
                            break;
                        }

                        default:
                            break;
                    }
                }
            }

            if (criteria.contains(",")) {
                criteria = criteria.substring(0, criteria.lastIndexOf(','));
            }

            if ((Objects.nonNull(logger)) && (Objects.nonNull(unmappedProperties)) && (!unmappedProperties.isEmpty())) {
                logger.error("SearchHelper.getSearchCriteria: The following searchInput property names were not found in category map (xxxxTextSearchCriteriaFields): " +
                        String.join(",", unmappedProperties));
            }
        }

        return criteria;
    }

    private static String getInQueryCriteria(String criteria, String operation, String internalName, String inClause, boolean isEmptyArraySearchNeeded) {
        String inQuery = String.format(NAME_OPERATION_CLAUSE_QUERY_FORMAT, internalName, operation, inClause);
        if (isEmptyArraySearchNeeded) {
            String arrayName = getArrayFieldName(internalName);
            if (inClause.startsWith(",")) {
                inClause = inClause.substring(1);
            }
            String emptyArrayQuery = String.format(EMPTY_ARRAY_QUERY_FORMAT, arrayName);
            boolean orClauseNeeded = !StringUtil.isBlankOrNull(inClause);
            if (orClauseNeeded) {
                criteria += String.format(OR_EMPTY_ARRAY_IN_QUERY_FORMAT, emptyArrayQuery, inQuery);
            } else {
                criteria += String.format("$or: [%s],", emptyArrayQuery);
            }
        } else {
            criteria += inQuery + ",";
        }
        return criteria;
    }

    public static String getCriterionValue(Object value, String dataType) {
        String val = "";

        if (value != null) {
            if (dataType.equalsIgnoreCase("Boolean")) {
                if (value instanceof String) {
                    if (SearchCriterion.STATUS_ACTIVE.equalsIgnoreCase((String) value)) {
                        val += Boolean.TRUE;
                    } else if (SearchCriterion.STATUS_INACTIVE.equalsIgnoreCase((String) value)) {
                        val += Boolean.FALSE;
                    } else {
                        val += Boolean.TRUE + ", " + Boolean.FALSE;
                    }
                } else if (Boolean.FALSE == value) {
                    val += Boolean.FALSE + ", " + null;
                }
            } else if (dataType.equalsIgnoreCase("String")) {
                if (StringUtil.isEmptyOrNull((String) value))
                    val = "null, \"\"";
                else
                    val = "\"" + value + "\"";
            }
            //TODO
            else if (dataType.equalsIgnoreCase("Date") && value instanceof String) {
                val = "ISODate(\"" + value + "\")";
            } else if (dataType.equalsIgnoreCase("NumberDecimal") && value instanceof String) {
                val = "NumberDecimal(\"" + value + "\")";
            } else if ("Array-String".equalsIgnoreCase(dataType)) {
                if (StringUtil.isEmptyOrNull((String) value)) {
                    val = EMPTY_ARRAY_CRITERION_VALUE;
                } else {
                    val = "\"" + value + "\"";
                }
            } else if (dataType.toLowerCase(Locale.ENGLISH).startsWith("array-")) {
                if (StringUtil.isEmptyOrNull((String) value)) {
                    val = EMPTY_ARRAY_CRITERION_VALUE;
                } else {
                    val = "\"" + value + "\"";
                }
            } else if ("ObjectId".equalsIgnoreCase(dataType)) {
                if (StringUtil.isEmptyOrNull((String) value))
                    val = "null, \"\"";
                else
                    val = "ObjectId('" + value + "')";
            }

            if (val.isEmpty())
                val += value;
        }
        return val;
    }

    public static String buildFacetCategories(Map<String, SearchCategory> categoryMap) {
        StringBuilder categories = new StringBuilder();
        for (Entry<String, SearchCategory> category : categoryMap.entrySet()) {
            if (!StringUtil.isEmptyOrNull(category.getValue().customizedBson))
                categories.append("\"" + category.getKey() + "\": [" + category.getValue().customizedBson + "],");
            else if (category.getValue().dataType.startsWith("Array-String"))
                categories.append("\"" + category.getKey() + "\": [" + "{$unwind: { path: \"$" + category.getValue().name + "\", preserveNullAndEmptyArrays: true }}," + "{ $sortByCount: {$ifNull: [\"$" + category.getValue().name + "\", \"\"]}} ],");
            else if (category.getValue().dataType.startsWith("Array-"))
                categories.append("\"" + category.getKey() + "\": [" + "{$unwind: { path: \"$" + getArrayFieldName(category.getValue().name) + "\", preserveNullAndEmptyArrays: true }}," + "{ $sortByCount: \"$" + category.getValue().name + "\" } ],");
            else if (category.getValue().dataType.equalsIgnoreCase("Double"))
                categories.append("\"" + category.getKey() + "\": [ { $sortByCount: {$trunc: \"$" + category.getValue().name + "\" }} ],");
            else if (category.getValue().dataType.equalsIgnoreCase("String"))
                categories.append("\"" + category.getKey() + "\": [ { $sortByCount: {$ifNull: [\"$" + category.getValue().name + "\", \"\"]}}],");
            else
                categories.append("\"" + category.getKey() + "\": [ { $sortByCount: \"$" + category.getValue().name + "\" } ],");
        }

        return categories.toString();
    }

    private static String getArrayFieldName(String fieldName) {
        String[] parts = fieldName.split("\\.");
        parts = ArrayUtils.remove(parts, parts.length - 1);
        String arrayFieldName = String.join(".", parts);
        return arrayFieldName;
    }

    public static String buildSortFields(List<String> fieldList) {
        StringBuilder fields = new StringBuilder();

        fields.append("{");
        if (!ListUtil.isEmpty(fieldList)) {
            String[] item = null;

            String formatRegx = "^\\\".+\\\"\\:-?\\d$";
            for (String field : fieldList) {
                if (field.trim().matches(formatRegx)) {
                    fields.append(field.trim() + ",");
                } else {
                    item = field.trim().split(":");
                    if (item != null && item.length == 2) {
                        fields.append("\"" + item[0].trim() + "\":" + item[1].trim() + ",");
                    }
                }
            }

        }

        fields.append("}");
        return fields.toString();
    }

    public static String buildProjectFields(List<String> fieldList) {
        StringBuilder fields = new StringBuilder();

        if (!ListUtil.isEmpty(fieldList)) {
            for (String field : fieldList) {
                fields.append("\"" + field.trim() + "\":1,");
            }
        }

        String projectFields = fields.toString();
        if (projectFields.contains(","))
            projectFields = projectFields.substring(0, projectFields.lastIndexOf(','));

        return projectFields;
    }

    public void populateFilterFieldUsingCategoryName
            (List<RequestFilter> requestFilters, Map<String, SearchCategory> facetCategories) {
        for (RequestFilter requestFilter : requestFilters) {
            for (FilterElement filterElement : requestFilter.fieldValues) {
                SearchCategory category = facetCategories.get(filterElement.field);
                filterElement.field = category.name;
            }
        }
    }

    public List<Aggregation> createElasticAggregations(Map<String, SearchCategory> aggregations, int size) {
        List<Aggregation> aggregationList = new ArrayList<>();

        for (Map.Entry<String, SearchCategory> aggregation : aggregations.entrySet()) {
            Aggregation newAggregation = new Aggregation();
            newAggregation.name = aggregation.getKey();
            newAggregation.field = aggregation.getValue().name;
            newAggregation.order = "asc";
            newAggregation.size = size;
            aggregationList.add(newAggregation);
        }

        return aggregationList;
    }

    public List<SortField> createElasticSortFields(List<String> sortFields) {
        List<SortField> newSortFields = new ArrayList<>();

        for (String sortField : sortFields) {
            SortField newSortField = new SortField();
            String[] sortFieldAndOrder = sortField.split(":");

            if (sortFieldAndOrder.length == 2) {
                newSortField.fieldName = sortFieldAndOrder[0];
                newSortField.sortOrder = "1".equals(sortFieldAndOrder[1]) ? "asc" : "desc";
            }

            newSortFields.add(newSortField);
        }

        return newSortFields;
    }

    public String buildContainsRegex(String valueToFind) {
        return ".*" + valueToFind + ".*";
    }

    public void includeAncestrySearchCriteria(String userNodeId, SearchInput searchInput) {

        if (searchInput == null) {
            searchInput = new SearchInput();
        }

        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        if (StringUtil.isEmptyOrNull(userNodeId)) {
            throw new ApplicationException("Unable to locate user's organization");
        }

        if (!OrganizationConstants.isRootOrDevUser(userNodeId)) {
            SearchCriterion searchCriterion = new SearchCriterion();
            searchCriterion.propName = "ancestry";
            searchCriterion.method = SearchCriterion.SEARCH_METHOD_REGEX;
            List<Object> objects = new ArrayList<>();
            objects.add(buildContainsRegex(userNodeId));
            searchCriterion.propValues = objects.toArray();
            if (searchInput.searchCriteria == null) {
                searchInput.searchCriteria = new ArrayList<>();
            }
            searchInput.searchCriteria.add(searchCriterion);
        }
    }

    public void includeEventEMicroserviceCriteria(EMicroservice eMicroservice, SearchInput searchInput) {
        if (eMicroservice == null || !Arrays.asList(EMicroservice.values()).contains(eMicroservice)) {
            return;
        }

        if (searchInput == null) {
            searchInput = new SearchInput();
        }

        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        SearchCriterion searchCriterion = new SearchCriterion();
        searchCriterion.propName = "microservice";
        searchCriterion.method = SearchCriterion.SEARCH_METHOD_IN;
        List<String> objects = new ArrayList<>();
        objects.add(eMicroservice.name());
        searchCriterion.propValues = objects.toArray();
        searchInput.searchCriteria.add(searchCriterion);
    }

    public void includeHigherOrgsSearchCriteria(SearchInput searchInput, String currentNodeId, String
            currentNodeAncestry) {

        if (searchInput == null) {
            searchInput = new SearchInput();
        }

        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        if (StringUtil.isEmptyOrNull(currentNodeId)) {
            throw new ApplicationException("Unable to locate user's organization");
        }

        if (!OrganizationConstants.isRootOrDevUser(currentNodeId)) {

            List<String> userNodeAncestorIds = new ArrayList<>();

            if (!StringUtil.isEmptyOrNull(currentNodeAncestry)) {
                userNodeAncestorIds = StringUtil.convertCsvToList(currentNodeAncestry, StringUtil.EIncludeEmpty.No);
            }

            if (!userNodeAncestorIds.isEmpty()) {
                SearchCriterion searchCriterion = new SearchCriterion();
                searchCriterion.propName = "managedByNodeRefId";
                searchCriterion.method = SearchCriterion.SEARCH_METHOD_IN;
                searchCriterion.propValues = userNodeAncestorIds.toArray();
                if (searchInput.searchCriteria == null) {
                    searchInput.searchCriteria = new ArrayList<>();
                }
                searchInput.searchCriteria.add(searchCriterion);
            }
        }
    }

    public static <T> Document createSearchCriteriaMatch(AggregateSearch<T> aggregateSearch) {
        String criteria = getSearchCriteria(aggregateSearch.searchInput, aggregateSearch.criteriaMap);
        criteria = "\"_metadata.isDeleted\":{ $in: [null, false] }, " + criteria;
        return Document.parse("{ $match: {" + criteria + "}}");
    }

    public static <T> Document createSearchInputDocument(AggregateSearch<T> aggregateSearch) {
        Document searchInputDocument = null;

        if (!StringUtil.isEmptyOrNull(aggregateSearch.searchInput.searchText)) {
            String searchText;

            if (aggregateSearch.isPhraseUsedInTextSearch) {
                searchText = buildSearchTextUsingPhrase(aggregateSearch.searchInput.searchText, aggregateSearch.searchFieldNames);
            } else {
                searchText = buildSearchText(aggregateSearch.searchInput.searchText, aggregateSearch.searchFieldNames);
            }

            searchInputDocument = Document.parse(searchText);
        }

        return searchInputDocument;
    }

    public static <T> List<Document> createProjectionDocuments(AggregateSearch<T> aggregateSearch) {
        List<Document> documents = new ArrayList<>();

        if (!ListUtil.isEmpty(aggregateSearch.projection)) {
            documents.add(createDocumentForProjection(aggregateSearch.projection));
        } else {
            documents.addAll(createDocumentProjectionForEntireDocument());
        }

        return documents;
    }

    public static Document createDocumentForProjection(List<String> projection) {
        return Document.parse("{ $project: {" + buildProjectFields(projection) + "}}");
    }

    public static List<Document> createDocumentProjectionForEntireDocument() {
        List<Document> documents = new ArrayList<>();
        documents.add(Document.parse("{$group: {_id: { _id: '$_id'}, 'doc': { '$first': '$$ROOT' }}}"));
        documents.add(Document.parse("{$replaceRoot: { 'newRoot':  '$doc' } }"));
        return documents;
    }

    public static <T> Document createSortDocument(AggregateSearch<T> aggregateSearch) {
        Document sortDocument = new Document();

        if (!ListUtil.isEmpty(aggregateSearch.sort)) {
            sortDocument = Document.parse("{ $sort: " + SearchHelper.buildSortFields(aggregateSearch.sort) + " }");
        }

        return sortDocument;
    }

    public static <T> Document createFacetDocument(AggregateSearch<T> aggregateSearch) {
        Integer offset = aggregateSearch.searchInput.resultSetOffset;
        Integer setSize = aggregateSearch.searchInput.resultSetSize;
        int limit = aggregateSearch.limit;
        StringBuilder facet = new StringBuilder("{$facet: {");

        if (aggregateSearch.facetCategoryMap != null
                && !aggregateSearch.facetCategoryMap.isEmpty()) {
            facet.append(buildFacetCategories(aggregateSearch.facetCategoryMap));
        }

        facet.append("'total': [{$count: 'count'}],");
        facet.append("'results': [{$match: {}},");

        if (offset != null && setSize != null) {
            limit = setSize < limit ? setSize : limit;
            facet.append("{$skip: ").append(offset).append(" },");
        }

        facet.append("{$limit: ").append(limit).append("}");
        facet.append("]}}");

        return Document.parse(facet.toString());
    }

    public static Long getCountFromDocuments(List<Document> documents) {
        long count = 0L;
        Document facets = documents.get(0);
        List<Document> total = getDocumentsByNameFromDocument(facets, "total");

        if (!total.isEmpty()) {
            count = Long.parseLong(total.get(0).get("count").toString());
        }

        return count;
    }

    public <
            T> List<SearchCategory> getAggregationsFromDocuments(AggregateSearch<T> aggregateSearch, List<Document> documents) {
        Document facets = documents.get(0);
        List<SearchCategory> aggregations = new ArrayList<>();

        for (Entry<String, Object> facet : facets.entrySet()) {
            if (!SearchResult.RESULT_DOCUMENT_NAME.equals(facet.getKey())
                    && !"total".equals(facet.getKey())) {
                SearchCategory category = new SearchCategory();
                category.name = facet.getKey();
                Class parameterClazz = getCategoryDataType(category.name, aggregateSearch.facetCategoryMap);
                category.dataType = parameterClazz.getSimpleName();
                category.values = convertFromDocument(convertToDocumentList(facet.getValue()), SearchCategoryItem.class, parameterClazz);
                aggregations.add(category);
            }
        }

        return aggregations;
    }

    public <T> List<T> getResultsFromDocuments(List<Document> documents, Class<T> clazz) {
        Document facets = documents.get(0);
        List<Document> results = getDocumentsByNameFromDocument(facets, SearchResult.RESULT_DOCUMENT_NAME);
        return convertFromDocument(results, clazz, null);
    }

    private static List<Document> getDocumentsByNameFromDocument(Document document, String name) {
        return convertToDocumentList(document.get(name));
    }

    private static List<Document> convertToDocumentList(Object documentsObject) {
        List<Document> documents = new ArrayList<>();

        if (documentsObject instanceof List) {
            documents = (List<Document>) documentsObject;
        }

        return documents;
    }
}
