package logicole.servers.abi.dao;

import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.BusinessSummary;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.general.search.SimpleSearchResult;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.dao.item.ItemDao;
import org.bson.BsonInt32;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.lang.reflect.Field;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Dependent
public class BusinessDao extends BaseAbiDao<Business> {
    private static final String COLLECTION_NAME = "Business";
    private static final String ID_FIELD = "_id";
    private static final String BUSINESS_NAME_FIELD = "businessName";
    private static final String PREFIX_FIELD = "prefix";
    private static final String IS_VERFIED_FIELD = "isVerified";
    private static final String ASSOCIATED_BUSINESS_NAMES_FIELD = "associatedBusinessNames";
    private static final String IS_MANUFACTURER_FIELD = "isManufacturer";
    private static final String IS_ACTIVE_FIELD = "isActive";
    private static final String IS_VERIFIED_FIELD = "isVerified";
    @Inject
    private ObjectMapper objectMapper;

    @Inject
    private ItemDao itemDao;

    public BusinessDao() {
        super(Business.class, COLLECTION_NAME);
    }

    public Business getBusinessByName(String manufacturerName) {
        Query<Business> query = this.getQuery();
        query.criteria(BUSINESS_NAME_FIELD).regexMatchIgnoreCase(Pattern.compile("^" + Pattern.quote(manufacturerName) + "$").pattern());
        query.order(BUSINESS_NAME_FIELD);
        return query.get();
    }

