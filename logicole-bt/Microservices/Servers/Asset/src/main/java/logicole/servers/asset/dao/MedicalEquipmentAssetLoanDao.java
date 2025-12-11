package logicole.servers.asset.dao;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.management.MedicalEquipmentAssetLoan;
import logicole.common.datamodels.asset.management.MedicalEquipmentAssetLoanRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;

@Dependent
public class MedicalEquipmentAssetLoanDao extends BaseAssetDao<MedicalEquipmentAssetLoan> {
    @Inject
    private StringUtil stringUtil;

    private static final String COLLECTION_NAME = "MedicalEquipmentAssetLoan";
    private static final boolean ALLOW_DELETE = false;
    private static final String ID_FIELD = "_id";
    private static final String LOAN_IDENTIFIER = "loanIdentifier";
    private static final String ORGANIZATION_REF = "managedByNodeRef";
    private static final String ORGANIZATION_REF_ID = ORGANIZATION_REF + ".id";

    public MedicalEquipmentAssetLoanDao() { super(MedicalEquipmentAssetLoan.class, COLLECTION_NAME, MedicalEquipmentAssetLoanRef.class, ALLOW_DELETE); }

    public MedicalEquipmentAssetLoan addMedicalEquipmentAssetLoanNote(String loanId, Note note) {
        Query<MedicalEquipmentAssetLoan> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(loanId));

        UpdateOperations<MedicalEquipmentAssetLoan> op = getDatabaseOperation();
        note.noteId = stringUtil.getUUID();
        op.push("notes", note);

        return findOneAndUpdate(query, op);
    }

    public MedicalEquipmentAssetLoan getMedicalEquipmentAssetLoanRecordById(String id) {
        Query<MedicalEquipmentAssetLoan> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));
        return query.get();
    }

    public List<MedicalEquipmentAssetLoan> getMELoanWithHighestIdentifierBySite(String siteOrgId) {
        Query<MedicalEquipmentAssetLoan> query = getQuery();
        query.field(ORGANIZATION_REF_ID).equal(siteOrgId);
        query.order(Sort.descending(LOAN_IDENTIFIER));
        query.limit(1);

        return query.asList();
    }

    public MedicalEquipmentAssetLoanRef getMedicalEquipmentAssetLoanRefById(String id) {
        Query<MedicalEquipmentAssetLoan> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));
        return query.get().getRef();
    }

    public MedicalEquipmentAssetLoan removeMedicalEquipmentAssetLoanNote(String loanId, Note note) {
        Query<MedicalEquipmentAssetLoan> query = getQuery();

        query.field(ID_FIELD).equal(new ObjectId(loanId));
        UpdateOperations<MedicalEquipmentAssetLoan> op = getDatabaseOperation();
        op.pull("notes", note);

        return findOneAndUpdate(query, op);
    }

    public MedicalEquipmentAssetLoan saveMedicalEquipmentAssetLoanNote(String loanId, Note note) {
        Query<MedicalEquipmentAssetLoan> query = getQuery();

        query.field(ID_FIELD).equal(new ObjectId(loanId));
        UpdateOperations<MedicalEquipmentAssetLoan> op = getDatabaseOperation();
        query.field("notes.noteId").equal(note.noteId);
        op.set("notes.$", note);

        return findOneAndUpdate(query, op);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(ORGANIZATION_REF, organizationRef);
    }
}
