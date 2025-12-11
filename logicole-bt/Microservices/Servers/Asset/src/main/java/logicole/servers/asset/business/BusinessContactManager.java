package logicole.servers.asset.business;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.businesscontact.EBusinessContactType;
import logicole.common.datamodels.asset.businesscontact.EMenuSelectionFields;
import logicole.common.datamodels.asset.businesscontact.FindContactsQuery;
import logicole.common.datamodels.asset.businesscontact.Personnel;
import logicole.common.datamodels.asset.businesscontact.Services;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContact;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContactDetail;
import logicole.common.datamodels.realpropertyproject.project.ProjectBusinessContact;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.asset.dao.AssetConfigurationDao;
import logicole.servers.asset.dao.BusinessContactDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class BusinessContactManager extends BaseManager {

    @Inject
    private BusinessContactDao businessContactDao;
    @Inject
    private AssetConfigurationDao assetConfigurationDao;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private SearchHelper searchHelper;

    private static final String BUSINESS_CONTACT_DOES_NOT_EXIST_MESSAGE_STRING = "The Business Contact does not exist.";
    private static final String BUSINESS_CONTACT_DUPLICATE_MESSAGE_STRING = "This Business Contact already exists for this organization.";
    private static final String TBD = "To Be Determined";

    public List<BusinessContact> findContacts(FindContactsQuery findContactsQuery) {
        List<String> dbSearchFields = getDbSearchFields(findContactsQuery.searchFields,
                findContactsQuery.specificSkill, findContactsQuery.specificTypes);
        return businessContactDao.findContacts(findContactsQuery, dbSearchFields, this.getCurrentUser().currentOrgId);
    }

    private List<String> getDbSearchFields(List<String> searchFields, String specificSkill,
                                           List<String> specificTypes) {
        List<String> dbSearchFields = new ArrayList<>();

        if (searchFields.isEmpty()) {

            for (EMenuSelectionFields eMenuSelectionFields : EMenuSelectionFields.values()) {
                dbSearchFields.add(eMenuSelectionFields.field);
            }

        } else {

            for (String searchField : searchFields) {
                EMenuSelectionFields eField = EMenuSelectionFields.fromString(searchField);
                if (eField != null) {
                    eField = EMenuSelectionFields.fromString(searchField);
                    dbSearchFields.add(eField.field);
                }
            }

            if (!StringUtil.isEmptyOrNull(specificSkill)) {
                dbSearchFields.add(EMenuSelectionFields.SKILL.field);
            }

            for (String specificType : specificTypes) {
                if (!StringUtil.isEmptyOrNull(specificType)) {
                    dbSearchFields.add(EMenuSelectionFields.TYPES.field);
                }
            }

        }

        return dbSearchFields;
    }

    public BusinessContact getBusinessContactById(String id) {
        BusinessContact businessContact = null;

        if (!StringUtil.isBlankOrNull(id)) {
            businessContact = businessContactDao.findById(id);
        }

        if (businessContact == null) {
            throw new ApplicationException(BUSINESS_CONTACT_DOES_NOT_EXIST_MESSAGE_STRING);
        }

        return businessContact;
    }

    public BusinessContact addBusinessContactTypeToBusinessContact(String businessContactId,
                                                                   EBusinessContactType type) {
        // Adds the specified BusinessContactType to the BusinessContact IF the BusinessContact has any Services
        BusinessContact businessContact = getBusinessContactById(businessContactId);

        if (ListUtil.isEmpty(businessContact.services)) {
            // No action needed
        } else {
            if (ListUtil.isEmpty(businessContact.types)) {
                businessContact.types = new ArrayList<>();
            }
            if (!businessContact.types.contains(type)) {
                businessContact.types.add(type);
                businessContactDao.update(businessContact);
            }
        }

        return businessContact;
    }

    public List<BusinessContact> getBusinessContacts(String isActive) {
        return businessContactDao.getBusinessContacts(isActive, this.getCurrentUser().currentOrgId);
    }

    public BusinessContact getBusinessContactByContactId(String contactId) {
        return businessContactDao.getBusinessContactByContactId(contactId);
    }

    public List<BusinessContact> getBusinessContactsByContactIds(List<String> contactIds) {
        return businessContactDao.getBusinessContactsByContactIds(contactIds);
    }

    public List<FacilityBusinessContactDetail> getBusinessContactsByIds(List<FacilityBusinessContact> contacts) {
        List<String> contactIds = new ArrayList<>();
        contacts.forEach(businessContact -> contactIds.add(businessContact.businessContactRef.id));
        List<BusinessContact> businessContacts = businessContactDao.findByIds(contactIds);
        List<FacilityBusinessContactDetail> facilityBusinessContacts = new ArrayList<>();

        if (businessContacts.size() > 0) {
            for (FacilityBusinessContact facilityContact: contacts) {
                for (BusinessContact businessContact : businessContacts) {
                    if (facilityContact.businessContactRef.id.equals(businessContact.getId())){
                        FacilityBusinessContactDetail facilityBusinessContactDetail = new FacilityBusinessContactDetail();
                        facilityBusinessContactDetail.businessContactRef = businessContact.getRef();
                        facilityBusinessContactDetail.address = businessContact.address;
                        facilityBusinessContactDetail.facilityOrgFunctionRef = facilityContact.facilityOrgFunctionRef;
                        if (businessContact.get_isDeleted()) {
                            facilityBusinessContactDetail.isDeleted = true;
                            facilityBusinessContactDetail.businessContactRef.name += " (DELETED)";
                        }
                        if (businessContact.contacts.size() > 0 && facilityContact.contactId != null) {
                            for (Contact contact : businessContact.contacts) {
                                if (facilityContact.contactId.equals(contact.contactId)) {
                                    facilityBusinessContactDetail.contacts.add(contact);
                                }
                            }
                        }
                        facilityBusinessContacts.add(facilityBusinessContactDetail);
                        break;
                    }
                }

            }
        }

        return facilityBusinessContacts;
    }

    public List<ProjectBusinessContact> getBusinessContactsByBusinessContactIds(List<ProjectBusinessContact> contacts) {
        List<String> contactIds = new ArrayList<>();
        contacts.forEach(businessContact -> contactIds.add(businessContact.businessContactRef.id));
        List<BusinessContact> businessContacts = businessContactDao.findByIds(contactIds);
        List<ProjectBusinessContact> projectBusinessContacts = new ArrayList<>();

        if (businessContacts.size() > 0) {
            for (ProjectBusinessContact projectContact: contacts) {
                for (BusinessContact businessContact : businessContacts) {
                    if (projectContact.businessContactRef.id.equals(businessContact.getId())){
                        ProjectBusinessContact projectBusinessContactDetail = new ProjectBusinessContact();
                        projectBusinessContactDetail.businessContactRef = businessContact.getRef();
                        projectBusinessContactDetail.address = businessContact.address;
                        if (businessContact.get_isDeleted()) {
                            projectBusinessContactDetail.isBusinessContactDeleted = true;
                            projectBusinessContactDetail.businessContactRef.name += " (DELETED)";
                        }
                        if (businessContact.contacts.size() > 0 && projectContact.contact != null) {
                            for (Contact contact : businessContact.contacts) {
                                if (projectContact.contact.contactId.equals(contact.contactId)) {
                                    projectBusinessContactDetail.contact = contact;
                                }
                            }
                        }
                        projectBusinessContacts.add(projectBusinessContactDetail);
                        break;
                    }
                }
            }
        }

        return projectBusinessContacts;
    }

    public BusinessContact createNewBusinessContact(BusinessContact businessContact) {
        validateBusinessContactName(businessContact, true);
        removeServiceWithoutSkills(businessContact);
        validateAndAssignPersonnelIds(businessContact);
        checkForMultipleTBD(businessContact);
        validateAndAssignContactIds(businessContact);
        validateQuality(businessContact);
        return businessContactDao.insert(businessContact);
    }

    public BusinessContact saveBusinessContact(BusinessContact businessContact) {
        this.removeServiceWithoutSkills(businessContact);
        this.validateAndAssignPersonnelIds(businessContact);
        this.checkForMultipleTBD(businessContact);
        this.validateAndAssignContactIds(businessContact);
        return businessContactDao.update(businessContact);
    }

    private void removeServiceWithoutSkills(BusinessContact businessContact) {
        businessContact.services.removeIf(services -> services.skillRef == null);
    }

    private void validateAndAssignPersonnelIds(BusinessContact businessContact) {
        for (Services s : businessContact.services) {
            List<Personnel> tempPersonnel = new ArrayList<>();
            for (Personnel p : s.personnel) {
                if (!StringUtil.isEmptyOrNull(p.contact.lastName)) {
                    if (StringUtil.isEmptyOrNull(p.personnelId)) {
                        p.personnelId = stringUtil.getUUID();

                    }
                    tempPersonnel.add(p);
                }
            }
            s.personnel = tempPersonnel;
        }
    }

    private void checkForMultipleTBD(BusinessContact businessContact) {
        if (businessContact.services.stream().filter(skill -> skill.skillRef.name.equalsIgnoreCase(TBD)).collect(Collectors.toList()).size() > 1){
            Services tbdService = new Services();
            List<Services> tempService = new ArrayList<>();
            List<Personnel> tbdPersonnel = new ArrayList<>();
            for (Services s : businessContact.services) {
                 if (!s.skillRef.name.equalsIgnoreCase(TBD)){
                    tempService.add(s);
                } else {
                    tbdService.skillRef = s.skillRef;
                    tbdService.defaultLaborRate = s.defaultLaborRate;
                    for (Personnel p : s.personnel) {
                        tbdPersonnel.add(p);
                    }
                }
            }
            tbdService.personnel = tbdPersonnel;
            tempService.add(tbdService);
            businessContact.services = tempService;
        }
    }

    private void validateAndAssignContactIds(BusinessContact businessContact) {
        if (!ListUtil.isEmpty(businessContact.contacts)) {
            businessContact.contacts.removeIf(contact -> isContactEmpty(contact));
            for (Contact c: businessContact.contacts) {
                fixNamesAndSetContactId(c);
            }
        }
    }

    private boolean isContactEmpty(Contact contact) {
        return (StringUtil.isBlankOrNull(contact.firstName)
                && StringUtil.isBlankOrNull(contact.lastName)
                && StringUtil.isBlankOrNull(contact.title)
                && StringUtil.isBlankOrNull(contact.dutyTitle)
                && StringUtil.isBlankOrNull(contact.rankGrade)
                && (ListUtil.isEmpty(contact.phoneNumbers))
                && StringUtil.isBlankOrNull(contact.email)
                && StringUtil.isBlankOrNull(contact.website)
                && StringUtil.isBlankOrNull(contact.division));
    }

    private void fixNamesAndSetContactId(Contact contact) {
        if (contact.lastName == null) {
            contact.lastName = "";
        }
        if (contact.firstName == null) {
            contact.firstName = "";
        }
        if (StringUtil.isBlankOrNull(contact.contactId)) {
            contact.contactId = stringUtil.getUUID();
        }
    }

    public BusinessContact saveBusinessContactInformation(BusinessContact updates) {
        BusinessContact businessContact = businessContactDao.findById(updates.getId());

        businessContact.types = updates.types;
        businessContact.name = updates.name;
        businessContact.isQualityAssuranceOrganization = updates.isQualityAssuranceOrganization;
        businessContact.qualityControlPercent = updates.qualityControlPercent;
        businessContact.qualityAssurancePercent = updates.qualityAssurancePercent;

        validateBusinessContactName(businessContact, false);
        validateAndAssignPersonnelIds(businessContact);
        validateAndAssignContactIds(businessContact);
        validateQuality(businessContact);

        return businessContactDao.update(updates);
    }

    private void validateQuality(BusinessContact businessContact) {
        validateQualityAssuranceOrganization(businessContact);
        validateQualityControlSamplePercent(businessContact);
        validateQualityAssuranceSamplePercent(businessContact);
    }

    private void validateQualityAssuranceOrganization(BusinessContact businessContact) {
        int numberOfQualityAssuranceEvaluators = determineNumberOfQualityAssuranceEvaluators(businessContact);
        if (businessContact.isQualityAssuranceOrganization && numberOfQualityAssuranceEvaluators == 0) {
            throw new ApplicationException("A Quality Assurance Evaluator is required to set the Business Contact to be a Quality Assurance Organization.");
        }
        
        boolean canBeQualityAssuranceOrganization = businessContact.types.contains(EBusinessContactType.ENVIRONMENTAL_SERVICE_OUTSOURCED)
                || businessContact.types.contains(EBusinessContactType.MAINTENANCE_ACTIVITY_OUTSOURCED) 
                || businessContact.types.contains(EBusinessContactType.ENVIRONMENTAL_SERVICE_IN_HOUSE)
                || businessContact.types.contains(EBusinessContactType.MAINTENANCE_ACTIVITY_IN_HOUSE)
                || businessContact.types.contains(EBusinessContactType.GOVERNMENT_AGENCY);
        
        if (businessContact.isQualityAssuranceOrganization && !canBeQualityAssuranceOrganization) {
        	String errorMessage = "Business Contact can be established as a Quality Assurance Organization with one of the following types: ";
                 errorMessage += EBusinessContactType.ENVIRONMENTAL_SERVICE_IN_HOUSE.displayText + ", ";
                 errorMessage += EBusinessContactType.ENVIRONMENTAL_SERVICE_OUTSOURCED.displayText + ", ";
                 errorMessage += EBusinessContactType.MAINTENANCE_ACTIVITY_IN_HOUSE.displayText + ", ";
                 errorMessage += EBusinessContactType.MAINTENANCE_ACTIVITY_OUTSOURCED.displayText + ".";
                 errorMessage += EBusinessContactType.GOVERNMENT_AGENCY.displayText + ".";
                 throw new ApplicationException(errorMessage);
        }

        if (!businessContact.isQualityAssuranceOrganization
                && (businessContact.qualityAssurancePercent == null || businessContact.qualityAssurancePercent == 0)
                && businessContactDao.isThereNoOtherQualityAssuranceOrgInAncestry(businessContact)
                && businessContactDao.isThereOtherQualityAssurancePercentInAncestry(businessContact)) {
            throw new ApplicationException("The Business Contact cannot be changed from being a Quality Assurance Organization while there exists a Quality Assurance Sampling % for the organization.");
        }

    }

    private void validateQualityControlSamplePercent(BusinessContact businessContact) {
        int numberOfQualityControlInspectors = determineNumberOfQualityControlInspectors(businessContact);

        boolean isContactTypeMaintenanceOrEnvironmental = businessContact.types.contains(EBusinessContactType.ENVIRONMENTAL_SERVICE_IN_HOUSE)
                || businessContact.types.contains(EBusinessContactType.MAINTENANCE_ACTIVITY_IN_HOUSE)
                || businessContact.types.contains(EBusinessContactType.ENVIRONMENTAL_SERVICE_OUTSOURCED)
                || businessContact.types.contains(EBusinessContactType.MAINTENANCE_ACTIVITY_OUTSOURCED)
                || businessContact.types.contains(EBusinessContactType.GOVERNMENT_AGENCY);

        if (businessContact.qualityControlPercent != null
                && (businessContact.qualityControlPercent < 0 || businessContact.qualityControlPercent > 100)) {
            throw new ApplicationException("The Quality Control Sampling % must contain a value between 0 and 100.");
        }

        if (!isContactTypeMaintenanceOrEnvironmental && businessContact.qualityControlPercent != null
                && businessContact.qualityControlPercent > 0) {
            String errorMessage = "A Quality Control Sampling % can only exist for the types of ";
            errorMessage += EBusinessContactType.ENVIRONMENTAL_SERVICE_IN_HOUSE.displayText + ", ";
            errorMessage += EBusinessContactType.ENVIRONMENTAL_SERVICE_OUTSOURCED.displayText + ", ";
            errorMessage += EBusinessContactType.MAINTENANCE_ACTIVITY_IN_HOUSE.displayText + ", ";
            errorMessage += EBusinessContactType.MAINTENANCE_ACTIVITY_OUTSOURCED.displayText + ".";
            errorMessage += EBusinessContactType.GOVERNMENT_AGENCY.displayText + ".";
            throw new ApplicationException(errorMessage);
        }

        if (businessContact.qualityControlPercent != null
                && businessContact.qualityControlPercent > 0 && numberOfQualityControlInspectors == 0) {
            throw new ApplicationException("A Quality Control Inspector is required to be able to set the Quality Control Sampling %.");
        }

        if ((numberOfQualityControlInspectors > 0 && businessContact.qualityControlPercent == null) ||
                (numberOfQualityControlInspectors == 0 && businessContact.qualityControlPercent != null)) {
            businessContact.qualityControlPercent = 0;
        }
    }

    private void validateQualityAssuranceSamplePercent(BusinessContact businessContact) {
        boolean isOutsourced = businessContact.types.contains(EBusinessContactType.ENVIRONMENTAL_SERVICE_OUTSOURCED)
                || businessContact.types.contains(EBusinessContactType.MAINTENANCE_ACTIVITY_OUTSOURCED);

        if (businessContact.qualityAssurancePercent != null
                && (businessContact.qualityAssurancePercent < 0 || businessContact.qualityAssurancePercent > 100)) {
            throw new ApplicationException("The Quality Assurance Sampling % must contain a value between 0 and 100.");
        }

        if (businessContact.isQualityAssuranceOrganization
                && businessContact.qualityAssurancePercent != null && businessContact.qualityAssurancePercent > 0) {
            throw new ApplicationException("The Quality Assurance Sampling % cannot exist for a Quality Assurance Organization.");
        }

        if (!isOutsourced
                && businessContact.qualityAssurancePercent != null && businessContact.qualityAssurancePercent > 0) {
            String errorMessage = "A Quality Assurance Sampling % can only exist for the types of  ";
            errorMessage += EBusinessContactType.ENVIRONMENTAL_SERVICE_OUTSOURCED.displayText + ", ";
            errorMessage += EBusinessContactType.MAINTENANCE_ACTIVITY_OUTSOURCED.displayText + ".";
            throw new ApplicationException(errorMessage);
        }

        if (businessContact.qualityAssurancePercent != null && businessContact.qualityAssurancePercent > 0
                && businessContactDao.isThereNoOtherQualityAssuranceOrgInAncestry(businessContact)) {
            throw new ApplicationException("There must be a Quality Assurance Organization within the organization to be able to set the Quality Assurance Sampling %.");
        }
    }

    private void validateBusinessContactName(BusinessContact businessContact, boolean isNewRecord) {
        List<String> specificTypes = new ArrayList<>();

        for (EBusinessContactType eType : businessContact.types) {
            specificTypes.add(eType.name());
        }

        if (businessContactDao.isThisDuplicateBusinessContact(businessContact, specificTypes, isNewRecord)) {
            throw new ApplicationException(BUSINESS_CONTACT_DUPLICATE_MESSAGE_STRING);
        }
     }

    private List<Contact> getListOfAllContacts(BusinessContact businessContact) {
        List<Contact> contacts = new ArrayList<>();

        if (businessContact != null && businessContact.contacts != null) {
            contacts.addAll((businessContact.contacts));
        }

        if (businessContact != null && businessContact.services != null && !businessContact.services.isEmpty()) {
            contacts.addAll(getAllServicesContacts(businessContact.services));

        }

        return contacts;
    }

    private List<Contact> getAllServicesContacts(List<Services> services) {
        List<Contact> contacts = new ArrayList<>();

        for (Services service : services) {
            for (Personnel personnel : service.personnel) {
                contacts.add(personnel.contact);
            }
        }

        return contacts;
    }

    private int determineNumberOfQualityAssuranceEvaluators(BusinessContact businessContact) {
        int numberOfQualityAssuranceEvaluator = 0;
        List<Contact> contacts = getListOfAllContacts(businessContact);
        numberOfQualityAssuranceEvaluator += contacts.stream().filter(contact -> contact.isQualityAssuranceEvaluator && !contact.isDeleted).count();
        return numberOfQualityAssuranceEvaluator;
    }

    private int determineNumberOfQualityControlInspectors(BusinessContact businessContact) {
        int numberOfQualityControlInspectors = 0;
        List<Contact> contacts = getListOfAllContacts(businessContact);
        numberOfQualityControlInspectors += contacts.stream().filter(contact -> contact.isQualityControlInspector && !contact.isDeleted).count();
        return numberOfQualityControlInspectors;
    }

    public void deleteBusinessContact(String id) {
        BusinessContact businessContact = getBusinessContactById(id);

        if (businessContact.isQualityAssuranceOrganization && businessContactDao.isThereNoOtherQualityAssuranceOrgInAncestry(businessContact)
                && businessContactDao.isThereOtherQualityAssurancePercentInAncestry(businessContact)) {
            throw new ApplicationException("The Business Contact cannot be deleted when there exists a Quality Assurance Sampling % without another Quality Assurance Organization.");
        }

        businessContactDao.deleteById(id);
    }

    public List<BusinessContact> getBusinessContactByName(String name) {
        return businessContactDao.findByName(name);
    }

    public List<BusinessContact> getBusinessContactByNameAndScope(String name) {
        return businessContactDao.findByNameAndNodeId(name, this.getCurrentUser().currentOrgId);
    }

    public SearchResult<BusinessContact> getBusinessContactsBySearch(SearchInput searchInput) {
        SearchResult<BusinessContact> searchResult = new SearchResult<>();
        if (StringUtil.isEmptyOrNull(searchInput.searchText)) {
            return searchResult;
        }

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("businessContactTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = new HashMap<>();

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("businessContactTextSearchFields"));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("businessContactSearchProjectFields"));
        List<String> sort = new ArrayList<>();

        List<Document> rtnDocs = businessContactDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, BusinessContact.class, searchResult);

        return searchResult;
    }

    private String getConfigValue(String name) {
        Configuration config = assetConfigurationDao.getConfigProperty(name);
        return config != null ? config.value : null;
    }

    public List<BusinessContact> getAllBusinessContacts(String selectedStatus) {
        return businessContactDao.getAllBusinessContacts(selectedStatus);
    }

    public List<BusinessContact> getAllBusinessContactsByNodeId(String selectedStatus) {
        return businessContactDao.findAllContactsByNodeId(selectedStatus, this.getCurrentUser().currentOrgId);
    }

    public List<BusinessContact> getBusinessContactsByTypesAndSkill(List<String> types,
                                                                    String skillId) {
        return businessContactDao.findByTypesAndSkill(types, skillId);
    }

    public List<BusinessContact> getBusinessContactByTypeAndScope(List<String> types, String skillId) {
        return businessContactDao.findByTypeAndNodeId(types, this.getCurrentUser().currentOrgId, skillId);
    }

    public List<BusinessContact> getBusinessContactBySkill(String skill) {
        return businessContactDao.getBusinessContactBySkill(skill);
    }

    public List<BusinessContact> getBusinessContactBySkillScope(String skill) {
        return businessContactDao.getBusinessContactBySkillScope(skill, this.getCurrentUser().currentOrgId);
    }

    public List<BusinessContact> getBusinessContactsForQualityAssurance() {
        return businessContactDao.getBusinessContactsForQualityAssurance(this.getCurrentUser().currentOrgId);
    }

    public BusinessContact setBusinessContactInActive(String id, Boolean status) {
        return businessContactDao.setBusinessContactInActive(id, status);
    }

    public void updateOrgRefsInBusinessContact(OrganizationRef organizationRef) {
        businessContactDao.updateOrgRefsInBusinessContact(organizationRef);
    }

    public List<BusinessContact> getContactByNameAndDivision(String name, String division) {
        return businessContactDao.findByNameAndDivision(name, division);
    }

    public BusinessContact saveNote(String id, Note note) {
        return businessContactDao.saveNote(id, note);
    }

    public BusinessContact removeNote(String id, Note note) {
        return businessContactDao.removeNote(id, note);
    }

    public BusinessContact saveBusinessContactContacts(String id, List<Contact> contacts) {
        BusinessContact businessContact = getBusinessContactById(id);
        businessContact.contacts = contacts;
        validateQuality(businessContact);
        return saveBusinessContact(businessContact);
    }

    public BusinessContact saveBusinessContactInformationWithContacts(BusinessContact businessContact) {

        validateBusinessContactName(businessContact, false);
        validateAndAssignPersonnelIds(businessContact);
        validateAndAssignContactIds(businessContact);

        validateQuality(businessContact);
        return saveBusinessContact(businessContact);
    }

    public BusinessContact saveBusinessContactServices(String id, List<Services> services) {
        BusinessContact businessContact = getBusinessContactById(id);
        businessContact.services = services;
        validateQuality(businessContact);
        return saveBusinessContact(businessContact);
    }
}

