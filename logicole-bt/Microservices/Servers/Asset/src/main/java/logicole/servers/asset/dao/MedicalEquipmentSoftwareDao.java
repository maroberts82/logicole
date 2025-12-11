package logicole.servers.asset.dao;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.management.MedicalEquipmentSoftware;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;

@Dependent
public class MedicalEquipmentSoftwareDao extends BaseAssetDao<MedicalEquipmentSoftware> {

    @Inject
    private StringUtil stringUtil;

    private static final String COLLECTION_NAME = "MedicalEquipmentSoftware";
    private static final boolean ALLOW_DELETE = true;

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    private static final String LICENSES = "licenses";
    public static final String ASSET_ID = "licenses.registryList.assetRef.id";

    public MedicalEquipmentSoftwareDao() {  super(MedicalEquipmentSoftware.class, COLLECTION_NAME, ALLOW_DELETE); }

    public MedicalEquipmentSoftware saveSoftwareLicense(MedicalEquipmentSoftware medicalEquipmentSoftware) {
        Query<MedicalEquipmentSoftware> query = getQueryForId(medicalEquipmentSoftware.getId());

        UpdateOperations<MedicalEquipmentSoftware> op = getDatabaseOperation();
        op.set(LICENSES, medicalEquipmentSoftware.licenses);

        return findOneAndUpdate(query, op);
    }

    public MedicalEquipmentSoftware addNote(String id, Note note) {
        Query<MedicalEquipmentSoftware> query = getQueryForId(id);

        UpdateOperations<MedicalEquipmentSoftware> updateOperations = getDatabaseOperation();
        note.noteId = stringUtil.getUUID();
        updateOperations.push("notes", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public MedicalEquipmentSoftware saveNote(String id, Note note) {
        Query<MedicalEquipmentSoftware> query = getQueryForId(id);

        UpdateOperations<MedicalEquipmentSoftware> updateOperations = getDatabaseOperation();
        query.field("notes.noteId").equal(note.noteId);
        updateOperations.set("notes.$", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public MedicalEquipmentSoftware removeNote(String id, Note note) {
        Query<MedicalEquipmentSoftware> query = getQueryForId(id);

        UpdateOperations<MedicalEquipmentSoftware> updateOperations = getDatabaseOperation();
        updateOperations.pull("notes", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public List<MedicalEquipmentSoftware> getMedicalEquipmentSoftwareByAssetId(String assetId) {
        Query<MedicalEquipmentSoftware> query = getQuery();
        query.field(ASSET_ID).equal(assetId);
        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

}
