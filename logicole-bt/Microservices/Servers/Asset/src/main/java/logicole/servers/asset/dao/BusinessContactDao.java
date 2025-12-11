package logicole.servers.asset.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.*;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Dependent
public class BusinessContactDao extends BaseAssetDao<BusinessContact> {

    private static final String COLLECTION_NAME = "BusinessContact";
    private static final boolean ALLOW_DELETE = false;
    private static final String IS_ACTIVE = "isActive";
    private static final String NAME = "name";
    private static final String ID_FIELD = "_id";
    private static final String SCOPE_NODE_REFS_ANCESTRY = "scopeNodeRefs.ancestry";
    private static final String SCOPE_NODE_REFS_ID = "scopeNodeRefs.id";
    private static final String SCOPE_NODE_REF_ELEMENTS = "scopeNodeRefs.$[element]";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ANCESTRY = "managedByNodeRef.ancestry";
    private static final String MANAGED_BY_ORG_REF_ID = "managedByNodeRef.id";
    private static final String SERVICES_SKILL_REF_ID = "services.skillRef.id";
    private static final String SERVICES_SKILL_REF_NAME = "services.skillRef.name";
    private static final String CONTACTS_CONTACT_ID = "contacts.contactId";
    private static final String TYPES = "types";
    private static final String IS_QUALITY_ASSURANCE_ORGANIZATION = "isQualityAssuranceOrganization";

    public BusinessContactDao() {  super(BusinessContact.class, COLLECTION_NAME, ALLOW_DELETE); }

    public List<BusinessContact> findContacts(FindContactsQuery findContactsQuery, List<String> dbSearchFields, String currentUserCurrentNodeId){
        Query<BusinessContact> query = getQuery();

        if(StringUtil.isEmptyOrNull(findContactsQuery.searchString)){
            return new ArrayList<>();
        }

        query.field(IS_ACTIVE).equal(true);

        if (!currentUserCurrentNodeId.equals(OrganizationConstants.DEV_ORG_ID)) {
            query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(currentUserCurrentNodeId);
        }

        if (!StringUtil.isEmptyOrNull(findContactsQuery.specificSkill)) {
            query.field(EMenuSelectionFields.SKILL.field).regexMatchIgnoreCase(findContactsQuery.specificSkill);
        }

        List<Constraint> orConstraints = new ArrayList<>();
        for(String specificTypes : findContactsQuery.specificTypes){
            Constraint constraint = query.criteria(EMenuSelectionFields.TYPES.field).regexMatchIgnoreCase(specificTypes);
            orConstraints.add(constraint);
        }

        for(String dbSearchField : dbSearchFields){
            Constraint constraint = query.criteria(dbSearchField).regexMatchIgnoreCase(findContactsQuery.searchString);
            orConstraints.add(constraint);
        }

        if(!orConstraints.isEmpty()){
            query.or(orConstraints.toArray(new Constraint[orConstraints.size()]));
        }

        query.order(NAME);

        return query.asList();
    }

    public List<BusinessContact> getBusinessContacts(String isActive, String currentUserCurrentNodeId) {
        Query<BusinessContact> query = getQuery();
        if (isActive != null) {
            query.field(IS_ACTIVE).equal(isActive.equals("true"));
        }

            query.field(SCOPE_NODE_REFS_ID).equal(currentUserCurrentNodeId);


        return query.asList();
    }

    public List<BusinessContact> findByName(String name){
        Query<BusinessContact> query = getQuery();
        query.field(NAME).equalIgnoreCase(name);
        return query.asList();
    }

    public List<BusinessContact> findByNameAndNodeId(String name, String currentUserCurrentNodeId)
    {
        Query<BusinessContact> query = getQuery();
        query.field(NAME).equalIgnoreCase(name);
        query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(currentUserCurrentNodeId);
        return query.asList();
    }

    public List<BusinessContact> findByTypesAndSkill(List<String> types, String skillId){
        Query<BusinessContact> query = getQuery();
        query.or(query.field(IS_ACTIVE).equal(true), query.field(IS_ACTIVE).equal(null));
        if(!StringUtil.isEmptyOrNull(skillId)){
            query.field(SERVICES_SKILL_REF_ID).equal(skillId);
        }
        query.field(TYPES).hasAnyOf(types);
        return query.asList();
    }

