package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.BusinessSummary;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.abi.MergeBusinessInfo;
import logicole.common.datamodels.general.search.SimpleSearchResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.item.ItemManager;
import logicole.servers.abi.business.production.ABiCatalogManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.dao.BusinessDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.lang.reflect.Field;
import java.util.*;
import java.util.regex.Pattern;

@ApplicationScoped
public class BusinessManager extends BaseManager {

    @Inject
    private BusinessDao businessDao;
    @Inject
    private ItemManager itemManager;
    @Inject
    private ABiCatalogManager aBiCatalogManager;
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private BusinessValidator businessValidator;

    public Business getBusinessById(String id) {
        return businessDao.findById(id);
    }

    public Business saveBusiness(Business business){

        businessValidator.validateBeforeBusinessUpsert(business);
        businessValidator.checkForBusinessNameDuplicates(business, null);

        if (business.getId() != null){
            Business oldBusiness = businessDao.findById(business.getId());
            if (oldBusiness != null){
                Business result = updateBusiness(oldBusiness, business);
                if ( !oldBusiness.businessName.equals(business.businessName) ) {
                    populateBusinessRefs(oldBusiness.businessName, business);
                }
                return result;
            } else {
                Business insertedBusiness = insertBusiness(business);
                return insertedBusiness;
            }

        } else {
            return insertBusiness(business);
        }
    }

    public void populateBusinessRefs(String manufacturer, Business business) {
        itemManager.populateBusinessRefsForManufacturer(manufacturer, business.getRef());
        aBiCatalogManager.populateBusinessRefsForManufacturer(manufacturer, business.getRef());
        abiStagingManager.populateBusinessRefsForManufacturer(manufacturer, business.getRef());
    }

    public Business updateBusiness(Business oldBusiness, Business newBusiness) {

        if ( !oldBusiness.businessName.equalsIgnoreCase(newBusiness.businessName) &&
                !businessDao.isBusinessNameDuplicate(oldBusiness)) {
            if (newBusiness.associatedBusinessNames == null ){
                newBusiness.associatedBusinessNames = new ArrayList<>();
            }
            newBusiness.associatedBusinessNames.add(oldBusiness.businessName);
        }

        List<String> fieldNames = getBusinessAttributes();
        List<Field> modelFields = null;
        if ((Objects.isNull(fieldNames)) || (fieldNames.isEmpty())) {
            modelFields = getAllModelFields();
        } else {
            modelFields = getSelectedCatalogModelFields(fieldNames);
        }
        List<Field> changedFields = getChangedFields(oldBusiness, newBusiness, modelFields);

        return businessDao.updateBusiness(newBusiness, changedFields);
    }

    private boolean containsCaseInsensitive(String businessName, List<String> associatedBusinessNames){
        return associatedBusinessNames.stream().anyMatch(value -> value.replace("-", "").equalsIgnoreCase(businessName));
    }

    public List<Field> getAllModelFields() {
        return Arrays.asList(Business.class.getFields());
    }

    private List<Field> getSelectedCatalogModelFields(List<String> fieldNames) {
        List<Field> fields = new ArrayList<>();
        Class modelClass = Business.class;
        do {
            for (Field field : modelClass.getDeclaredFields()) {
                String fieldName = field.getName();
                if (fieldNames.contains(fieldName)) {
                    fields.add(field);
                }
            }
            modelClass = modelClass.getSuperclass();
        } while (modelClass != null);
        return fields;
    }

    private List<String> getBusinessAttributes() {
        List<String> attributes = new ArrayList<>();

        attributes.add("businessName");
        attributes.add("isActive");
        attributes.add("isEconomicallyDisadvantagedWomanOwnedSmallBusiness");
        attributes.add("isHubzoneSmallBusiness");
        attributes.add("isManufacturer");
        attributes.add("isServiceDisabledVeteranOwnedSmallBusiness");
        attributes.add("isSmallBusiness");
        attributes.add("isSmallDisadvantagedBusiness");
        attributes.add("isVerified");
        attributes.add("isVeteranOwnedSmallBusiness");
        attributes.add("isWomanOwnedSmallBusiness");
        attributes.add("prefix");
        attributes.add("associatedBusinessNames");
        return attributes;
    }

