package logicole.servers.maintenance;

import logicole.apis.maintenance.ITechnicianMicroserviceApi;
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
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.servers.servers.Microservice;
import logicole.servers.maintenance.business.TechnicianManager;
import logicole.servers.maintenance.business.TechnicianTeamAssignmentManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class TechnicianMicroservice extends Microservice implements ITechnicianMicroserviceApi {

    @Inject
    private TechnicianManager technicianManager;
    @Inject
    private TechnicianTeamAssignmentManager technicianTeamAssignmentManager;

    public TechnicianMicroservice() {
        super("Technician");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = technicianManager;
    }

    @Override
    public Technician findById(String id) {
        return technicianManager.findById(id);
    }

    @Override
    public Technician createTechnician(TechnicianCreationWrapper technicianCreationWrapper) {
        return technicianManager.createTechnician(technicianCreationWrapper);
    }

    @Override
    public Technician updateTechnician(Technician technician) {
        return technicianManager.updateTechnician(technician);
    }

    @Override
    public List<JobClassRef> getJobClassRefs() {
        return technicianManager.getJobClassRefs();
    }

    @Override
    public SearchResult<Technician> getTechnicianSearchResults(SearchInput searchInput) {
        return technicianManager.getTechnicianSearchResults(searchInput);
    }

    @Override
    public Technician addNote(String id, Note note) {
        return technicianManager.addNote(id, note);
    }

    @Override
    public Technician saveNote(String id, Note note) {
        return technicianManager.saveNote(id, note);
    }

    @Override
    public Technician removeNote(String id, Note note) {
        return technicianManager.removeNote(id, note);
    }

    @Override
    public JobClass updateJobClass(String id, String code) {
        return technicianManager.updateJobClass(id, code);
    }

    @Override
    public List<MasterTrainingRecord> getMasterTrainingRecords() {
        return technicianManager.getMasterTrainingRecords();
    }

    @Override
    public MasterTrainingRecord createMasterTrainingRecord(MasterTrainingRecord masterTrainingRecord) {
        return technicianManager.createMasterTrainingRecord(masterTrainingRecord);
    }

    @Override
    public MasterTrainingRecord updateMasterTrainingRecord(MasterTrainingRecord masterTrainingRecord) {
        return technicianManager.updateMasterTrainingRecord(masterTrainingRecord);
    }

    @Override
    public boolean deleteMasterTrainingRecordById(String id) {
        return technicianManager.deleteMasterTrainingRecordById(id);
    }

    @Override
    public List<TechnicianRef> getAvailableTechniciansByOrganizationId(String organizationId) {
        return technicianManager.getAvailableTechniciansByOrganizationId(organizationId);
    }

    @Override
    public List<TechnicianTeamAssignment> getTechnicianTeamAssignments(String id) {
        return technicianTeamAssignmentManager.getTechnicianTeamAssignmentsByTechnicianId(id);
    }

    @Override
    public TechnicianTeamAssignment addTechnicianTeamAssignment(TechnicianTeamAssignment technicianTeamAssignment) {
        TechnicianTeamAssignment addedAssignment = technicianTeamAssignmentManager.addTechnicianTeamAssignment(technicianTeamAssignment);
        technicianManager.addTeam(addedAssignment.technicianRef.id, addedAssignment.maintenanceTeamRef);
        return addedAssignment;
    }

    @Override
    public TechnicianTeamAssignment updateTechnicianTeamAssignment(TechnicianTeamAssignment technicianTeamAssignment) {
        return technicianTeamAssignmentManager.updateTechnicianTeamAssignment(technicianTeamAssignment);
    }

    @Override
    public void removeTechnicianTeamAssignment(TechnicianTeamAssignment technicianTeamAssignment) {
        technicianTeamAssignmentManager.removeTechnicianTeamAssignment(technicianTeamAssignment);
        technicianManager.removeTeam(technicianTeamAssignment.technicianRef.id, technicianTeamAssignment.maintenanceTeamRef);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        technicianManager.processDataReferenceUpdate(dataReferenceUpdate);
        technicianTeamAssignmentManager.processDataReferenceUpdate(dataReferenceUpdate);
    }
}
