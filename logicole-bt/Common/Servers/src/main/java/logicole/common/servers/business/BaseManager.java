package logicole.common.servers.business;

import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.HealthCheckResult.EHealthStatus;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.system.InitializationRoutineRef;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.constants.StringConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.IntrospectionUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.context.Initialized;
import javax.enterprise.event.Observes;
import javax.inject.Inject;
import javax.servlet.ServletContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


public abstract class BaseManager {

    protected static final String API_TYPE = "Server Manager";
    private static final String SEARCH_FIELDS = "businessEventSearchFields";
    private static final String SEARCH_CRITERIA_FIELDS = "businessEventSearchCriteriaFields";
    private static final String CONFIG_FACET_CATEGORIES = "businessEventSearchFacetCategories";
    private static final String SEARCH_PROJECT_FIELDS = "businessEventSearchProjectFields";
    private static final String RESULT_LIMIT = "businessEventSearchResultLimit";
    private static final String CONFIG_SEARCH_ENGINE = "businessEventSearchEngine";
    @Inject
    protected ILogger logger;
    @Inject
    protected JSONUtil jsonUtil;
    @Inject
    protected RequestData requestData;
    @Inject
    protected BusinessEventHistoryDao businessEventHistoryDao;
    @Inject
    protected ConfigurationDao configurationDao;
    protected String name;
    protected BaseMongoDao baseMongoDao;
    @Inject
    private MicroserviceRequestUtil microserviceRequestUtil;
    @Inject
    private SearchHelper searchHelper;
    private HashMap<String, Function<InitializationRoutineRef, InitializationRoutineResult>> initializationRoutineMap = new HashMap<>();

    private void onInitialize(@Observes @Initialized(ApplicationScoped.class) ServletContext payload) {
        try {
            if (name == null) name = this.getClass().getSimpleName();
            logger.debug("BaseManager {} onInitialize begun", name);
            addInitializationRoutines();
            onInitialized();
            logger.debug("BaseManager {} onInitialize end", name);
        } catch (Exception e) {
            logger.error("Failure in BaseManager.onINitialize", e);
        }
    }

    protected void onInitialized() {
        // to be overloaded in derived classes for specific initialization needs
    }

    protected void addInitializationRoutines() {
        // intended to be overloaded in derived classes as needed
    }

    protected void addInitializationRoutine(String identifier, Function<InitializationRoutineRef, InitializationRoutineResult> function) {
        initializationRoutineMap.put(identifier, function);
    }

    public void setDatabaseProperties(String databaseName) {
        businessEventHistoryDao.setDatabaseInfo(databaseName);
        configurationDao.setDatabaseInfo(databaseName);
    }


    public void saveBusinessEvent(BusinessEventHistory businessEventHistory) {
        if (businessEventHistory != null) {
            businessEventHistoryDao.insert(businessEventHistory, false);
        }
    }

    public CurrentUserBtRef getCurrentUser() {
        if (!requestData.hasCurrentUserRef()) {
            try {
                String correlationId = requestData.getCurrentUserRef().correlationId;
                this.microserviceRequestUtil.setCurrentUserRefFromRequest(correlationId);
            } catch (Exception ex) {
                throw new FatalProcessingException("Current user not available", ex);
            }
        }
        return requestData.getCurrentUserRef();
    }

    public HealthCheckResult checkHealth() {
        return checkHealth(true);
    }

    public HealthCheckResult checkHealth(boolean hasDatabase) {
        String componentName;
        componentName = IntrospectionUtil.getClassName(this);
        HealthCheckResult healthCheck = new HealthCheckResult(componentName, API_TYPE, EHealthStatus.Good, EHealthStatus.Good);
        HealthCheckResult dbHealthCheck = this.dbHealthCheck(hasDatabase);

        if (dbHealthCheck.overallResult == EHealthStatus.Failed) {
            healthCheck.overallResult = EHealthStatus.Failed;
        }
        healthCheck.nestedHealthChecks.add(dbHealthCheck);
        return healthCheck;
    }

    public HealthCheckResult dbHealthCheck(boolean hasDatabase) {
        EHealthStatus dbResult;
        String dbName = null;
        final String apiType = "DataBase";
        if (hasDatabase) {
            try {
                dbResult = baseMongoDao.checkDatabaseConnection();
                dbName = baseMongoDao.getDatabaseName();
            } catch (Exception ex) {
                logger.error(ex);
                dbResult = EHealthStatus.Failed;
            }
        } else {
            dbName = StringConstants.NA;
            dbResult = EHealthStatus.Good;
        }
        return new HealthCheckResult(dbName, apiType, dbResult, dbResult);
    }

