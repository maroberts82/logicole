package logicole.servers.realpropertyproject.business;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.*;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.servers.business.BaseManager;
import logicole.servers.realpropertyproject.dao.lookup.RequirementCategoryDao;
import logicole.servers.realpropertyproject.dao.lookup.RequirementCodeDao;
import logicole.servers.realpropertyproject.dao.lookup.RequirementExecutionMethodDao;
import logicole.servers.realpropertyproject.dao.lookup.RequirementFundingSourceDao;
import logicole.servers.realpropertyproject.dao.lookup.RequirementTypeDao;
import logicole.servers.realpropertyproject.dao.lookup.RequirementWorkMethodDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class RequirementLookupManager extends BaseManager {

    @Inject
    private RequirementTypeDao requirementTypeDao;
    @Inject
    private RequirementCodeDao requirementCodeDao;
    @Inject
    private RequirementWorkMethodDao requirementWorkMethodDao;
    @Inject
    private RequirementCategoryDao requirementCategoryDao;
    @Inject
    private RequirementExecutionMethodDao requirementExecutionMethodDao;
    @Inject
    private RequirementFundingSourceDao requirementFundingSourceDao;

    public String getUesrName() {
        return getCurrentUser().fullName;
    }

    public List<RequirementType> getRequirementTypes() {
        return requirementTypeDao.findAll();
    }

    public RequirementType getRequirementType(String code) {
        return requirementTypeDao.findByCode(code);
    }

    public List<RequirementCode> getRequirementCodes() {
        return requirementCodeDao.findAll();
    }

    public RequirementCode getRequirementCode(String code) {
        return requirementCodeDao.findByCode(code);
    }

    public List<RequirementWorkMethod> getRequirementWorkMethods() {
        return requirementWorkMethodDao.findAll();
    }

    public RequirementWorkMethod getRequirementWorkMethod(String code) {
        return requirementWorkMethodDao.findByCode(code);
    }

    public List<RequirementCategory> getRequirementCategories() {
        return requirementCategoryDao.findAll();
    }

    public RequirementCategory getRequirementCategory(String code) {
        return requirementCategoryDao.findByCode(code);
    }

    public List<RequirementExecutionMethod> getRequirementExecutionMethods() {
        return requirementExecutionMethodDao.findAll();
    }

    public RequirementExecutionMethod getRequirementExecutionMethod(String code) {
        return requirementExecutionMethodDao.findByCode(code);
    }

    public RequirementCategory getRequirementCategoryByCode(String code) {
        return requirementCategoryDao.findByCode(code);
    }

    public RequirementCategory createRequirementCategory(RequirementCategory requirementCategory) {
        return requirementCategoryDao.insert(requirementCategory);
    }

    public RequirementCategory getRequirementCategoryById(String id ) {
        return requirementCategoryDao.findById(id);
    }

    public RequirementCategory updateRequirementCategory(RequirementCategory requirementCategory) {
        return requirementCategoryDao.update(requirementCategory);
    }

    public boolean deleteRequirementCategory(String requirementCategoryId) {
        requirementCategoryDao.deleteById(requirementCategoryId);
        return true;
    }

    public  RequirementCode getRequirementCodeByCode(String code){
        return requirementCodeDao.findByCode(code);
    }

    public RequirementCode getRequirementCodeById(String id) {
        return requirementCodeDao.findById(id);
    }

    public RequirementCode updateRequirementCode(RequirementCode requirementCode) {
        return requirementCodeDao.update(requirementCode);
    }

    public RequirementCode createRequirementCode(RequirementCode requirementCode) {
        return requirementCodeDao.insert(requirementCode);
    }

    public boolean deleteRequirementCode (String id){
        requirementCodeDao.deleteById(id);
        return true;
    }

    public RequirementExecutionMethod updateRequirementExecutionMethod(RequirementExecutionMethod requirementExecutionMethod) {
        return requirementExecutionMethodDao.update(requirementExecutionMethod);
    }

    public RequirementExecutionMethod createRequirementExecutionMethod(RequirementExecutionMethod requirementExecutionMethod){
        return requirementExecutionMethodDao.insert(requirementExecutionMethod);
    }

    public boolean deleteRequirementExecutionMethod(String id) {
        requirementExecutionMethodDao.deleteById(id);
        return true;
    }

    public RequirementExecutionMethod getRequirementExecutionMethodByCode(String code){
        return requirementExecutionMethodDao.findByCode(code);
    }

    public RequirementExecutionMethod getRequirementExecutionMethodById(String id){
        return requirementExecutionMethodDao.findById(id);
    }

    public RequirementWorkMethod updateRequirementWorkMethod(RequirementWorkMethod requirementWorkMethod) {
        return requirementWorkMethodDao.update(requirementWorkMethod);
    }

    public RequirementWorkMethod createRequirementWorkMethod(RequirementWorkMethod requirementWorkMethod){
        return requirementWorkMethodDao.insert(requirementWorkMethod);
    }

    public boolean deleteRequirementWorkMethod(String id){
        requirementWorkMethodDao.deleteById(id);
        return true;
    }

    public RequirementWorkMethod getRequirementWorkMethodByCode(String code){
        return requirementWorkMethodDao.findByCode(code);
    }

    public RequirementWorkMethod getRequirementWorkMethodById(String id){
        return requirementWorkMethodDao.findById(id);
    }

    public RequirementType updateRequirementType(RequirementType requirementType) {
        return requirementTypeDao.update(requirementType);
    }

    public RequirementType createRequirementType (RequirementType requirementType){
        return requirementTypeDao.insert(requirementType);
    }

    public boolean deleteRequirementType( String id){
        requirementTypeDao.deleteById(id);
        return true;
    }

    public RequirementType getRequirementTypeByCode(String code){
        return requirementTypeDao.findByCode(code);
    }

    public RequirementType getRequirementTypeById ( String id){
        return requirementTypeDao.findById(id);
    }

    public List<RequirementFundingSource> getRequirementFundingSources(){
        return requirementFundingSourceDao.findAll();
    }

    public RequirementFundingSource updateRequirementFundingSource(RequirementFundingSource requirementFundingSource) {
        return requirementFundingSourceDao.update(requirementFundingSource);
    }

    public RequirementFundingSource createRequirementFundingSource(RequirementFundingSource requirementFundingSource){
        return requirementFundingSourceDao.insert(requirementFundingSource);
    }

    public boolean deleteRequirementFundingSource(String id){
        requirementFundingSourceDao.deleteById(id);
        return true;
    }

    public RequirementFundingSource getRequirementFundingSourceByCode(String code){
        return requirementFundingSourceDao.findByCode(code);
    }

    public RequirementFundingSource getRequirementFundingSourceById (String id){
        return requirementFundingSourceDao.findById(id);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = requirementCategoryDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} RequirementCategory(ies)", refObjectName, id, count);

                count = requirementCodeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} RequirementCode(s)", refObjectName, id, count);

                count = requirementExecutionMethodDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} RequirementExecutionMethod(s)", refObjectName, id, count);

                count = requirementTypeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} RequirementType(s)", refObjectName, id, count);

                count = requirementWorkMethodDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} RequirementWorkMethod(s)", refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update Requirement data reference", refObjectName);
                break;
        }
    }
}
