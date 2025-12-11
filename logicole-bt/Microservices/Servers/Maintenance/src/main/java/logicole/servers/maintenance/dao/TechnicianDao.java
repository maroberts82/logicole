package logicole.servers.maintenance.dao;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.maintenance.team.MaintenanceTeamRef;
import logicole.common.datamodels.maintenance.technician.JobClassRef;
import logicole.common.datamodels.maintenance.technician.Technician;
import logicole.common.datamodels.maintenance.technician.TechnicianRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

@Dependent
public class TechnicianDao extends BaseMaintenanceDao<Technician> {

    private static final String COLLECTION_NAME = "Technician";
    private static final boolean ALLOW_DELETE = false;
    private static final String TECHNICIAN_NODE_NODE_REF_ID = "technicianNodes.nodeRef.id";
    private static final String TECHNICIAN_NODE_IS_ACTIVE = "technicianNodes.isActive";
    private static final String TECHNICIAN_NODES = "technicianNodes";
    public static final String TECHNICIAN_USER_PROFILE_REF = "userProfileRefs.$";
    public static final String TECHNICIAN_USER_PROFILE_REF_ID = "userProfileRefs.id";
    public static final String TECHNICIAN_JOB_CLASS_REF = "jobClassRef";
    public static final String TECHNICIAN_JOB_CLASS_REF_ID = "jobClassRef.id";
    private static final String PKI_DN = "pkiDn";
    public static final String TECHNICIAN_ID = "_id";
    public static final String MAINTENANCE_TEAM_REFS = "maintenanceTeamRefs";

    @Inject
    private StringUtil stringUtil;

    public TechnicianDao() {
        super(Technician.class, COLLECTION_NAME, TechnicianRef.class, ALLOW_DELETE);
    }

    public boolean isExistingTechnicianFound(String pkiDn) {
        Query<Technician> query = getQuery();
        query.field(PKI_DN).equal(pkiDn);
        return query.count() > 0;
    }

    public Technician addNote(String id, Note note) {
        Query<Technician> query = getQuery();
        query.field(TECHNICIAN_ID).equal(new ObjectId(id));

        UpdateOperations<Technician> updateOperations = getDatabaseOperation();
        note.noteId = stringUtil.getUUID();
        updateOperations.push("notes", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public Technician saveNote(String id, Note note) {
        Query<Technician> query = getQuery();
        query.field(TECHNICIAN_ID).equal(new ObjectId(id));

        UpdateOperations<Technician> updateOperations = getDatabaseOperation();
        query.field("notes.noteId").equal(note.noteId);
        updateOperations.set("notes.$", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public Technician removeNote(String id, Note note) {
        Query<Technician> query = getQuery();
        query.field(TECHNICIAN_ID).equal(new ObjectId(id));

        UpdateOperations<Technician> updateOperations = getDatabaseOperation();
        updateOperations.pull("notes", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public List<TechnicianRef> getAvailableTechniciansByOrganizationId(String organizationId) {
        Query<Technician> query = getQuery();
        query.field(TECHNICIAN_NODE_NODE_REF_ID).equal(organizationId);
        query.field(TECHNICIAN_NODE_IS_ACTIVE).equal(true);
        List<Technician> technicians = query.asList();
        return technicians.stream().map(Technician::getRef).collect(Collectors.toList());
    }

    public int updateTechnicianNodes(Technician technician) {
        Query<Technician> query = getQuery();
        query.field(TECHNICIAN_ID).equal(new ObjectId(technician.getId()));

        UpdateOperations<Technician> updateOperations = getDatabaseOperation();
        updateOperations.set(TECHNICIAN_NODES, technician.technicianNodes);

        return update(query, updateOperations);
    }

    public List<Technician> getTechniciansWithSameOrganizationRef(OrganizationRef organizationRef) {
        Query<Technician> query = getQuery();
        query.field(TECHNICIAN_NODE_NODE_REF_ID).equal(organizationRef.getId());
        return query.asList();
    }

    public int updateUserProfileRef(UserProfileRef userProfileRef) {
        Query<Technician> query = getQuery();
        query.field(TECHNICIAN_USER_PROFILE_REF_ID).equal(userProfileRef.getId());
        UpdateOperations<Technician> updateOperations = getDatabaseOperation();
        updateOperations.set(TECHNICIAN_USER_PROFILE_REF, userProfileRef);
        return update(query, updateOperations);
    }

    public int updateJobClassRef(JobClassRef jobClassRef) {
        Query<Technician> query = getQuery();
        query.field(TECHNICIAN_JOB_CLASS_REF_ID).equal(jobClassRef.getId());
        UpdateOperations<Technician> updateOperations = getDatabaseOperation();
        updateOperations.set(TECHNICIAN_JOB_CLASS_REF, jobClassRef);
        return update(query, updateOperations);
    }

    public void addTeam(String id, MaintenanceTeamRef maintenanceTeamRef) {
        Query<Technician> query = getQuery();
        query.field(TECHNICIAN_ID).equal(new ObjectId(id));

        UpdateOperations<Technician> updateOperations = getDatabaseOperation();
        updateOperations.push(MAINTENANCE_TEAM_REFS, maintenanceTeamRef);

        findOneAndUpdate(query, updateOperations);
    }

    public void removeTeam(String id, MaintenanceTeamRef maintenanceTeamRef) {
        Query<Technician> query = getQuery();
        query.field(TECHNICIAN_ID).equal(new ObjectId(id));

        UpdateOperations<Technician> updateOperations = getDatabaseOperation();
        updateOperations.pull(MAINTENANCE_TEAM_REFS, maintenanceTeamRef);

        findOneAndUpdate(query, updateOperations);
    }

    public int updateMaintenanceTeamRef(MaintenanceTeamRef maintenanceTeamRef) {
        return updateArrayRefs(MAINTENANCE_TEAM_REFS, maintenanceTeamRef);
    }
}