    private List<Field> getChangedFields(Business leftItem, Business rightItem, List<Field> fieldList) {
        List<Field> changedFields = new ArrayList<>();
        for (Field field : fieldList) {
            try {
                Object leftVal = field.get(leftItem);
                Object rightVal = field.get(rightItem);
                if (!Objects.equals(leftVal, rightVal)) {
                    changedFields.add(field);
                }
            } catch (IllegalAccessException e) {
                throw new ApplicationException("Error getting changed fields.", e);
            }
        }
        return changedFields;
    }

    public Integer deleteBusiness(Business business) {
        businessDao.deleteById(business.getId());
        return 0;
    }

    public SimpleSearchResult<BusinessSummary> getBusinessSearchResults(String searchText) {
        SimpleSearchResult<BusinessSummary> result = new SimpleSearchResult<>();
        result.total = businessDao.getBusinessSearchResultsCount(searchText);
        Integer limit = 500;
        result.limit = limit;
        List<Business> records = businessDao.getBusinessSearchResults(searchText, limit);

        List<String> nameList = new ArrayList<>();
        records.forEach(business
                -> nameList.add(business.businessName));

        Map<String, Long> m = itemManager.getItemRecordCountForManufacturerMap(nameList);
        for (Business record: records){
            BusinessSummary summary = new BusinessSummary();
            summary._id = record._id;
            summary.businessName = record.businessName;
            summary.isManufacturer = record.isManufacturer;
            summary.isVerified = record.isVerified;
            summary.isActive = record.isActive;
            summary.itemRecordReferenceCount = m.get(record.businessName);
            result.results.add(summary);
        }
        return result;
    }

    public List<BusinessSummary> getAllBusinesses() {
        List<BusinessSummary> results = new ArrayList<>();
        List<Business> records = businessDao.getAllData();

        List<String> nameList = new ArrayList<>();
        records.forEach(business
                -> nameList.add(business.businessName));

        Map<String, Long> m = itemManager.getItemRecordCountForManufacturerMap(nameList);
        for (Business record: records){
            BusinessSummary summary = new BusinessSummary();
            summary._id = record._id;
            summary.businessName = record.businessName;
            summary.isManufacturer = record.isManufacturer;
            summary.isVerified = record.isVerified;
            summary.isActive = record.isActive;
            summary.itemRecordReferenceCount = m.get(record.businessName);
            results.add(summary);
        }
        return results;
    }

    public List<BusinessSummary> getBusinessesNeedingReview(){
        List<BusinessSummary> results = new ArrayList<>();
        List<Business> records = businessDao.getBusinessesNeedingReview();

        List<String> nameList = new ArrayList<>();
        records.forEach(business
                -> nameList.add(business.businessName));

        Map<String, Long> m = itemManager.getItemRecordCountForManufacturerMap(nameList);
        for (Business record: records){
            BusinessSummary summary = new BusinessSummary();
            summary._id = record._id;
            summary.businessName = record.businessName;
            summary.isManufacturer = record.isManufacturer;
            summary.isVerified = record.isVerified;
            summary.isActive = record.isActive;
            summary.itemRecordReferenceCount = m.get(record.businessName);
            results.add(summary);
        }
        return results;
    }

    public SearchResult<Business> searchForBusinesses(SearchInput searchInput) {
        String searchText = searchInput.searchText.trim();
        boolean firstToken = true;
        StringBuilder patternString = new StringBuilder();
        String[] tokenArray = searchText.split("\\s+");
        for (String token : tokenArray) {
            token = token.trim();
            if (token.length() < 1) continue;
            if (firstToken) {
                patternString = new StringBuilder(token);
                firstToken = false;
            } else {
                patternString.append(".+").append(token);
            }
        }
        Pattern pattern = Pattern.compile(patternString.toString(), Pattern.CASE_INSENSITIVE);

        return businessDao.getBusinessesByPattern(pattern, searchInput.resultSetOffset, searchInput.resultSetSize);
    }

