package logicole.servers.asset.dao;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.classification.ManufacturerContact;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;
import java.util.UUID;

@Dependent
public class ManufacturerContactDao extends BaseAssetDao<ManufacturerContact> {

    private static final String COLLECTION_NAME = "ManufacturerContact";
    private static final boolean ALLOW_DELETE = true;
    private static final String MANUFACTURER_ID = "manufacturerId";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ID = MANAGED_BY_NODE_REF + ".id";

    public ManufacturerContactDao() {
        super(ManufacturerContact.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<ManufacturerContact> getManufacturerContacts(String manufacturerId, String managedByNodeId) {
        Query<ManufacturerContact> query = getQuery();
        query.field(MANUFACTURER_ID).equal(manufacturerId);
        query.field(MANAGED_BY_NODE_REF_ID).equal(managedByNodeId);
        return query.asList();
    }

    public ManufacturerContact saveManufacturerContactDetails(ManufacturerContact contact) {
        Query<ManufacturerContact> query = getQueryForId(contact.getId());
        UpdateOperations<ManufacturerContact> updateOperations = getDatabaseOperation();

        updateOperations.set("firstName", contact.firstName);
        updateOperations.set("lastName", contact.lastName);
        if (contact.contactType != null) {
            updateOperations.set("contactType", contact.contactType.name());
        } else {
            updateOperations.set("contactType", null);
        }
        updateOperations.set("title", contact.title);
        updateOperations.set("address1", contact.address1);
        updateOperations.set("address2", contact.address2);
        updateOperations.set("city", contact.city);
        updateOperations.set("state", contact.state);
        updateOperations.set("zip", contact.zip);
        updateOperations.set("country", contact.country);
        updateOperations.set("phone", contact.phone);
        updateOperations.set("fax", contact.fax);
        updateOperations.set("email", contact.email);
        return this.findOneAndUpdate(query, updateOperations);
    }

    public ManufacturerContact saveNote(String id, Note note) {
        Query<ManufacturerContact> query = getQueryForId(id);
        UpdateOperations<ManufacturerContact> updateOperations = getDatabaseOperation();

        if (!StringUtil.isEmptyOrNull(note.noteId)) {
            query.field("notes.noteId").equal(note.noteId);
            updateOperations.set("notes.$", note);
        } else {
            note.noteId = UUID.randomUUID().toString();
            updateOperations.push("notes", note);
        }

        return this.findOneAndUpdate(query, updateOperations);
    }

    public ManufacturerContact removeNote(String id, Note note) {
        Query<ManufacturerContact> query = getQueryForId(id);

        UpdateOperations<ManufacturerContact> updateOperations = getDatabaseOperation();
        updateOperations.pull("notes", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
