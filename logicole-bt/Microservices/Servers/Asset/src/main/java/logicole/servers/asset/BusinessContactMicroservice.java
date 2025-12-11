package logicole.servers.asset;

import logicole.apis.asset.IBusinessContactMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.businesscontact.EBusinessContactType;
import logicole.common.datamodels.asset.businesscontact.FindContactsQuery;
import logicole.common.datamodels.asset.businesscontact.Services;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContact;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContactDetail;
import logicole.common.datamodels.realpropertyproject.project.ProjectBusinessContact;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.BusinessContactManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class BusinessContactMicroservice extends Microservice implements IBusinessContactMicroserviceApi {

    @Inject
    private BusinessContactManager businessContactManager;

    public BusinessContactMicroservice() {
        super("Asset Business Contact");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = businessContactManager;
    }

    @Override
    public List<BusinessContact> findContacts(FindContactsQuery findContactsQuery) {
        return businessContactManager.findContacts(findContactsQuery);
    }

    @Override
    public BusinessContact getBusinessContactById(String id) {
        return businessContactManager.getBusinessContactById(id);
    }

    @Override
    public BusinessContact addMaintenanceActivityOutsourcedToBusinessContact(String id) {
        return businessContactManager.addBusinessContactTypeToBusinessContact(
                id, EBusinessContactType.MAINTENANCE_ACTIVITY_OUTSOURCED);
    }

    @Override
    public List<BusinessContact> getBusinessContacts(String isActive) {
        return businessContactManager.getBusinessContacts(isActive);
    }

    @Override
    public BusinessContact getBusinessContactByContactId(String contactId) {
        return businessContactManager.getBusinessContactByContactId(contactId);
    }

    @Override
    public List<BusinessContact> getBusinessContactsByContactIds(List<String> contactIds) {
        return businessContactManager.getBusinessContactsByContactIds(contactIds);
    }

    @Override
    public List<FacilityBusinessContactDetail> getBusinessContactsByIds(List<FacilityBusinessContact> contacts) {
        return businessContactManager.getBusinessContactsByIds(contacts);
    }

    @Override
    public List<ProjectBusinessContact> getBusinessContactsByBusinessContactIds(List<ProjectBusinessContact> contacts) {
        return businessContactManager.getBusinessContactsByBusinessContactIds(contacts);
    }

    @Override
    public BusinessContact createNewBusinessContact(BusinessContact businessContact) {
        return businessContactManager.createNewBusinessContact(businessContact);
    }

    @Override
    public BusinessContact saveBusinessContact(BusinessContact businessContact) {
        return businessContactManager.saveBusinessContact(businessContact);
    }

    @Override
    public BusinessContact saveBusinessContactInformation(BusinessContact businessContact) {
        return businessContactManager.saveBusinessContactInformation(businessContact);
    }

    @Override
    public void deleteBusinessContact(String id) {
        businessContactManager.deleteBusinessContact(id);
    }

    @Override
    public List<BusinessContact> getBusinessContactByName(String name) {
        return businessContactManager.getBusinessContactByName(name);
    }

    @Override
    public List<BusinessContact> getBusinessContactByNameAndScope(String name) {
        return businessContactManager.getBusinessContactByNameAndScope(name);
    }

    @Override
    public SearchResult<BusinessContact> getBusinessContactsBySearch(SearchInput searchInput) {
        return businessContactManager.getBusinessContactsBySearch(searchInput);
    }

    @Override
    public List<BusinessContact> getAllBusinessContacts(String selectedStatus) {
        return businessContactManager.getAllBusinessContacts(selectedStatus);
    }

    @Override
    public List<BusinessContact> getAllBusinessContactsByScope(String selectedStatus) {
        return businessContactManager.getAllBusinessContactsByNodeId(selectedStatus);
    }

    @Override
    public List<BusinessContact> getBusinessContactsByTypesAndSkill(FindContactsQuery query) {
        return businessContactManager.getBusinessContactsByTypesAndSkill(query.specificTypes, query.specificSkill);
    }

    @Override
    public List<BusinessContact> getBusinessContactBySkill(String skill) {
        return businessContactManager.getBusinessContactBySkill(skill);
    }

    @Override
    public List<BusinessContact> getBusinessContactBySkillScope(String skill) {
        return businessContactManager.getBusinessContactBySkillScope(skill);
    }

    @Override
    public List<BusinessContact> getBusinessContactsForQualityAssurance() {
        return businessContactManager.getBusinessContactsForQualityAssurance();
    }

    @Override
    public List<BusinessContact> getBusinessContactByTypeAndScope(FindContactsQuery query) {
        return businessContactManager.getBusinessContactByTypeAndScope(query.specificTypes, query.specificSkill);
    }

    @Override
    public BusinessContact setBusinessContactInActive(String id, Boolean status) {
        return businessContactManager.setBusinessContactInActive(id, status);
    }

    @Override
    public void updateOrgRefsInBusinessContact(OrganizationRef organizationRef) {
        businessContactManager.updateOrgRefsInBusinessContact(organizationRef);
    }

    @Override
    public List<BusinessContact> getContactByNameAndDivision(String name, String division) {
        return businessContactManager.getContactByNameAndDivision(name, division);
    }

    @Override
    public BusinessContact saveNote(String id, Note note) {
        return businessContactManager.saveNote(id, note);
    }

    @Override
    public BusinessContact removeNote(String id, Note note) {
        return businessContactManager.removeNote(id, note);
    }

    @Override
    public BusinessContact saveBusinessContactContacts(String id, List<Contact> contacts) {
        return businessContactManager.saveBusinessContactContacts(id, contacts);
    }

    @Override
    public BusinessContact saveBusinessContactInformationWithContacts(BusinessContact businessContact) {
        return businessContactManager.saveBusinessContactInformationWithContacts(businessContact);
    }

    @Override
    public BusinessContact saveBusinessContactServices(String id, List<Services> services) {
        return businessContactManager.saveBusinessContactServices(id, services);
    }
}
