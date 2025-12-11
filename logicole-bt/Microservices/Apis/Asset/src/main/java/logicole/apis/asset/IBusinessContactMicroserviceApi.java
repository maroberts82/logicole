package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.businesscontact.FindContactsQuery;
import logicole.common.datamodels.asset.businesscontact.Services;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContact;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContactDetail;
import logicole.common.datamodels.realpropertyproject.project.ProjectBusinessContact;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/businessContact")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IBusinessContactMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/findContacts")
    List<BusinessContact> findContacts(FindContactsQuery findContactsQuery);

    @GET
    @Path("/getBusinessContactById")
    BusinessContact getBusinessContactById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/addMaintenanceActivityOutsourcedToBusinessContact")
    BusinessContact addMaintenanceActivityOutsourcedToBusinessContact(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/getBusinessContacts")
    List<BusinessContact> getBusinessContacts(@QueryParam("isActive") String isActive);

    @GET
    @Path("/getBusinessContactByContactId")
    BusinessContact getBusinessContactByContactId(@NotNull @QueryParam("contactId") String contactId);

    @POST
    @Path("/getBusinessContactsByIds")
    List<FacilityBusinessContactDetail> getBusinessContactsByIds(List<FacilityBusinessContact> contacts);

    @POST
    @Path("/getBusinessContactsByContactIds")
    List<BusinessContact> getBusinessContactsByContactIds(List<String> contactIds);

    @POST
    @Path("/getBusinessContactsByBusinessContactIds")
    List<ProjectBusinessContact> getBusinessContactsByBusinessContactIds(List<ProjectBusinessContact> contacts);

    @POST
    @Path("/createNewBusinessContact")
    BusinessContact createNewBusinessContact(BusinessContact businessContact);

    @POST
    @Path("/saveBusinessContact")
    BusinessContact saveBusinessContact(BusinessContact businessContact);

    @POST
    @Path("/saveBusinessContactInformation")
    BusinessContact saveBusinessContactInformation(BusinessContact businessContact);

    @POST
    @Path("/deleteBusinessContact")
    void deleteBusinessContact(@QueryParam("id") String id);

    @GET
    @Path("/getBusinessContactByName")
    List<BusinessContact> getBusinessContactByName(@QueryParam("name") String name);

    @POST
    @Path("/getBusinessContactByNameAndScope")
    List<BusinessContact> getBusinessContactByNameAndScope(@QueryParam("name") String name);

    @POST
    @Path("/getBusinessContactsBySearch")
    SearchResult<BusinessContact> getBusinessContactsBySearch(SearchInput searchInput);

    @GET
    @Path("/getAllBusinessContacts")
    List<BusinessContact> getAllBusinessContacts(@QueryParam("selectedStatus") String selectedStatus);

    @POST
    @Path("/getAllBusinessContactsByScope")
    List<BusinessContact> getAllBusinessContactsByScope(@QueryParam("selectedStatus") String selectedStatus);

    @POST
    @Path("/getBusinessContactsByTypesAndSkill")
    List<BusinessContact> getBusinessContactsByTypesAndSkill(FindContactsQuery query);

    @POST
    @Path("/getBusinessContactByTypeAndScope")
    List<BusinessContact> getBusinessContactByTypeAndScope(FindContactsQuery query);

    @GET
    @Path("/getBusinessContactBySkill")
    List<BusinessContact> getBusinessContactBySkill(@QueryParam("skill") String skill);

    @POST
    @Path("/getBusinessContactBySkillScope")
    List<BusinessContact> getBusinessContactBySkillScope(@QueryParam("skill") String skill);

    @GET
    @Path("/getBusinessContactsForQualityAssurance")
    List<BusinessContact> getBusinessContactsForQualityAssurance();

    @GET
    @Path("/setBusinessContactInActive")
    BusinessContact setBusinessContactInActive(@QueryParam("id") String id,
        @QueryParam("status") Boolean status);

    @POST
    @Path("/updateOrgRefsInBusinessContact")
    void updateOrgRefsInBusinessContact(OrganizationRef organizationRef);

    @GET
    @Path("/getContactByNameAndDivision")
    List<BusinessContact> getContactByNameAndDivision(@QueryParam("name") String name,
        @QueryParam("division") String division);

    @POST
    @Path("/saveNote")
    BusinessContact saveNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/removeNote")
    BusinessContact removeNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/saveBusinessContactContacts")
    BusinessContact saveBusinessContactContacts(@NotNull @QueryParam("id") String id, List<Contact> contacts);

    @POST
    @Path("/saveBusinessContactInformationWithContacts")
    BusinessContact saveBusinessContactInformationWithContacts(@NotNull BusinessContact businessContact);

    @POST
    @Path("/saveBusinessContactServices")
    BusinessContact saveBusinessContactServices(@NotNull @QueryParam("id") String id, List<Services> services);
}