    public List<Business> getData(String collectionQueryObject) {
        Query<Business> query = getQuery();
        Business queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(Business.class, collectionQueryObject);

            if (!StringUtil.isBlankOrNull(queryObject.businessName) ) {
                query.criteria(BUSINESS_NAME_FIELD).equalIgnoreCase(queryObject.businessName);
            }
            if (!StringUtil.isBlankOrNull(queryObject.prefix) ) {
                query.criteria(PREFIX_FIELD).equalIgnoreCase(queryObject.prefix);
            }
        }
        query.order(BUSINESS_NAME_FIELD);
        return query.asList();
    }

    public List<Business> getAllData() {
        Query<Business> query = getQuery();
        query.order(BUSINESS_NAME_FIELD);
        return query.asList();
    }

    public List<Business> getBusinessesNeedingReview() {
        Query<Business> query = getQuery();
        query.criteria(IS_VERFIED_FIELD).equal(false);
        query.order(BUSINESS_NAME_FIELD);
        return query.asList();
    }

    public Business updateBusiness(Business updatedBusiness, List<Field> changedFields) {
        Query<Business> query = getQuery();
        query.field("_id").equal(new ObjectId(updatedBusiness.getId()));

        UpdateOperations<Business> updateOperations = getDatabaseOperation();
        for (Field field : changedFields) {
            try {
                Object updatedValue = field.get(updatedBusiness);
                if ((Objects.isNull(updatedValue)) || (isEmptyList(updatedValue))) {
                    updateOperations.unset(field.getName());
                } else {
                    updateOperations.set(field.getName(), updatedValue);
                }
            } catch (IllegalAccessException ex) {
                logger.error("Invalid field while updating Business: " + field);
            }
        }
        return this.findOneAndUpdate(query, updateOperations);
    }

    private boolean isEmptyList(Object destVal) {
        boolean isEmptyList = false;
        if (destVal instanceof List) {
            List l = (List) destVal;
            isEmptyList = (l == null) || (l.isEmpty());
        }
        return isEmptyList;
    }


    public long getBusinessSearchResultsCount(String searchText) {
        Query<Business> query = this.getQuery();
        searchText = searchText.trim();
        Pattern pattern = Pattern.compile(searchText, Pattern.CASE_INSENSITIVE |   Pattern.LITERAL);
        query.or(
                query.criteria(BUSINESS_NAME_FIELD).regexMatchIgnoreCase(pattern.pattern()),
                query.criteria(ASSOCIATED_BUSINESS_NAMES_FIELD).regexMatchIgnoreCase(pattern.pattern())
        );
        return query.count();
    }

    public List<Business> getBusinessSearchResults(String searchText, Integer limit) {
        Query<Business> query = this.getQuery();
        searchText = searchText.trim().toLowerCase();
        final String text = searchText;
        Pattern pattern = Pattern.compile(searchText, Pattern.CASE_INSENSITIVE |   Pattern.LITERAL);
        query.or(
                query.criteria(BUSINESS_NAME_FIELD).regexMatchIgnoreCase(pattern.pattern()),
                query.criteria(ASSOCIATED_BUSINESS_NAMES_FIELD).regexMatchIgnoreCase(pattern.pattern())
        );

        List<Business> businesses = query.asList();
        Set<Business> operantBusinesses = new HashSet<>();
        for(Business b: businesses){
            if (operantBusinesses.size() >= limit){
                return operantBusinesses.stream().collect(Collectors.toList());
            }
            if (b.businessName.toLowerCase().contains(text)){
                operantBusinesses.add(b);
                continue;
            }
            for (String associatedBusinessName: b.associatedBusinessNames){
                if(associatedBusinessName.toLowerCase().contains(text)){
                    operantBusinesses.add(b);
                    break;
                }
            }
        }
        return operantBusinesses.stream().collect(Collectors.toList());
    }

    public boolean isBusinessNameDuplicate(Business business) {
        Query<Business> query = this.getQuery();
        query.or(
                query.and(
                        query.criteria(BUSINESS_NAME_FIELD).equalIgnoreCase(business.businessName),
                        query.criteria(ID_FIELD).notEqual(business._id)
                ),
                query.criteria(ASSOCIATED_BUSINESS_NAMES_FIELD).equalIgnoreCase(business.businessName)
        );
        return query.count() > 0;
    }

    public boolean isAssociateBusinessNameDuplicate(String name, ObjectId id) {
        Query<Business> query = this.getQuery();
        query.or(
                query.criteria("businessName").equalIgnoreCase(name),
                query.and(
                        query.criteria(ID_FIELD).notEqual(id),
                        query.criteria(ASSOCIATED_BUSINESS_NAMES_FIELD).equalIgnoreCase(name)
                )
        );
        return query.count() > 0;
    }

    public SearchResult<Business> getBusinessesByPattern(Pattern pattern, Integer offset, Integer limit) {
        SearchResult<Business> result = new SearchResult<>();
        result.aggregations = new ArrayList<>();

        Query<Business> query = this.getQuery();
        query.criteria(IS_MANUFACTURER_FIELD).equal(true);
        query.criteria(IS_ACTIVE_FIELD).equal(true);
//        query.criteria(IS_VERIFIED_FIELD).equal(true);

//        query.or(
//                query.criteria(BUSINESS_NAME_FIELD).regexMatchIgnoreCase(pattern.pattern()),
//                query.criteria(ASSOCIATED_BUSINESS_NAMES_FIELD).regexMatchIgnoreCase(pattern.pattern())
//        );
        query.criteria(BUSINESS_NAME_FIELD).regexMatchIgnoreCase(pattern.pattern());

        result.total = query.count();
        query.order(BUSINESS_NAME_FIELD);
        query.offset(offset);
        query.limit(limit);
        result.limit = limit;
        result.results = query.asList();
        return result;
    }

    public Business findBusinessByName(String manufacturerName) {
        Query<Business> query = this.getQuery();
        query.or(
                query.criteria(BUSINESS_NAME_FIELD).equalIgnoreCase(manufacturerName),
                query.criteria(ASSOCIATED_BUSINESS_NAMES_FIELD).equalIgnoreCase(manufacturerName)
        );
        return query.get();
    }

    public List<Business> getBusinessesByIds(List<String> ids){
        Query<Business> query = this.getQuery();
        List<ObjectId> objectIds = new ArrayList<>();
        for (String id : ids){
            objectIds.add(new ObjectId(id));
        }
        query.criteria("_id").in(objectIds);
        return query.asList();
    }
}