    public Business mergeBusinesses(MergeBusinessInfo info) {
        Business primary = info.primaryBusiness;
        List<Business> associatedList = businessDao.getBusinessesByIds(info.associatedIds);

        List<String> associatedNames = new ArrayList<>();
        for (Business b: associatedList){
            associatedNames.add(b.businessName);
            if (b.associatedBusinessNames != null){
                associatedNames.addAll(b.associatedBusinessNames);
            }
        }
        businessValidator.validateBeforeBusinessUpsert(primary);
        businessValidator.checkForBusinessNameDuplicates(primary, associatedNames);

        /*
        for (Business associated: associatedList){
            primary.associatedBusinessNames.add(associated.businessName);
            primary.associatedBusinessNames.addAll(associated.associatedBusinessNames);
            truthifyBusiness(primary, associated);
        }
        */

        for (Business associated: associatedList) {
            populateBusinessRefs(associated.businessName, primary);
            businessDao.delete(associated); //delete associated comes before save primary because of the duplicate checking
        }
        return saveBusiness(primary);
    }

    private void truthifyBusiness(Business primary, Business associated){
        if ((primary.isManufacturer == null || !primary.isManufacturer)
        && associated.isManufacturer != null && associated.isManufacturer){
            primary.isManufacturer = Boolean.TRUE;
        }
        if ((primary.isActive == null || !primary.isActive)
                && associated.isActive != null && associated.isActive){
            primary.isActive = Boolean.TRUE;
        }
        if ((primary.isVerified == null || !primary.isVerified)
                && associated.isVerified != null && associated.isVerified){
            primary.isVerified = Boolean.TRUE;
        }
        if ((primary.isEconomicallyDisadvantagedWomanOwnedSmallBusiness == null || !primary.isEconomicallyDisadvantagedWomanOwnedSmallBusiness)
                && associated.isEconomicallyDisadvantagedWomanOwnedSmallBusiness != null && associated.isEconomicallyDisadvantagedWomanOwnedSmallBusiness){
            primary.isEconomicallyDisadvantagedWomanOwnedSmallBusiness = Boolean.TRUE;
        }
        if ((primary.isHubzoneSmallBusiness == null || !primary.isHubzoneSmallBusiness )
                && associated.isHubzoneSmallBusiness != null && associated.isHubzoneSmallBusiness){
            primary.isHubzoneSmallBusiness = Boolean.TRUE;
        }
        if ((primary.isServiceDisabledVeteranOwnedSmallBusiness == null || !primary.isServiceDisabledVeteranOwnedSmallBusiness )
                && associated.isServiceDisabledVeteranOwnedSmallBusiness != null && associated.isServiceDisabledVeteranOwnedSmallBusiness){
            primary.isServiceDisabledVeteranOwnedSmallBusiness = Boolean.TRUE;
        }
        if ((primary.isSmallBusiness == null || !primary.isSmallBusiness )
                && associated.isSmallBusiness != null && associated.isSmallBusiness){
            primary.isSmallBusiness = Boolean.TRUE;
        }
        if ((primary.isSmallDisadvantagedBusiness == null || !primary.isSmallDisadvantagedBusiness )
                && associated.isSmallDisadvantagedBusiness != null && associated.isSmallDisadvantagedBusiness){
            primary.isSmallDisadvantagedBusiness = Boolean.TRUE;
        }
        if ((primary.isVeteranOwnedSmallBusiness == null || !primary.isVeteranOwnedSmallBusiness )
                && associated.isVeteranOwnedSmallBusiness != null && associated.isVeteranOwnedSmallBusiness){
            primary.isVeteranOwnedSmallBusiness = Boolean.TRUE;
        }
        if ((primary.isWomanOwnedSmallBusiness == null || !primary.isWomanOwnedSmallBusiness )
                && associated.isWomanOwnedSmallBusiness != null && associated.isWomanOwnedSmallBusiness){
            primary.isWomanOwnedSmallBusiness = Boolean.TRUE;
        }
    }

    public List<Business> getBusinessesByIds(List<String> ids){
        return businessDao.getBusinessesByIds(ids);
    }

    public Business getBusinessByName(String businessName) {
        return businessDao.getBusinessByName(businessName);
    }

    public Business insertBusiness(Business business) {
        return businessDao.insert(business);
    }

    public Business checkManufacturerName(String businessName){
        Business foundBusiness = businessDao.findBusinessByName(businessName);

        if (foundBusiness != null){
            populateBusinessRefs(businessName, foundBusiness);
            return foundBusiness;
        } else {
            Business savedBusiness = saveBusiness( new Business(businessName) );
            populateBusinessRefs(businessName, savedBusiness);
            return savedBusiness;
        }

    }
}
