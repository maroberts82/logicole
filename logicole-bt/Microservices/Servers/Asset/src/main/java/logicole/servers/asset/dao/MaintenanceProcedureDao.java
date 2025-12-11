package logicole.servers.asset.dao;

import com.mongodb.BasicDBObject;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.maintenance.procedure.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.datamodels.system.frequency.FrequencyRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.QueryOperation;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.BSONObject;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static logicole.common.servers.persistence.query.QueryOperation.eq;

@Dependent
public class MaintenanceProcedureDao extends BaseAssetDao<MaintenanceProcedure> {

    private static final String COLLECTION_NAME = "MaintenanceProcedure";
    private static final boolean ALLOW_DELETE = false;
    private static final String OWNING_ORG_REF = "owningOrganizationRef";
    private static final String OWNING_ORG_REF_ID = OWNING_ORG_REF + ".id";
    private static final String OWNING_ORG_REF_ANCESTRY= OWNING_ORG_REF + ".ancestry";
    private static final String FREQUENCY_REF_ID = "frequencyRef.id";
    private static final String FREQUENCY_REF = "frequencyRef";
    private static final String PROCEDURE_IDENTIFIER = "procedureIdentifier";
    private static final String AUTHORITATIVE_SOURCE_REF_ID = "authoritativeSourceRef.id";
    private static final String REGULATORY_COMPLIANCE_ACTION_REF = "regulatoryComplianceActionRef";
    private static final String REGULATORY_COMPLIANCE_ACTION_REF_ID = "regulatoryComplianceActionRef.id";
    private static final String REGULATORY_COMPLIANCE_CODE_REF = "regulatoryComplianceCodeRef";
    private static final String REGULATORY_COMPLIANCE_CODE_REF_ID = "regulatoryComplianceCodeRef.id";
    private static final String NOMENCLATURE_REF_ID = "nomenclatureRef.id";

    public MaintenanceProcedureDao() {
        super(MaintenanceProcedure.class, COLLECTION_NAME, MaintenanceProcedureRef.class, ALLOW_DELETE);
    }

    public long getProcedureCountByNomenclature(String nomenclatureId, String currentNodeId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(NOMENCLATURE_REF_ID).equal(nomenclatureId);
        if (!StringUtil.isBlankOrNull(currentNodeId)) {
            query.or(
                    query.field(OWNING_ORG_REF_ANCESTRY).contains(currentNodeId),
                    query.field(AUTHORITATIVE_SOURCE_REF_ID).exists()
            );
        } else {  // The currentNodeId could be null if updated by MDB ref sync...prevent NPException
            query.field(AUTHORITATIVE_SOURCE_REF_ID).exists();
        }

        return query.count();
    }