    public List<BusinessContact> getAllBusinessContacts(String selectedStatus){
        Query<BusinessContact> query = getQuery();
        if(selectedStatus.equalsIgnoreCase("ACTIVE")) {
            query.or(query.field(IS_ACTIVE).equal(true),
                     query.field(IS_ACTIVE).equal(null));
        }
        else if(selectedStatus.equalsIgnoreCase("INACTIVE")) {
            query.field(IS_ACTIVE).equal(false);
        }
        return query.asList();
    }

    public List<BusinessContact> findAllContactsByNodeId(String selectedStatus, String currentUserCurrentNodeId){
        Query<BusinessContact> query = getQuery();
        if(selectedStatus.equalsIgnoreCase("ACTIVE")) {
            query.or(query.field(IS_ACTIVE).equal(true),
                    query.field(IS_ACTIVE).equal(null));
        }
        else if(selectedStatus.equalsIgnoreCase("INACTIVE")){
            query.field(IS_ACTIVE).equal(false);
        }
        query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(currentUserCurrentNodeId);
        return query.asList();
    }

    public List<BusinessContact> findByTypeAndNodeId(List<String> types, String currentUserCurrentNodeId, String skillId){
        Query<BusinessContact> query = getQuery();
        query.or(query.field(IS_ACTIVE).equal(true), query.field(IS_ACTIVE).equal(null));
        query.field(TYPES).hasAnyOf(types);
        query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(currentUserCurrentNodeId);
        if(!StringUtil.isEmptyOrNull(skillId)){
            query.field(SERVICES_SKILL_REF_ID).equal(skillId);
        }
        return query.asList();
    }

    public List<BusinessContact> getBusinessContactBySkill(String skill) {
        Query<BusinessContact> query = getQuery();
        query.or(query.field(IS_ACTIVE).equal(true), query.field(IS_ACTIVE).equal(null));
        query.field(SERVICES_SKILL_REF_NAME).equal(skill);
        return query.asList();
    }

    public List<BusinessContact> findByNameAndDivision(String name, String division)
    {
        Query<BusinessContact> query = getQuery();
        query.field(NAME).equalIgnoreCase(name);
        query.field("division").equalIgnoreCase(division);
        return query.asList();
    }

    public List<BusinessContact> getBusinessContactBySkillScope(String skill, String currentUserCurrentNodeId) {
        Query<BusinessContact> query = this.getQuery();
        query.or(query.field(IS_ACTIVE).equal(true), query.field(IS_ACTIVE).equal(null));
        query.field(SERVICES_SKILL_REF_NAME).equalIgnoreCase(skill);
        query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(currentUserCurrentNodeId);

        return query.asList();
    }

    public BusinessContact getBusinessContactByContactId(String contactId) {
        Query<BusinessContact> query = this.getQuery();
        query.field(CONTACTS_CONTACT_ID).contains(contactId);
        return query.get();
    }

    public List<BusinessContact> getBusinessContactsByContactIds(List<String> contactIds) {
        Query<BusinessContact> query = this.getQuery();
        query.field(CONTACTS_CONTACT_ID).in(contactIds);
        return query.asList();
    }

    public List<BusinessContact> getBusinessContactsForQualityAssurance(String currentUserCurrentNodeId) {
        Query<BusinessContact> query = this.getQuery();
        query.or(query.field(IS_ACTIVE).equal(true), query.field(IS_ACTIVE).equal(null));
        query.field(IS_QUALITY_ASSURANCE_ORGANIZATION).equal(true);
        query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(currentUserCurrentNodeId);

        return query.asList();
    }

    public List<BusinessContactRef> getRPEManufacturerNames(String currentUserCurrentNodeId) {
        List<BusinessContact> businessContactList;
        List<BusinessContactRef> businessContactRefList = new ArrayList<>();

        Query<BusinessContact> query = getQuery();
        query.field(TYPES).contains(EBusinessContactType.MANUFACTURER.toString());
        query.or(query.field(IS_ACTIVE).equal(true), query.field(IS_ACTIVE).equal(null));
        query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(currentUserCurrentNodeId);

        businessContactList = query.asList();

        for(BusinessContact businessContact : businessContactList){
            businessContactRefList.add(businessContact.getRef());
        }

        return businessContactRefList;
    }

