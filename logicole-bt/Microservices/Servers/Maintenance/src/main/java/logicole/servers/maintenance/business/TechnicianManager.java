package logicole.servers.maintenance.business;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.team.MaintenanceTeamRef;
import logicole.common.datamodels.maintenance.technician.JobClass;
import logicole.common.datamodels.maintenance.technician.JobClassRef;
import logicole.common.datamodels.maintenance.technician.MasterTrainingRecord;
import logicole.common.datamodels.maintenance.technician.Technician;
import logicole.common.datamodels.maintenance.technician.TechnicianCreationWrapper;
import logicole.common.datamodels.maintenance.technician.TechnicianNode;
import logicole.common.datamodels.maintenance.technician.TechnicianRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.EPhoneNumberType;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.maintenance.business.validator.MasterTrainingRecordValidator;
import logicole.servers.maintenance.business.validator.TechnicianValidator;
import logicole.servers.maintenance.dao.JobClassDao;
import logicole.servers.maintenance.dao.MaintenanceConfigurationDao;
import logicole.servers.maintenance.dao.MaintenanceTeamDao;
import logicole.servers.maintenance.dao.MasterTrainingRecordDao;
import logicole.servers.maintenance.dao.TechnicianDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
public class TechnicianManager extends BaseManager {

    @Inject
    private TechnicianDao technicianDao;
    @Inject
    private JobClassDao jobClassDao;
    @Inject
    private TechnicianValidator technicianValidator;
    @Inject
    private MasterTrainingRecordValidator masterTrainingRecordValidator;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private MaintenanceConfigurationDao maintenanceConfigurationDao;
    @Inject
    private MasterTrainingRecordDao masterTrainingRecordDao;
    @Inject
    private MaintenanceTeamDao maintenanceTeamDao;

    public Technician findById(String id) {
        return technicianDao.findById(id);
    }

    public Technician createTechnician(TechnicianCreationWrapper technicianCreationWrapper) {
        Technician technician = technicianCreationWrapper.technician;

        technician.fullName = StringUtil.parseNameFromPkiDn(technician.pkiDn);
        technician.userProfileRefs = technicianCreationWrapper.userProfiles.stream().
                map(UserProfile::getRef).collect(Collectors.toList());

        if (StringUtil.isBlankOrNull(technician.email)) {
            technician.email = technicianCreationWrapper.userProfiles.get(0).email;
        }

        if (StringUtil.isBlankOrNull(technician.workPhoneNumber)) {
            technician.workPhoneNumber = getWorkPhoneNumberFromProfile(technicianCreationWrapper.userProfiles.get(0));
        }

        technician.technicianNodes.get(0).nodeRef = technicianCreationWrapper.createdByNodeRef;

        technicianValidator.validateTechnicianCreate(technician);
        return technicianDao.insert(technician);
    }

    private String getWorkPhoneNumberFromProfile(UserProfile userProfile) {
        if (!ListUtil.isEmpty(userProfile.phoneNumbers)) {
            PhoneNumber workPhone = userProfile.phoneNumbers.stream().
                    filter(p -> p.phoneNumberType != null && p.phoneNumberType.equals(EPhoneNumberType.WORK))
                    .findFirst().orElse(null);
            if (workPhone != null) {
                return workPhone.value;
            }
        }
        return null;
    }

    public Technician updateTechnician(Technician technician) {
        truncateTechnicianNodeDates(technician);
        technicianValidator.validateTechnicianUpdate(technician);
        Technician persistedTechnician = technicianDao.findById(technician.getId());
        String currentUserOrgId = getCurrentUser().currentOrgId;
        technicianValidator.validateScopeForUpdateOrDelete(persistedTechnician, currentUserOrgId);

        persistedTechnician.jobClassRef = technician.jobClassRef;
        persistedTechnician.employeeType = technician.employeeType;
        persistedTechnician.technicianNodes = technician.technicianNodes;
        persistedTechnician.rankGrade = technician.rankGrade;
        persistedTechnician.title = technician.title;
        persistedTechnician.workPhoneNumber = technician.workPhoneNumber;
        persistedTechnician.email = technician.email;

        handleInactivationAndDepartureIfApplicable(persistedTechnician, technician);

        return technicianDao.update(persistedTechnician);
    }

    private void truncateTechnicianNodeDates(Technician technician) {
        // This only exists due to an issue in the PT sometimes truncating the time when using the lc-date-input
        TechnicianNode primaryNode = findPrimaryNode(technician);
        primaryNode.departureDate = truncateTechnicianNodeDate(primaryNode.departureDate);
        primaryNode.arrivalDate = truncateTechnicianNodeDate(primaryNode.arrivalDate);
    }

    private TechnicianNode findPrimaryNode(Technician technician) {
        TechnicianNode primaryNode = new TechnicianNode();

        if (technician != null && technician.technicianNodes != null && !technician.technicianNodes.isEmpty()) {
            Optional<TechnicianNode> primaryNodeFilter = technician.technicianNodes.stream().filter(technicianNode -> technicianNode.isPrimary).findFirst();
            primaryNode = primaryNodeFilter.orElse(primaryNode);
        }

        return primaryNode;
    }

    private Date truncateTechnicianNodeDate(Date date) {
        Date truncatedDate = null;

        if (date != null) {
            LocalDate localDate = DateUtil.localDateFromDate(date);
            truncatedDate = DateUtil.dateFromLocalDate(localDate);
        }

        return truncatedDate;
    }