    public long getCountByRegulatoryComplianceActionAndScope(String regulatoryComplianceActionId, List<String> orgIds) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("regulatoryComplianceAction._id").equal(new ObjectId(regulatoryComplianceActionId));
        query.field(OWNING_ORG_REF_ID).in(orgIds);
        return query.count();
    }

    public long getCountByRegulatoryComplianceCodeAndScope(String regulatoryComplianceCodeId, List<String> orgIds) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("regulatoryComplianceCode._id").equal(new ObjectId(regulatoryComplianceCodeId));
        query.field(OWNING_ORG_REF_ID).in(orgIds);
        return query.count();
    }

    public List<MaintenanceProcedure> getMaintenanceProcedureDetailsList(DetailSearchCriteria searchCriteria) {
        Query<MaintenanceProcedure> query = getQuery();
        ArrayList<ObjectId> idList = new ArrayList<>();

        searchCriteria.idList.forEach(n -> idList.add(new ObjectId(n)));
        query.field("_id").hasAnyOf(idList);

        return query.asList();
    }

    public List<MaintenanceProcedure> findByOrgAndProcTypeAndDmlssSerial(String owningOrgId,
                                                                         String procedureType,
                                                                         Integer dmlssProcSerial) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("owningOrganizationRef.id").equal(owningOrgId);
        query.field("procedureType").equal(procedureType);
        query.field("dmlssProcSerial").equal(dmlssProcSerial);
        return query.asList();
    }

    public MaintenanceProcedure setProcedureIsActive(String id, boolean isActive) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("isActive", isActive);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure findByLogicalKey(
            String procedureIdentifier, String authoritativeSourceId, String owningOrganizationId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(PROCEDURE_IDENTIFIER).equal(procedureIdentifier);
        if (authoritativeSourceId != null) {
            query.field(AUTHORITATIVE_SOURCE_REF_ID).equal(authoritativeSourceId);
        }
        if (owningOrganizationId != null) {
            query.field(OWNING_ORG_REF_ID).equal(owningOrganizationId);
        }
        return query.get();
    }

    public MaintenanceProcedure findByLogicalKeyIncludingDeleted(
            String procedureIdentifier, String authoritativeSourceId, String owningOrganizationId) {
        Query<MaintenanceProcedure> query = getQuery();

        BasicDBObject queryObj = new BasicDBObject();
        List<BasicDBObject> andList = new ArrayList<>();

        andList.add(new BasicDBObject(PROCEDURE_IDENTIFIER, eq(procedureIdentifier)));
        if (authoritativeSourceId != null) {
            andList.add(new BasicDBObject(AUTHORITATIVE_SOURCE_REF_ID, eq(authoritativeSourceId)));
        }
        if (owningOrganizationId != null) {
            andList.add(new BasicDBObject(OWNING_ORG_REF_ID, eq(owningOrganizationId)));
        }
        BasicDBObject and = QueryOperation.and(andList);

        queryObj.putAll((BSONObject) and);
        return query.get(queryObj);
    }

    public List<MaintenanceProcedure> getProceduresForAssemblyCategory(String id, String currentNodeId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("assemblyCategory.id").equal(id);
        query.field(OWNING_ORG_REF_ANCESTRY).contains(currentNodeId);
        return query.asList();
    }

    public List<MaintenanceProcedure> getProceduresForFrequency(String id, String currentNodeId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("frequency.id").equal(id);
        query.field(OWNING_ORG_REF_ANCESTRY).contains(currentNodeId);
        return query.asList();
    }

    public List<MaintenanceProcedure> getProceduresForOrganization(String id) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(OWNING_ORG_REF_ID).equal(id);
        return query.asList();
    }

    public List<MaintenanceProcedure> getProceduresForFacilitySystem(String id, String currentNodeId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("facilitySystem.id").equal(id);
        query.field(OWNING_ORG_REF_ANCESTRY).contains(currentNodeId);
        return query.asList();
    }

    public List<MaintenanceProcedure> getProceduresForFacilitySubsystem(String id, String currentNodeId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("facilitySubsystem.id").equal(id);
        query.field(OWNING_ORG_REF_ANCESTRY).contains(currentNodeId);
        return query.asList();
    }

    public List<MaintenanceProcedure> getProceduresForNomenclature(String id, String currentNodeId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(NOMENCLATURE_REF_ID).equal(id);

        if (!StringUtil.isBlankOrNull(currentNodeId)) {
            query.or(
                    query.field(OWNING_ORG_REF_ANCESTRY).contains(currentNodeId),
                    query.field(AUTHORITATIVE_SOURCE_REF_ID).exists()
            );
        } else {  // The currentNodeId could be null if updated by MDB ref sync...prevent NPException
            query.field(AUTHORITATIVE_SOURCE_REF_ID).exists();
        }

        return query.asList();
    }

    public List<MaintenanceProcedure> getRegulatoryComplianceProcedures(String currentNodeId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("procedureType").equal(EProcedureType.REGULATORY_COMPLIANCE.displayText);
        query.field(OWNING_ORG_REF_ANCESTRY).contains(currentNodeId);
        return query.asList();
    }

    public MaintenanceProcedure setToolsAndMaterials(String id, List<ToolsAndMaterial> toolsAndMaterials) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("toolsAndMaterials", toolsAndMaterials);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure setResources(String id, List<Resource> resources) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("resources", resources);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure saveTasks(String id, List<String> tasks) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("tasks", tasks);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure setReview(String id, Review review) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("review", review);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure saveSafety(String id, String editSafety) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("safetyPrecautions", editSafety);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public List<MaintenanceProcedure> getProceduresForSkill(String id, String currentNodeId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("skillRef.id").equal(id);
        query.field(OWNING_ORG_REF_ANCESTRY).contains(currentNodeId);
        return query.asList();
    }

    public MaintenanceProcedure saveNote(String id, Note note) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();

        if (!StringUtil.isEmptyOrNull(note.noteId)) {
            query.field("notes.noteId").equal(note.noteId);
            updateOperations.set("notes.$", note);
        } else {
            note.noteId = UUID.randomUUID().toString();
            updateOperations.push("notes", note);
        }

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure removeNote(String id, Note note) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("notes", note);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure saveInspection(String id, String candidate, String notes) {
        boolean b = Boolean.parseBoolean(candidate);
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("ipiCandidate", b);
        updateOperations.set("ipiNotes", notes);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public List<MaintenanceProcedure> getProceduresByAuthoritativeSourceId(String id) {
        Query<MaintenanceProcedure> query = getQuery();
        query.and(
                query.criteria(AUTHORITATIVE_SOURCE_REF_ID).exists(),
                query.criteria(AUTHORITATIVE_SOURCE_REF_ID).notEqual(null),
                query.criteria(AUTHORITATIVE_SOURCE_REF_ID).equal(id)
        );
        return query.asList();
    }

    public List<MaintenanceProcedure> getByProcedureIdentifier(String procedureIdentifier, String orgId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.and(
                query.criteria(PROCEDURE_IDENTIFIER).equalIgnoreCase(procedureIdentifier),
                query.or(
                        query.criteria(OWNING_ORG_REF_ID).equal(orgId),
                        query.criteria(AUTHORITATIVE_SOURCE_REF_ID).exists()
                )
        );

        return query.asList();
    }

    public MaintenanceProcedure saveAssemblyCategoryRef(String id, AssemblyCategoryRef assemblyCategoryRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("assemblyCategoryRef", assemblyCategoryRef);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure saveAuthoritativeSourceRef(String id, AuthoritativeSourceRef authoritativeSourceRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("authoritativeSourceRef", authoritativeSourceRef);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure saveFacilitySystemRef(String id, FacilitySystemRef facilitySystemRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("facilitySystemRef", facilitySystemRef);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure saveFacilitySubsystemRef(String id, FacilitySubsystemRef facilitySubsystemRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("facilitySubsystemRef", facilitySubsystemRef);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure saveFrequencyRef(String id, FrequencyRef frequencyRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set(FREQUENCY_REF, frequencyRef);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure saveNomenclatureRef(String id, NomenclatureRef nomenclatureRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("nomenclatureRef", nomenclatureRef);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure saveOwningOrganizationRef(String id, OrganizationRef owningOrganizationRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set(OWNING_ORG_REF, owningOrganizationRef);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure saveSkillRef(String id, SkillRef skillRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("skillRef", skillRef);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public int deleteOwningOrganizationRef(OrganizationRef organizationRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(OWNING_ORG_REF_ID).equal(organizationRef.getId());
        UpdateOperations<MaintenanceProcedure> op = getDatabaseOperation();
        op.set(OWNING_ORG_REF, null);
        return this.update(query, op);
    }

    public int updateOwningOrganizationRef(OrganizationRef organizationRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(OWNING_ORG_REF_ID).equal(organizationRef.getId());
        UpdateOperations<MaintenanceProcedure> op = getDatabaseOperation();
        op.set(OWNING_ORG_REF, organizationRef);
        return this.update(query, op);
    }

    public int deleteFrequencyRef(FrequencyRef frequencyRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(FREQUENCY_REF_ID).equal(frequencyRef.getId());
        UpdateOperations<MaintenanceProcedure> op = getDatabaseOperation();
        op.set(FREQUENCY_REF, null);
        return this.update(query, op);
    }

    public int updateFrequencyRef(FrequencyRef frequencyRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(FREQUENCY_REF_ID).equal(frequencyRef.getId());
        UpdateOperations<MaintenanceProcedure> op = getDatabaseOperation();
        op.set(FREQUENCY_REF, frequencyRef);
        return this.update(query, op);
    }

    public int updateRegulatoryComplianceActionRef(RegulatoryComplianceActionRef regulatoryComplianceActionRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(REGULATORY_COMPLIANCE_ACTION_REF_ID).equal(regulatoryComplianceActionRef.getId());
        UpdateOperations<MaintenanceProcedure> op = getDatabaseOperation();
        op.set(REGULATORY_COMPLIANCE_ACTION_REF, regulatoryComplianceActionRef);
        return this.update(query, op);
    }

    public int updateRegulatoryComplianceCodeRef(RegulatoryComplianceCodeRef regulatoryComplianceCodeRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(REGULATORY_COMPLIANCE_CODE_REF_ID).equal(regulatoryComplianceCodeRef.getId());
        UpdateOperations<MaintenanceProcedure> op = getDatabaseOperation();
        op.set(REGULATORY_COMPLIANCE_CODE_REF, regulatoryComplianceCodeRef);
        return this.update(query, op);
    }
}