    public List<BusinessContactRef> getAllRPEBusinessContacts(String currentUserCurrentNodeId) {
        List<BusinessContact> businessContactList;
        List<BusinessContactRef> businessContactRefList = new ArrayList<>();

        Query<BusinessContact> query = getQuery();
        query.or(query.field(IS_ACTIVE).equal(true), query.field(IS_ACTIVE).equal(null));
        if (Objects.nonNull(currentUserCurrentNodeId)) {
            query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(currentUserCurrentNodeId);
        }

        businessContactList = query.asList();

        for(BusinessContact businessContact : businessContactList){
            businessContactRefList.add(businessContact.getRef());
        }

        return businessContactRefList;
    }

    public BusinessContact setBusinessContactInActive(String id, boolean status) {
        Query<BusinessContact> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<BusinessContact> op = getDatabaseOperation();
        op.set(IS_ACTIVE, status);

        this.update(query, op);
        return this.findById(id);
    }

     public void updateOrgRefsInBusinessContact(OrganizationRef organizationRef) {
         Query<BusinessContact> managedByNodeRefQuery = getQuery();
         managedByNodeRefQuery.criteria(MANAGED_BY_ORG_REF_ID).equal(organizationRef.id);
         UpdateOperations<BusinessContact> managedByNodeRefOps = getDatabaseOperation();
         managedByNodeRefOps.set(MANAGED_BY_NODE_REF, organizationRef);
         update(managedByNodeRefQuery, managedByNodeRefOps);

         Query<BusinessContact> scopeNodeRefQuery = getQuery();
         scopeNodeRefQuery.criteria(SCOPE_NODE_REFS_ANCESTRY).equal(organizationRef.id);
         UpdateOperations<BusinessContact> scopeNodeRefOps = getDatabaseOperation();
         scopeNodeRefOps.set(SCOPE_NODE_REF_ELEMENTS, organizationRef);

         UpdateOptions updateOptions = new UpdateOptions();
         updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", organizationRef.id)));
         update(scopeNodeRefQuery, scopeNodeRefOps, updateOptions);
     }

    public BusinessContact saveNote(String id, Note note) {
        Query<BusinessContact> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        UpdateOperations<BusinessContact> updateOperations = getDatabaseOperation();

        if (!StringUtil.isEmptyOrNull(note.noteId)) {
            query.field("notes.noteId").equal(note.noteId);
            updateOperations.set("notes.$", note);
        } else {
            note.noteId = UUID.randomUUID().toString();
            updateOperations.push("notes", note);
        }

        this.update(query, updateOperations);
        return this.findById(id);
    }

    public BusinessContact removeNote(String id, Note note) {
        Query<BusinessContact> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<BusinessContact> updateOperations = getDatabaseOperation();
        updateOperations.pull("notes", note);
        this.update(query, updateOperations);
        return this.findById(id);
    }

    public boolean isThereNoOtherQualityAssuranceOrgInAncestry(BusinessContact businessContact) {

        Query<BusinessContact> query = getQuery();

        if (businessContact.getId() != null) {
            query.field("_id").notEqual(new ObjectId(businessContact.getId()));
        }

        query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(businessContact.managedByNodeRef.id);

        query.field("isQualityAssuranceOrganization").equal(true);
        return query.count() == 0;
    }

    public boolean isThereOtherQualityAssurancePercentInAncestry(BusinessContact businessContact) {
        Query<BusinessContact> query = getQuery();

        if (businessContact.getId() != null) {
            query.field("_id").notEqual(new ObjectId(businessContact.getId()));
        }

        query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(businessContact.managedByNodeRef.id);
        query.field("qualityAssurancePercent").greaterThan(0);
        return query.count() > 0;
    }

    public boolean isThisDuplicateBusinessContact(BusinessContact businessContact, List<String> specificTypes, Boolean isNewRecord) {

        Query<BusinessContact> query = getQuery();
        if (!isNewRecord){
            query.field(ID_FIELD).notEqual(new ObjectId(businessContact.getId()));
        }
        query.field(NAME).equalIgnoreCase(businessContact.name);
        query.field(MANAGED_BY_ORG_REF_ID).equal(businessContact.managedByNodeRef.id);
        query.field(TYPES).hasAnyOf(specificTypes);

        return query.count() > 0;
    }
}