    private void handleInactivationAndDepartureIfApplicable(Technician persistedTechnician, Technician technician) {
        TechnicianNode technicianPrimaryNode = technicianValidator.getPrimaryNode(technician);
        if (!technicianPrimaryNode.isActive) {
            TechnicianNode persistedTechnicianPrimaryNode = technicianValidator.getPrimaryNode(persistedTechnician);
            persistedTechnicianPrimaryNode.departureDate = technicianPrimaryNode.departureDate;
            persistedTechnicianPrimaryNode.isActive = technicianPrimaryNode.isActive;
        }
    }

    public List<JobClassRef> getJobClassRefs() {
        return jobClassDao.findAll().stream()
                .map(JobClass::getRef)
                .collect(Collectors.toList());
    }

    public SearchResult<Technician> getTechnicianSearchResults(SearchInput searchInput) {
        SearchResult<Technician> searchResult = new SearchResult<>();
        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("technicianSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("technicianSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("technicianSearchTextFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("technicianSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("technicianSearchSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("technicianSearchResultLimit"));
        List<Document> returnDocuments = technicianDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, Technician.class, searchResult);

        return searchResult;
    }

    private String getConfigValue(String name) {
        Configuration config = maintenanceConfigurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public Technician addNote(String id, Note note) {
        return technicianDao.addNote(id, note);
    }

    public Technician saveNote(String id, Note note) {
        return technicianDao.saveNote(id, note);
    }

    public Technician removeNote(String id, Note note) {
        return technicianDao.removeNote(id, note);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        int recsUpdated = 0;
        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                recsUpdated = processOrganizationRefUpdate(dataReferenceUpdate);

                count = jobClassDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} JobClass(es)", refObjectName, id, count);

                count = maintenanceTeamDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} MaintenanceTeam(s)", refObjectName, id, count);

                break;
            case "UserProfileRef":
                recsUpdated = processUserProfileRefUpdate(dataReferenceUpdate);
                break;
            case "JobClassRef":
                recsUpdated = processJobClassRefUpdate(dataReferenceUpdate);
                break;
            case "MaintenanceTeamRef":
                recsUpdated = processMaintenanceTeamRefUpdate(dataReferenceUpdate);
                break;
            default:
                logger.warn(String.format("Invalid DataReferenceUpdate object type specified (%s)", dataReferenceUpdate.getRefObjectName()));
        }
        logger.info("Processed {} data reference updates in Technician for Ref type {}",
                recsUpdated, dataReferenceUpdate.getRefObjectName());
    }

    private int processOrganizationRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete an OrganizationRef");
        }
        int recordsUpdate = 0;
        List<Technician> technicianList = getTechniciansWithSameOrganizationRef(organizationRef);
        for (Technician technician : technicianList) {
            for (TechnicianNode technicianNode : technician.technicianNodes) {
                if (technicianNode.nodeRef.id.equals(organizationRef.id)) {
                    technicianNode.nodeRef = organizationRef;
                }
            }
            recordsUpdate += technicianDao.updateTechnicianNodes(technician);
        }
        return recordsUpdate;
    }

    private List<Technician> getTechniciansWithSameOrganizationRef(OrganizationRef organizationRef) {
        return technicianDao.getTechniciansWithSameOrganizationRef(organizationRef);
    }

    private int processUserProfileRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        UserProfileRef userProfileRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), UserProfileRef.class);
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete a UserRef");
        }
        return technicianDao.updateUserProfileRef(userProfileRef);
    }

    private int processJobClassRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        JobClassRef jobClassRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), JobClassRef.class);
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete a UserRef");
        }
        return technicianDao.updateJobClassRef(jobClassRef);
    }

    private int processMaintenanceTeamRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        MaintenanceTeamRef maintenanceTeamRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), MaintenanceTeamRef.class);
        if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            return technicianDao.updateMaintenanceTeamRef(maintenanceTeamRef);
        } else {
            return 0;
        }
    }

    public JobClass updateJobClass(String id, String code) {
        JobClass persistedJobClass = jobClassDao.findById(id);
        persistedJobClass.code = code;
        return jobClassDao.update(persistedJobClass);
    }

    public List<MasterTrainingRecord> getMasterTrainingRecords() {
        return masterTrainingRecordDao.getMasterTrainingRecords(this.getCurrentUser().currentOrgId);
    }

    public MasterTrainingRecord createMasterTrainingRecord(MasterTrainingRecord masterTrainingRecord) {
        masterTrainingRecordValidator.validateAdd(masterTrainingRecord);
        return masterTrainingRecordDao.insert(masterTrainingRecord);
    }

    public MasterTrainingRecord updateMasterTrainingRecord(MasterTrainingRecord masterTrainingRecord) {
        masterTrainingRecordValidator.validateUpdate(getCurrentUser().currentOrgId, masterTrainingRecord);
        return masterTrainingRecordDao.update(masterTrainingRecord);
    }

    public boolean deleteMasterTrainingRecordById(String id) {
        MasterTrainingRecord masterTrainingRecord = masterTrainingRecordDao.findById(id);
        masterTrainingRecordValidator.validateDelete(getCurrentUser().currentOrgId, masterTrainingRecord);
        masterTrainingRecordDao.deleteById(id);
        return true;
    }

    public List<TechnicianRef> getAvailableTechniciansByOrganizationId(String organizationId) {
        return technicianDao.getAvailableTechniciansByOrganizationId(organizationId);
    }

    public void addTeam(String id, MaintenanceTeamRef maintenanceTeamRef) {
        technicianDao.addTeam(id, maintenanceTeamRef);
    }

    public void removeTeam(String id, MaintenanceTeamRef maintenanceTeamRef) {
        technicianDao.removeTeam(id, maintenanceTeamRef);
    }
}
