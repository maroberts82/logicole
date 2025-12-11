package logicole.apis.maintenance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.technician.JobClass;
import logicole.common.datamodels.maintenance.technician.JobClassRef;
import logicole.common.datamodels.maintenance.technician.MasterTrainingRecord;
import logicole.common.datamodels.maintenance.technician.Technician;
import logicole.common.datamodels.maintenance.technician.TechnicianCreationWrapper;
import logicole.common.datamodels.maintenance.technician.TechnicianRef;
import logicole.common.datamodels.maintenance.technician.TechnicianTeamAssignment;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/technician")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ITechnicianMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/findById")
    Technician findById(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/createTechnician")
    Technician createTechnician(@NotNull TechnicianCreationWrapper technicianCreationWrapper);

    @POST
    @Path("/updateTechnician")
    Technician updateTechnician(@NotNull Technician technician);

    @GET
    @Path("/getJobClassRefs")
    List<JobClassRef> getJobClassRefs();

    @POST
    @Path("/getTechnicianSearchResults")
    SearchResult<Technician> getTechnicianSearchResults(SearchInput searchInput);

    @POST
    @Path("/addNote")
    Technician addNote(@NotNull @QueryParam("id") String id, Note note);

    @POST
    @Path("/saveNote")
    Technician saveNote(@NotNull @QueryParam("id") String id, Note note);

    @POST
    @Path("/removeNote")
    Technician removeNote(@NotNull @QueryParam("id") String id, Note note);

    @POST
    @Path("/updateJobClass")
    JobClass updateJobClass(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("code") String code);


    @GET
    @Path("/getMasterTrainingRecords")
    List<MasterTrainingRecord> getMasterTrainingRecords();

    @POST
    @Path("/createMasterTrainingRecord")
    MasterTrainingRecord createMasterTrainingRecord(@NotNull MasterTrainingRecord masterTrainingRecord);

    @POST
    @Path("/updateMasterTrainingRecord")
    MasterTrainingRecord updateMasterTrainingRecord(@NotNull MasterTrainingRecord masterTrainingRecord);

    @GET
    @Path("/deleteMasterTrainingRecordById")
    boolean deleteMasterTrainingRecordById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getAvailableTechniciansByOrganizationId")
    List<TechnicianRef> getAvailableTechniciansByOrganizationId(@NotNull @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getTechnicianTeamAssignments")
    List<TechnicianTeamAssignment> getTechnicianTeamAssignments(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/addTechnicianTeamAssignment")
    TechnicianTeamAssignment addTechnicianTeamAssignment(TechnicianTeamAssignment technicianTeamAssignment);

    @POST
    @Path("/updateTechnicianTeamAssignment")
    TechnicianTeamAssignment updateTechnicianTeamAssignment(TechnicianTeamAssignment technicianTeamAssignment);

    @POST
    @Path("/removeTechnicianTeamAssignment")
    void removeTechnicianTeamAssignment(TechnicianTeamAssignment technicianTeamAssignment);
}
