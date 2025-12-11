package logicole.servers.spacemanagement.business;

import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.space.cobie.staging.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.spacemanagement.dao.ConfigurationDao;
import logicole.servers.spacemanagement.dao.cobie.*;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class COBieStagingManager extends BaseManager {

    private static final String SEARCH_RESULT_LIMIT = "searchResultLimit";
    private static final String SEARCH_ENGINE = "cobieSearchEngine";
    private static final String TEXT_SEARCH_FIELDS = "cobieTextSearchFields";
    private static final String TEXT_SEARCH_CRITERIA_FIELDS = "cobieTextSearchCriteriaFields";
    private static final String TEXT_SEARCH_FACET_CATEGORIES = "cobieTextSearchFacetCategories";
    private static final String TEXT_SEARCH_PROJECT_FIELDS = "cobieTextSearchProjectFields";
    private static final String TEXT_SEARCH_SORT_FIELDS = "cobieTextSearchSortFields";

    private static final String EQUIPMENT_IMPORT_ALREADY_EXISTS = "COBie Equipment Import already contains data for this Identifier.";
    @Inject
    private COBieFileImportDao cobieFileImportDao;
    @Inject
    private COBieFileExportDao cobieFileExportDao;
    @Inject
    private COBieFileExportDataDao cobieFileExportDataDao;
    @Inject
    private COBieContactImportDao cobieContactImportDao;
    @Inject
    private COBieFacilityImportDao cobieFacilityImportDao;
    @Inject
    private COBieFloorImportDao cobieFloorImportDao;
    @Inject
    private COBieSpaceImportDao cobieSpaceImportDao;
    @Inject
    private COBieZoneImportDao cobieZoneImportDao;
    @Inject
    private COBieTypeImportDao cobieTypeImportDao;
    @Inject
    private COBieComponentImportDao cobieComponentImportDao;
    @Inject
    private COBieAttributeImportDao cobieAttributeImportDao;
    @Inject
    private ConfigurationDao configurationDao;
    @Inject
    private SearchHelper searchHelper;

    public SearchResult<COBieFileImport> aggregateSearchCOBieFileImport(SearchInput searchInput) {
        SearchResult<COBieFileImport> searchResult = new SearchResult<>();
        if (StringUtil.isEmptyOrNull(searchInput.searchText)) {
            return searchResult;
        }

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper
                .getSearchCategoryMap(getConfigValue(TEXT_SEARCH_CRITERIA_FIELDS));
        Map<String, SearchCategory> facetCategoryMap = searchHelper
                .getSearchCategoryMap(getConfigValue(TEXT_SEARCH_FACET_CATEGORIES));

        List<String> textSearchFields = getCOBieTextSearchFields();
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue(SEARCH_RESULT_LIMIT));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue(TEXT_SEARCH_PROJECT_FIELDS));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue(TEXT_SEARCH_SORT_FIELDS));

        List<Document> rtnDocs = cobieFileImportDao.aggregateSearch(searchInput, textSearchFields, criteriaMap,
                facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, COBieFileImport.class, searchResult);

        return searchResult;
    }

    public SearchResult<COBieFileExport> aggregateSearchCOBieFileExport(SearchInput searchInput) {
        SearchResult<COBieFileExport> searchResult = new SearchResult<>();
        if (StringUtil.isEmptyOrNull(searchInput.searchText)) {
            return searchResult;
        }

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper
                .getSearchCategoryMap(getConfigValue(TEXT_SEARCH_CRITERIA_FIELDS));
        Map<String, SearchCategory> facetCategoryMap = searchHelper
                .getSearchCategoryMap(getConfigValue(TEXT_SEARCH_FACET_CATEGORIES));

        List<String> textSearchFields = getCOBieTextSearchFields();
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue(SEARCH_RESULT_LIMIT));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue(TEXT_SEARCH_PROJECT_FIELDS));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue(TEXT_SEARCH_SORT_FIELDS));

        List<Document> rtnDocs = cobieFileExportDao.aggregateSearch(searchInput, textSearchFields, criteriaMap,
                facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, COBieFileExport.class, searchResult);

        return searchResult;
    }

    public Boolean deleteCOBieImportFile(String id) {
        cobieContactImportDao.deleteContactsByFileImportId(id);
        cobieFacilityImportDao.deleteFacilitiesByFileImportId(id);
        cobieFloorImportDao.deleteFloorsByFileImportId(id);
        cobieSpaceImportDao.deleteSpacesByFileImportId(id);
        cobieZoneImportDao.deleteZonesByFileImportId(id);
        cobieTypeImportDao.deleteTypesByFileImportId(id);
        cobieComponentImportDao.deleteComponentsByFileImportId(id);
        cobieAttributeImportDao.deleteAttributesByFileImportId(id);
        cobieFileImportDao.deleteById(id);

        return Boolean.TRUE;
    }

    public Boolean deleteCOBieExportFile(String id) {
        cobieFileExportDao.deleteById(id);
        cobieFileExportDataDao.deleteByFileExportId(id);
        return Boolean.TRUE;
    }

    // Contact
    public List<COBieContactImport> getCOBieContactImportsByFileImportId(String fileImportId) {
        return cobieContactImportDao.findContactsByFileImportId(fileImportId);
    }

    public List<COBieContactImportSummary> getCOBieContactImportSummariesByFileImportId(String fileImportId) {
        List<COBieContactImportSummary> cobieContactImportSummaries = new ArrayList<>();
        List<COBieContactImport> cobieContactImports = cobieContactImportDao.findContactsByFileImportId(fileImportId);

        for (COBieContactImport cobieContactImport : cobieContactImports) {
            cobieContactImportSummaries.add(buildCOBieContactImportSummary(cobieContactImport));
        }

        return cobieContactImportSummaries;
    }

    public List<COBieContactImportSummary> getCOBieContactImportSummariesByIdList(List<String> idList) {
        List<COBieContactImportSummary> cobieContactImportSummaries = new ArrayList<>();
        List<COBieContactImport> cobieContactImports = cobieContactImportDao.findContactsByIdList(idList);

        for (COBieContactImport cobieContactImport : cobieContactImports) {
            cobieContactImportSummaries.add(buildCOBieContactImportSummary(cobieContactImport));
        }

        return cobieContactImportSummaries;
    }

    public void saveCOBieContactImportSummary(COBieContactImportSummary cobieContactImportSummary) {
        COBieContactImport cobieContactImport = buildCOBieContactImport(cobieContactImportSummary);
        cobieContactImport.statusCode = COBieStatusCode.READY_TO_PROCESS;
        cobieContactImportDao.update(cobieContactImport);
    }

    public void deleteCOBieContactImports(List<String> cobieContactImportIds) {
        List<ObjectId> cobieContactImportObjectIds = new ArrayList<>();
        for (String cobieContactImportId : cobieContactImportIds) {
            cobieContactImportObjectIds.add(new ObjectId(cobieContactImportId));
        }
        cobieContactImportDao.deleteByIds(cobieContactImportObjectIds);
    }

    public void updateCOBieContactErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieContactImportDao.updateCOBieContactErrorMessageByIdList(cobieErrorMessageIdList);
    }

    private COBieContactImportSummary buildCOBieContactImportSummary(COBieContactImport cobieContactImport) {
        COBieContactImportSummary cobieContactImportSummary = new COBieContactImportSummary();

        cobieContactImportSummary._id = cobieContactImport._id;
        cobieContactImportSummary.cobieFileImportId = cobieContactImport.cobieFileImportId;
        cobieContactImportSummary.createUserEmail = cobieContactImport.createUserEmail;
        cobieContactImportSummary.createdDate = cobieContactImport.createdDate;
        cobieContactImportSummary.externalSystemName = cobieContactImport.externalSystemName;
        cobieContactImportSummary.externalObjectTypeCode = cobieContactImport.externalObjectTypeCode;
        cobieContactImportSummary.externalObjectId = cobieContactImport.externalObjectId;
        cobieContactImportSummary.selectIndicator = cobieContactImport.selectIndicator;
        cobieContactImportSummary.statusCode = cobieContactImport.statusCode;
        cobieContactImportSummary.processErrorMessage = cobieContactImport.processErrorMessage;

        cobieContactImportSummary.orgEmail = cobieContactImport.orgEmail;
        cobieContactImportSummary.cobieCategoryRole = cobieContactImport.cobieCategoryRole;
        cobieContactImportSummary.organizationName = cobieContactImport.organizationName;
        cobieContactImportSummary.phoneNumber = cobieContactImport.phoneNumber;
        cobieContactImportSummary.division = cobieContactImport.division;
        cobieContactImportSummary.organizationCode = cobieContactImport.organizationCode;
        cobieContactImportSummary.pocFirstName = cobieContactImport.pocFirstName;
        cobieContactImportSummary.pocLastName = cobieContactImport.pocLastName;
        cobieContactImportSummary.streetAddressLine1 = cobieContactImport.streetAddressLine1;
        cobieContactImportSummary.streetAddressLine2 = cobieContactImport.streetAddressLine2;
        cobieContactImportSummary.city = cobieContactImport.city;
        cobieContactImportSummary.state = cobieContactImport.state;
        cobieContactImportSummary.zipCode = cobieContactImport.zipCode;
        cobieContactImportSummary.country = cobieContactImport.country;
        cobieContactImportSummary.faxNumber = cobieContactImport.faxNumber;
        cobieContactImportSummary.unitIdCode = cobieContactImport.unitIdCode;
        cobieContactImportSummary.dmisCode = cobieContactImport.dmisCode;
        cobieContactImportSummary.organizationTypeName = cobieContactImport.organizationTypeName;

        return cobieContactImportSummary;
    }

    private COBieContactImport buildCOBieContactImport(COBieContactImportSummary cobieContactImportSummary) {
        COBieContactImport cobieContactImport = new COBieContactImport();

        cobieContactImport._id = cobieContactImportSummary._id;
        cobieContactImport.cobieFileImportId = cobieContactImportSummary.cobieFileImportId;
        cobieContactImport.createUserEmail = cobieContactImportSummary.createUserEmail;
        cobieContactImport.createdDate = cobieContactImportSummary.createdDate;
        cobieContactImport.externalSystemName = cobieContactImportSummary.externalSystemName;
        cobieContactImport.externalObjectTypeCode = cobieContactImportSummary.externalObjectTypeCode;
        cobieContactImport.externalObjectId = cobieContactImportSummary.externalObjectId;
        cobieContactImport.selectIndicator = cobieContactImportSummary.selectIndicator;
        cobieContactImport.statusCode = cobieContactImportSummary.statusCode;
        cobieContactImport.processErrorMessage = cobieContactImportSummary.processErrorMessage;

        cobieContactImport.orgEmail = cobieContactImportSummary.orgEmail;
        cobieContactImport.cobieCategoryRole = cobieContactImportSummary.cobieCategoryRole;
        cobieContactImport.organizationName = cobieContactImportSummary.organizationName;
        cobieContactImport.phoneNumber = cobieContactImportSummary.phoneNumber;
        cobieContactImport.division = cobieContactImportSummary.division;
        cobieContactImport.organizationCode = cobieContactImportSummary.organizationCode;
        cobieContactImport.pocFirstName = cobieContactImportSummary.pocFirstName;
        cobieContactImport.pocLastName = cobieContactImportSummary.pocLastName;
        cobieContactImport.streetAddressLine1 = cobieContactImportSummary.streetAddressLine1;
        cobieContactImport.streetAddressLine2 = cobieContactImportSummary.streetAddressLine2;
        cobieContactImport.city = cobieContactImportSummary.city;
        cobieContactImport.state = cobieContactImportSummary.state;
        cobieContactImport.zipCode = cobieContactImportSummary.zipCode;
        cobieContactImport.country = cobieContactImportSummary.country;
        cobieContactImport.faxNumber = cobieContactImportSummary.faxNumber;
        cobieContactImport.unitIdCode = cobieContactImportSummary.unitIdCode;
        cobieContactImport.dmisCode = cobieContactImportSummary.dmisCode;
        cobieContactImport.organizationTypeName = cobieContactImportSummary.organizationTypeName;

        return cobieContactImport;
    }

    // Facility
    public List<COBieFacilityImport> getCOBieFacilityImportsByFileImportId(String fileImportId) {
        return cobieFacilityImportDao.findFacilitiesByFileImportId(fileImportId);
    }

    // Floor
    public List<COBieFloorImport> getCOBieFloorImportsByFileImportId(String fileImportId) {
        return cobieFloorImportDao.findFloorsByFileImportId(fileImportId);
    }

    public List<COBieFloorImportSummary> getCOBieFloorImportSummariesByFileImportId(String fileImportId) {
        List<COBieFloorImportSummary> cobieFloorImportSummaries = new ArrayList<>();
        List<COBieFloorImport> cobieFloorImports = cobieFloorImportDao.findFloorsByFileImportId(fileImportId);
        COBieFileImport cobieFileImport = cobieFileImportDao.findById(fileImportId);

        for (COBieFloorImport cobieFloorImport : cobieFloorImports) {
            cobieFloorImportSummaries.add(buildCOBieFloorImportSummary(cobieFloorImport, cobieFileImport));
        }

        return cobieFloorImportSummaries;
    }

    public List<COBieFloorImportSummary> getCOBieFloorImportSummariesByIdList(List<String> idList) {
        List<COBieFloorImportSummary> cobieFloorImportSummaries = new ArrayList<>();
        List<COBieFloorImport> cobieFloorImports = cobieFloorImportDao.findFloorsByIdList(idList);
        if ((cobieFloorImports != null) && (!cobieFloorImports.isEmpty())) {
            COBieFileImport cobieFileImport = cobieFileImportDao.findById(cobieFloorImports.get(0).cobieFileImportId);

            for (COBieFloorImport cobieFloorImport : cobieFloorImports) {
                cobieFloorImportSummaries.add(buildCOBieFloorImportSummary(cobieFloorImport, cobieFileImport));
            }
        }
        return cobieFloorImportSummaries;
    }

    public void saveCOBieFloorImportSummary(COBieFloorImportSummary cobieFloorImportSummary) {
        COBieFloorImport cobieFloorImport = buildCOBieFloorImport(cobieFloorImportSummary);
        cobieFloorImport.statusCode = COBieStatusCode.READY_TO_PROCESS;
        cobieFloorImportDao.update(cobieFloorImport);
    }

    public void deleteCOBieFloorImports(List<String> cobieFloorImportIds) {
        List<ObjectId> cobieFloorImportObjectIds = new ArrayList<>();
        for (String cobieFloorImportId : cobieFloorImportIds) {
            cobieFloorImportObjectIds.add(new ObjectId(cobieFloorImportId));
        }
        cobieFloorImportDao.deleteByIds(cobieFloorImportObjectIds);
    }

    public void updateCOBieFloorErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieFloorImportDao.updateCOBieFloorErrorMessageByIdList(cobieErrorMessageIdList);
    }

    private COBieFloorImportSummary buildCOBieFloorImportSummary(COBieFloorImport cobieFloorImport,
            COBieFileImport cobieFileImport) {
        COBieFloorImportSummary cobieFloorImportSummary = new COBieFloorImportSummary();

        cobieFloorImportSummary._id = cobieFloorImport._id;
        cobieFloorImportSummary.cobieFileImportId = cobieFloorImport.cobieFileImportId;
        cobieFloorImportSummary.createUserEmail = cobieFloorImport.createUserEmail;
        cobieFloorImportSummary.createdDate = cobieFloorImport.createdDate;
        cobieFloorImportSummary.externalSystemName = cobieFloorImport.externalSystemName;
        cobieFloorImportSummary.externalObjectTypeCode = cobieFloorImport.externalObjectTypeCode;
        cobieFloorImportSummary.externalObjectId = cobieFloorImport.externalObjectId;
        cobieFloorImportSummary.selectIndicator = cobieFloorImport.selectIndicator;
        cobieFloorImportSummary.statusCode = cobieFloorImport.statusCode;
        cobieFloorImportSummary.processErrorMessage = cobieFloorImport.processErrorMessage;

        cobieFloorImportSummary.cobieFloorName = cobieFloorImport.cobieFloorName;
        cobieFloorImportSummary.floorCategory = cobieFloorImport.floorCategory;
        cobieFloorImportSummary.floorDescription = cobieFloorImport.floorDescription;
        cobieFloorImportSummary.floorElevation = cobieFloorImport.floorElevation;
        cobieFloorImportSummary.floorHeight = cobieFloorImport.floorHeight;

        cobieFloorImportSummary.siteRef = cobieFileImport.siteRef;
        cobieFloorImportSummary.facilityRef = cobieFileImport.facilityRef;

        return cobieFloorImportSummary;
    }

    private COBieFloorImport buildCOBieFloorImport(COBieFloorImportSummary cobieFloorImportSummary) {
        COBieFloorImport cobieFloorImport = new COBieFloorImport();

        cobieFloorImport._id = cobieFloorImportSummary._id;
        cobieFloorImport.cobieFileImportId = cobieFloorImportSummary.cobieFileImportId;
        cobieFloorImport.createUserEmail = cobieFloorImportSummary.createUserEmail;
        cobieFloorImport.createdDate = cobieFloorImportSummary.createdDate;
        cobieFloorImport.externalSystemName = cobieFloorImportSummary.externalSystemName;
        cobieFloorImport.externalObjectTypeCode = cobieFloorImportSummary.externalObjectTypeCode;
        cobieFloorImport.externalObjectId = cobieFloorImportSummary.externalObjectId;
        cobieFloorImport.selectIndicator = cobieFloorImportSummary.selectIndicator;
        cobieFloorImport.statusCode = cobieFloorImportSummary.statusCode;
        cobieFloorImport.processErrorMessage = cobieFloorImportSummary.processErrorMessage;

        cobieFloorImport.cobieFloorName = cobieFloorImportSummary.cobieFloorName;
        cobieFloorImport.floorCategory = cobieFloorImportSummary.floorCategory;
        cobieFloorImport.floorDescription = cobieFloorImportSummary.floorDescription;
        cobieFloorImport.floorElevation = cobieFloorImportSummary.floorElevation;
        cobieFloorImport.floorHeight = cobieFloorImportSummary.floorHeight;

        return cobieFloorImport;
    }

    // Space
    public List<COBieSpaceImport> getCOBieSpaceImportsByFileImportId(String fileImportId) {
        return cobieSpaceImportDao.findSpacesByFileImportId(fileImportId);
    }

    public List<COBieSpaceImportSummary> getCOBieSpaceImportSummariesByFileImportId(String fileImportId) {
        List<COBieSpaceImportSummary> cobieSpaceImportSummaries = new ArrayList<>();
        List<COBieSpaceImport> cobieSpaceImports = cobieSpaceImportDao.findSpacesByFileImportId(fileImportId);
        COBieFileImport cobieFileImport = cobieFileImportDao.findById(fileImportId);

        for (COBieSpaceImport cobieSpaceImport : cobieSpaceImports) {
            cobieSpaceImportSummaries.add(buildCOBieSpaceImportSummary(cobieSpaceImport, cobieFileImport));
        }

        return cobieSpaceImportSummaries;
    }

    public List<COBieSpaceImportSummary> getCOBieSpaceImportSummariesByIdList(List<String> idList) {
        List<COBieSpaceImportSummary> cobieSpaceImportSummaries = new ArrayList<>();
        List<COBieSpaceImport> cobieSpaceImports = cobieSpaceImportDao.findSpacesByIdList(idList);
        if ((cobieSpaceImports != null) && (!cobieSpaceImports.isEmpty())) {
            COBieFileImport cobieFileImport = cobieFileImportDao.findById(cobieSpaceImports.get(0).cobieFileImportId);

            for (COBieSpaceImport cobieSpaceImport : cobieSpaceImports) {
                cobieSpaceImportSummaries.add(buildCOBieSpaceImportSummary(cobieSpaceImport, cobieFileImport));
            }
        }
        return cobieSpaceImportSummaries;
    }

    public void saveCOBieSpaceImportSummary(COBieSpaceImportSummary cobieSpaceImportSummary) {
        COBieSpaceImport cobieSpaceImport = buildCOBieSpaceImport(cobieSpaceImportSummary);
        cobieSpaceImport.statusCode = COBieStatusCode.READY_TO_PROCESS;
        cobieSpaceImportDao.update(cobieSpaceImport);
    }

    public void deleteCOBieSpaceImports(List<String> cobieSpaceImportIds) {
        List<ObjectId> cobieSpaceImportObjectIds = new ArrayList<>();
        for (String cobieSpaceImportId : cobieSpaceImportIds) {
            cobieSpaceImportObjectIds.add(new ObjectId(cobieSpaceImportId));
        }
        cobieSpaceImportDao.deleteByIds(cobieSpaceImportObjectIds);
    }

    public void updateCOBieSpaceErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieSpaceImportDao.updateCOBieSpaceErrorMessageByIdList(cobieErrorMessageIdList);
    }

    private COBieSpaceImportSummary buildCOBieSpaceImportSummary(COBieSpaceImport cobieSpaceImport,
            COBieFileImport cobieFileImport) {
        COBieSpaceImportSummary cobieSpaceImportSummary = new COBieSpaceImportSummary();

        cobieSpaceImportSummary._id = cobieSpaceImport._id;
        cobieSpaceImportSummary.cobieFileImportId = cobieSpaceImport.cobieFileImportId;
        cobieSpaceImportSummary.createUserEmail = cobieSpaceImport.createUserEmail;
        cobieSpaceImportSummary.createdDate = cobieSpaceImport.createdDate;
        cobieSpaceImportSummary.externalSystemName = cobieSpaceImport.externalSystemName;
        cobieSpaceImportSummary.externalObjectTypeCode = cobieSpaceImport.externalObjectTypeCode;
        cobieSpaceImportSummary.externalObjectId = cobieSpaceImport.externalObjectId;
        cobieSpaceImportSummary.selectIndicator = cobieSpaceImport.selectIndicator;
        cobieSpaceImportSummary.statusCode = cobieSpaceImport.statusCode;
        cobieSpaceImportSummary.processErrorMessage = cobieSpaceImport.processErrorMessage;

        cobieSpaceImportSummary.localRoomNumber = cobieSpaceImport.localRoomNumber;
        cobieSpaceImportSummary.cobieSpaceCategoryNumber = cobieSpaceImport.cobieSpaceCategoryNumber;
        cobieSpaceImportSummary.roomFloorNumber = cobieSpaceImport.roomFloorNumber;
        cobieSpaceImportSummary.roomDescription = cobieSpaceImport.roomDescription;
        cobieSpaceImportSummary.signageName = cobieSpaceImport.signageName;
        cobieSpaceImportSummary.usableHeight = cobieSpaceImport.usableHeight;
        cobieSpaceImportSummary.grossArea = cobieSpaceImport.grossArea;
        cobieSpaceImportSummary.roomSize = cobieSpaceImport.roomSize;
        cobieSpaceImportSummary.roomPerimeter = cobieSpaceImport.roomPerimeter;
        cobieSpaceImportSummary.architectRoomName = cobieSpaceImport.architectRoomName;
        cobieSpaceImportSummary.departmentName = cobieSpaceImport.departmentName;
        cobieSpaceImportSummary.serviceName = cobieSpaceImport.serviceName;
        cobieSpaceImportSummary.meprsCode = cobieSpaceImport.meprsCode;
        cobieSpaceImportSummary.roomCode = cobieSpaceImport.roomCode;

        cobieSpaceImportSummary.siteRef = cobieFileImport.siteRef;
        cobieSpaceImportSummary.facilityRef = cobieFileImport.facilityRef;

        return cobieSpaceImportSummary;
    }

    private COBieSpaceImport buildCOBieSpaceImport(COBieSpaceImportSummary cobieSpaceImportSummary) {
        COBieSpaceImport cobieSpaceImport = new COBieSpaceImport();

        cobieSpaceImport._id = cobieSpaceImportSummary._id;
        cobieSpaceImport.cobieFileImportId = cobieSpaceImportSummary.cobieFileImportId;
        cobieSpaceImport.createUserEmail = cobieSpaceImportSummary.createUserEmail;
        cobieSpaceImport.createdDate = cobieSpaceImportSummary.createdDate;
        cobieSpaceImport.externalSystemName = cobieSpaceImportSummary.externalSystemName;
        cobieSpaceImport.externalObjectTypeCode = cobieSpaceImportSummary.externalObjectTypeCode;
        cobieSpaceImport.externalObjectId = cobieSpaceImportSummary.externalObjectId;
        cobieSpaceImport.selectIndicator = cobieSpaceImportSummary.selectIndicator;
        cobieSpaceImport.statusCode = cobieSpaceImportSummary.statusCode;
        cobieSpaceImport.processErrorMessage = cobieSpaceImportSummary.processErrorMessage;

        cobieSpaceImport.localRoomNumber = cobieSpaceImportSummary.localRoomNumber;
        cobieSpaceImport.cobieSpaceCategoryNumber = cobieSpaceImportSummary.cobieSpaceCategoryNumber;
        cobieSpaceImport.roomFloorNumber = cobieSpaceImportSummary.roomFloorNumber;
        cobieSpaceImport.roomDescription = cobieSpaceImportSummary.roomDescription;
        cobieSpaceImport.signageName = cobieSpaceImportSummary.signageName;
        cobieSpaceImport.usableHeight = cobieSpaceImportSummary.usableHeight;
        cobieSpaceImport.grossArea = cobieSpaceImportSummary.grossArea;
        cobieSpaceImport.roomSize = cobieSpaceImportSummary.roomSize;
        cobieSpaceImport.roomPerimeter = cobieSpaceImportSummary.roomPerimeter;
        cobieSpaceImport.architectRoomName = cobieSpaceImportSummary.architectRoomName;
        cobieSpaceImport.departmentName = cobieSpaceImportSummary.departmentName;
        cobieSpaceImport.serviceName = cobieSpaceImportSummary.serviceName;
        cobieSpaceImport.meprsCode = cobieSpaceImportSummary.meprsCode;
        cobieSpaceImport.roomCode = cobieSpaceImportSummary.roomCode;

        return cobieSpaceImport;
    }

    // Zone
    public List<COBieZoneImport> getCOBieZoneImportsByFileImportId(String fileImportId) {
        return cobieZoneImportDao.findZonesByFileImportId(fileImportId);
    }

    public List<COBieZoneImportSummary> getCOBieZoneImportSummariesByFileImportId(String fileImportId) {
        List<COBieZoneImportSummary> cobieZoneImportSummaries = new ArrayList<>();
        List<COBieZoneImport> cobieZoneImports = cobieZoneImportDao.findZonesByFileImportId(fileImportId);
        COBieFileImport cobieFileImport = cobieFileImportDao.findById(fileImportId);

        for (COBieZoneImport cobieZoneImport : cobieZoneImports) {
            cobieZoneImportSummaries.add(buildCOBieZoneImportSummary(cobieZoneImport, cobieFileImport));
        }

        return cobieZoneImportSummaries;
    }

    public List<COBieZoneImportSummary> getCOBieZoneImportSummariesByIdList(List<String> idList) {
        List<COBieZoneImportSummary> cobieZoneImportSummaries = new ArrayList<>();
        List<COBieZoneImport> cobieZoneImports = cobieZoneImportDao.findZonesByIdList(idList);
        if ((cobieZoneImports != null) && (!cobieZoneImports.isEmpty())) {
            COBieFileImport cobieFileImport = cobieFileImportDao.findById(cobieZoneImports.get(0).cobieFileImportId);

            for (COBieZoneImport cobieZoneImport : cobieZoneImports) {
                cobieZoneImportSummaries.add(buildCOBieZoneImportSummary(cobieZoneImport, cobieFileImport));
            }
        }
        return cobieZoneImportSummaries;
    }

    public void saveCOBieZoneImportSummary(COBieZoneImportSummary cobieZoneImportSummary) {
        COBieZoneImport cobieZoneImport = buildCOBieZoneImport(cobieZoneImportSummary);
        cobieZoneImport.statusCode = COBieStatusCode.READY_TO_PROCESS;
        cobieZoneImportDao.update(cobieZoneImport);
    }

    public void deleteCOBieZoneImports(List<String> cobieZoneImportIds) {
        List<ObjectId> cobieZoneImportObjectIds = new ArrayList<>();
        for (String cobieZoneImportId : cobieZoneImportIds) {
            cobieZoneImportObjectIds.add(new ObjectId(cobieZoneImportId));
        }
        cobieZoneImportDao.deleteByIds(cobieZoneImportObjectIds);
    }

    public void updateCOBieZoneErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieZoneImportDao.updateCOBieZoneErrorMessageByIdList(cobieErrorMessageIdList);
    }

    private COBieZoneImportSummary buildCOBieZoneImportSummary(COBieZoneImport cobieZoneImport,
            COBieFileImport cobieFileImport) {
        COBieZoneImportSummary cobieZoneImportSummary = new COBieZoneImportSummary();

        cobieZoneImportSummary._id = cobieZoneImport._id;
        cobieZoneImportSummary.cobieFileImportId = cobieZoneImport.cobieFileImportId;
        cobieZoneImportSummary.createUserEmail = cobieZoneImport.createUserEmail;
        cobieZoneImportSummary.createdDate = cobieZoneImport.createdDate;
        cobieZoneImportSummary.externalSystemName = cobieZoneImport.externalSystemName;
        cobieZoneImportSummary.externalObjectTypeCode = cobieZoneImport.externalObjectTypeCode;
        cobieZoneImportSummary.externalObjectId = cobieZoneImport.externalObjectId;
        cobieZoneImportSummary.selectIndicator = cobieZoneImport.selectIndicator;
        cobieZoneImportSummary.statusCode = cobieZoneImport.statusCode;
        cobieZoneImportSummary.processErrorMessage = cobieZoneImport.processErrorMessage;

        cobieZoneImportSummary.zoneName = cobieZoneImport.zoneName;
        cobieZoneImportSummary.zoneCategory = cobieZoneImport.zoneCategory;
        cobieZoneImportSummary.zoneDescription = cobieZoneImport.zoneDescription;

        if (!Objects.isNull(cobieZoneImport.spaceNames)) {
            cobieZoneImportSummary.roomNumbers = Arrays.asList(cobieZoneImport.spaceNames.split(";"));
            cobieZoneImportSummary.roomNumbers = cobieZoneImportSummary.roomNumbers.stream().map(String::trim)
                    .collect(Collectors.toList());
        }

        cobieZoneImportSummary.facilityRef = cobieFileImport.facilityRef;

        return cobieZoneImportSummary;
    }

    private COBieZoneImport buildCOBieZoneImport(COBieZoneImportSummary cobieZoneImportSummary) {
        COBieZoneImport cobieZoneImport = new COBieZoneImport();

        cobieZoneImport._id = cobieZoneImportSummary._id;
        cobieZoneImport.cobieFileImportId = cobieZoneImportSummary.cobieFileImportId;
        cobieZoneImport.createUserEmail = cobieZoneImportSummary.createUserEmail;
        cobieZoneImport.createdDate = cobieZoneImportSummary.createdDate;
        cobieZoneImport.externalSystemName = cobieZoneImportSummary.externalSystemName;
        cobieZoneImport.externalObjectTypeCode = cobieZoneImportSummary.externalObjectTypeCode;
        cobieZoneImport.externalObjectId = cobieZoneImportSummary.externalObjectId;
        cobieZoneImport.selectIndicator = cobieZoneImportSummary.selectIndicator;
        cobieZoneImport.statusCode = cobieZoneImportSummary.statusCode;
        cobieZoneImport.processErrorMessage = cobieZoneImportSummary.processErrorMessage;

        cobieZoneImport.zoneName = cobieZoneImportSummary.zoneName;
        cobieZoneImport.zoneCategory = cobieZoneImportSummary.zoneCategory;
        cobieZoneImport.spaceNames = String.join(";", cobieZoneImportSummary.roomNumbers);
        cobieZoneImport.zoneDescription = cobieZoneImportSummary.zoneDescription;

        return cobieZoneImport;
    }

    // Type
    public List<COBieTypeImport> getCOBieTypeImportsByFileImportId(String fileImportId) {
        return cobieTypeImportDao.findTypesByFileImportId(fileImportId);
    }

    public void updateCOBieTypeErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieTypeImportDao.updateCOBieTypeErrorMessageByIdList(cobieErrorMessageIdList);
    }

    // Component
    public List<COBieComponentImport> getCOBieComponentImportsByFileImportId(String fileImportId) {
        return cobieComponentImportDao.findComponentsByFileImportId(fileImportId);
    }

    public void updateCOBieComponentErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieComponentImportDao.updateCOBieComponentErrorMessageByIdList(cobieErrorMessageIdList);
    }

    // Equipment (Component + Type)
    public List<COBieEquipmentImport> getCOBieEquipmentImportsByFileImportId(String fileImportId) {
        List<COBieComponentImport> componentImports = cobieComponentImportDao
                .findComponentsByFileImportId(fileImportId);
        List<COBieTypeImport> typeImports = cobieTypeImportDao.findTypesByFileImportId(fileImportId);
        return buildEquipmentImports(componentImports, typeImports);
    }

    public List<COBieEquipmentImport> getCOBieEquipmentImportsByIdList(List<COBieEquipmentImportIds> idList) {
        List<String> componentIdList = getComponentIdList(idList);
        List<String> typeIdList = getTypeIdList(idList);

        List<COBieComponentImport> componentImports = cobieComponentImportDao.findComponentsByIdList(componentIdList);
        List<COBieTypeImport> typeImports = cobieTypeImportDao.findTypesByIdList(typeIdList);
        return buildEquipmentImports(componentImports, typeImports);
    }

    protected List<String> getComponentIdList(List<COBieEquipmentImportIds> idList) {
        List<String> componentIdList = new ArrayList<>();
        for (COBieEquipmentImportIds ids : idList) {
            componentIdList.add(ids.cobieComponentImportId);
        }
        return componentIdList;
    }

    protected List<String> getTypeIdList(List<COBieEquipmentImportIds> idList) {
        List<String> typeIdList = new ArrayList<>();
        for (COBieEquipmentImportIds ids : idList) {
            typeIdList.add(ids.cobieTypeImportId);
        }
        return typeIdList;
    }

    protected List<COBieEquipmentImport> buildEquipmentImports(List<COBieComponentImport> componentImports,
            List<COBieTypeImport> typeImports) {
        List<COBieEquipmentImport> equipmentImports = new ArrayList<>();
        for (COBieComponentImport componentImport : componentImports) {
            for (COBieTypeImport typeImport : typeImports) {
                if (componentImport.rpieIndexNumber.equals(typeImport.rpieIndexNumber)) {
                    COBieEquipmentImport equipmentImport = new COBieEquipmentImport();
                    equipmentImport.componentImport = componentImport;
                    equipmentImport.typeImport = typeImport;
                    equipmentImports.add(equipmentImport);
                }
            }
        }
        return equipmentImports;
    }

    public void saveCOBieEquipmentImport(COBieEquipmentImport cobieEquipmentImport, boolean needsValidated) {
        if (needsValidated) {
            validateSaveCOBieEquipmentImport(cobieEquipmentImport);
        }

        cobieEquipmentImport.componentImport.statusCode = COBieStatusCode.READY_TO_PROCESS;
        cobieComponentImportDao.update(cobieEquipmentImport.componentImport);

        cobieEquipmentImport.typeImport.statusCode = COBieStatusCode.READY_TO_PROCESS;
        cobieTypeImportDao.update(cobieEquipmentImport.typeImport);
    }

    public void deleteCOBieEquipmentImports(List<COBieEquipmentImportIds> cobieEquipmentImportIds) {
        List<ObjectId> cobieComponentImportObjectIds = new ArrayList<>();
        List<ObjectId> cobieTypeImportObjectIds = new ArrayList<>();
        for (COBieEquipmentImportIds cobieEquipmentImportId : cobieEquipmentImportIds) {
            cobieComponentImportObjectIds.add(new ObjectId(cobieEquipmentImportId.cobieComponentImportId));
            cobieTypeImportObjectIds.add(new ObjectId(cobieEquipmentImportId.cobieTypeImportId));
        }
        cobieComponentImportDao.deleteByIds(cobieComponentImportObjectIds);
        cobieTypeImportDao.deleteByIds(cobieTypeImportObjectIds);
    }

    // Attribute
    public List<COBieAttributeImport> getCOBieAttributeImportsByFileImportId(String fileImportId) {
        return cobieAttributeImportDao.findAttributesByFileImportId(fileImportId);
    }

    public List<COBieAttributeImport> getCOBieAttributeImportsByIdList(List<String> idList) {
        return cobieAttributeImportDao.findAttributesByIdList(idList);
    }

    public void saveCOBieAttributeImport(COBieAttributeImport cobieAttributeImport) {
        cobieAttributeImport.statusCode = COBieStatusCode.READY_TO_PROCESS;
        cobieAttributeImportDao.update(cobieAttributeImport);
    }

    public void deleteCOBieAttributeImports(List<String> cobieAttributeImportIds) {
        List<ObjectId> cobieAttributeImportObjectIds = new ArrayList<>();
        for (String id : cobieAttributeImportIds) {
            cobieAttributeImportObjectIds.add(new ObjectId(id));
        }
        cobieAttributeImportDao.deleteByIds(cobieAttributeImportObjectIds);
    }

    public void updateCOBieAttributeErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieAttributeImportDao.updateCOBieAttributeErrorMessageByIdList(cobieErrorMessageIdList);
    }

    public ESearchEngine getCOBieSearchEngine() {
        return searchHelper.getSearchEngine(getConfigValue(SEARCH_ENGINE));
    }

    private List<String> getCOBieTextSearchFields() {
        return searchHelper.getSearchConfigValue(getConfigValue(TEXT_SEARCH_FIELDS));
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if (config != null) {
            return config.value;
        } else {
            return null;
        }
    }

    protected void validateSaveCOBieEquipmentImport(COBieEquipmentImport cobieEquipmentImport) {
        COBieComponentImport component = cobieEquipmentImport.componentImport;
        COBieFileImport cobieFileImport = cobieFileImportDao
                .findById(cobieEquipmentImport.componentImport.cobieFileImportId);

        String id = component.getId();
        List<COBieComponentImport> components = cobieComponentImportDao
                .findByRpieIndexNumber(component.cobieFileImportId, component.rpieIndexNumber);
        if ((components != null) && (!components.isEmpty())) {
            List<String> idList = getIdListFromComponentImports(components);
            if (id != null) {
                idList.remove(id);
            }
            if (!idList.isEmpty()) {
                for (COBieComponentImport componentImport : components) {
                    COBieFileImport fileImport = cobieFileImportDao.findById(componentImport.cobieFileImportId);
                    if (!componentImport.getId().equals(component.getId()) && cobieFileImport.facilityRef.facilityNumber
                            .equals(fileImport.facilityRef.facilityNumber)) {
                        throw new ApplicationException(EQUIPMENT_IMPORT_ALREADY_EXISTS);
                    }
                }
            }
        }

        COBieTypeImport type = cobieEquipmentImport.typeImport;
        id = type.getId();
        List<COBieTypeImport> types = cobieTypeImportDao.findByRpieIndexNumber(type.cobieFileImportId,
                type.rpieIndexNumber);
        if ((types != null) && (!types.isEmpty())) {
            List<String> idList = getIdListFromTypeImports(types);
            if (id != null) {
                idList.remove(id);
            }
            if (!idList.isEmpty()) {
                for (COBieTypeImport typeImport : types) {
                    COBieFileImport fileImport = cobieFileImportDao.findById(typeImport.cobieFileImportId);
                    if (!typeImport.getId().equals(type.getId()) && cobieFileImport.facilityRef.facilityNumber
                            .equals(fileImport.facilityRef.facilityNumber)) {
                        throw new ApplicationException(EQUIPMENT_IMPORT_ALREADY_EXISTS);
                    }
                }
            }
        }
    }

    private List<String> getIdListFromComponentImports(List<COBieComponentImport> components) {
        List<String> idList = new ArrayList<>();
        for (COBieComponentImport component : components) {
            idList.add(component.getId());
        }
        return idList;
    }

    private List<String> getIdListFromTypeImports(List<COBieTypeImport> types) {
        List<String> idList = new ArrayList<>();
        for (COBieTypeImport type : types) {
            idList.add(type.getId());
        }
        return idList;
    }
}