    public InitializationRoutineResult executeInitializationRoutine(InitializationRoutineRef
                                                                            initializationRoutineRef) {
        InitializationRoutineResult result = new InitializationRoutineResult();
        Function<InitializationRoutineRef, InitializationRoutineResult> initializationFunction = initializationRoutineMap.get(initializationRoutineRef.identifier);

        if (initializationFunction != null) {
            try {
                result = initializationFunction.apply(initializationRoutineRef);
            } catch (Exception e) {
                result.status = InitializationRoutineResult.EStatus.Failed;
                result.exception = e.toString();
            }
        }

        return result;
    }

    // This method is meant to be overridden in any "Manager" that needs to implement data reference udpates.
    // As such, this method will merely create a warning if it does get called
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        logger.warn("BaseManager.processDataReferenceUpdate called for: {}", dataReferenceUpdate);
    }

    public List<BusinessEventHistory> searchBusinessEventHistory(String searchValues) {
        SearchResult<BusinessEventHistory> searchResult = new SearchResult<>();

        SearchInput searchInput = new SearchInput();
        searchInput.searchText = searchValues;

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getBusinessEventConfiguration(SEARCH_CRITERIA_FIELDS));
        if (criteriaMap == null) {
            criteriaMap = new HashMap<>();
        }
        Map<String, SearchCategory> facetCategoryMap = new HashMap<>();

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getBusinessEventConfiguration(SEARCH_FIELDS));
        int limitResult = searchHelper.getSearchResultLimit(getBusinessEventConfiguration(RESULT_LIMIT));

        List<String> projection = searchHelper.getSearchConfigValue(getBusinessEventConfiguration(SEARCH_PROJECT_FIELDS));
        List<String> sort = new ArrayList<>();

        List<Document> rtnDocs = businessEventHistoryDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limitResult, sort);
        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, BusinessEventHistory.class, searchResult);

        List<BusinessEventHistory> businessEvents = new ArrayList<>();
        if (searchResult.results != null && searchResult.results.size() > 0) {
            businessEvents.addAll(searchResult.results);
        }

        return businessEvents;
    }

    public String getBusinessEventConfPropertySuffix() {
    	return "";
    }
    
    public String getBusinessEventConfiguration(String property) {
    	property = property.concat(getBusinessEventConfPropertySuffix());
        Configuration configuration = configurationDao.getConfigurationByName(property);
        if (configuration == null) {
            throw new ApplicationException("Business Event configuration property not found - " + property);
        }
        return configuration.value;
    }

    public List<BusinessEventHistory> findByReferencObjectId(String id) {
        return businessEventHistoryDao.findByReferencObjectId(id);
    }

    public ESearchEngine getSearchEngine() {
        return searchHelper.getSearchEngine(getBusinessEventConfiguration(CONFIG_SEARCH_ENGINE));
    }

    public EMicroservice getEMicroservice() {
    	return null;
    }
   
    // concrete class can overwrite this method for customized bson facet search in the specific manager class
    public void customizedBusinessEventFacetCategoryMap(Map<String, SearchCategory> facetCategoryMap) {
    	return;
    }
    
    public SearchResult<BusinessEventHistory> getTransactionHistorySearchResults(SearchInput searchInput) {
        SearchResult<BusinessEventHistory> searchResult = new SearchResult<>();
        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);
        
        EMicroservice eMicroservice = getEMicroservice();
        // add emicroservice as a search criterion
        if ( eMicroservice != null ) {
        	 searchHelper.includeEventEMicroserviceCriteria(eMicroservice, searchInput);
        }

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getBusinessEventConfiguration(SEARCH_CRITERIA_FIELDS));
        if (criteriaMap == null) {
            criteriaMap = new HashMap<>();
        }

        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getBusinessEventConfiguration(CONFIG_FACET_CATEGORIES));
        if (facetCategoryMap == null) {
            facetCategoryMap = new HashMap<>();
        }
        customizedBusinessEventFacetCategoryMap(facetCategoryMap);

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getBusinessEventConfiguration(SEARCH_FIELDS));
        int limitResult = searchHelper.getSearchResultLimit(getBusinessEventConfiguration(RESULT_LIMIT));

        List<String> projection = searchHelper.getSearchConfigValue(getBusinessEventConfiguration(SEARCH_PROJECT_FIELDS));
        List<String> sort = new ArrayList<>();

        List<Document> rtnDocs = businessEventHistoryDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limitResult, sort);
        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, BusinessEventHistory.class, searchResult);
        return searchResult;
    }

    public BusinessEventHistory getBusinessEventById(String id) {
        return businessEventHistoryDao.findById(id);
    }
}
