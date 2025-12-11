package logicole.servers.realpropertyproject;

import logicole.apis.realpropertyproject.IRequirementLookupMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.realpropertyproject.lookupdata.*;
import logicole.common.servers.servers.Microservice;
import logicole.servers.realpropertyproject.business.RequirementLookupManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class RequirementLookupMicroservice extends Microservice implements IRequirementLookupMicroserviceApi {

    public RequirementLookupMicroservice() {
        super("Real Property Project Requirement Lookup");
    }

    @Inject
    private RequirementLookupManager lookupManager;

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = lookupManager;
    }

    @Override
    public String getUserName() {
        return lookupManager.getUesrName();
    }

    @Override
    public List<RequirementType> getRequirementTypes() {
        return lookupManager.getRequirementTypes();
    }

    @Override
    public List<RequirementCode> getRequirementCodes() {
        return lookupManager.getRequirementCodes();
    }

    @Override
    public List<RequirementWorkMethod> getRequirementWorkMethods() {
        return lookupManager.getRequirementWorkMethods();
    }

    @Override
    public List<RequirementCategory> getRequirementCategories() {
        return lookupManager.getRequirementCategories();
    }

    @Override
    public List<RequirementExecutionMethod> getRequirementExecutionMethods() {
        return lookupManager.getRequirementExecutionMethods();
    }
    @Override
    public RequirementCategory getRequirementCategoryByCode(String code) {
        return lookupManager.getRequirementCategoryByCode(code);
    }

    @Override
    public RequirementCategory createRequirementCategory(RequirementCategory requirementCategory) {
        return lookupManager.createRequirementCategory(requirementCategory);
    }

    @Override
    public RequirementCategory getRequirementCategoryById(String id ) {
        return lookupManager.getRequirementCategoryById(id);
    }

    @Override
    public RequirementCategory updateRequirementCategory(RequirementCategory requirementCategory) {
        return lookupManager.updateRequirementCategory(requirementCategory);
    }

    @Override
    public boolean deleteRequirementCategory(String requirementCategoryId) {
        return lookupManager.deleteRequirementCategory(requirementCategoryId);
    }

    @Override
    public  RequirementCode getRequirementCodeByCode(String code){
        return lookupManager.getRequirementCodeByCode(code);
    }

    @Override
    public RequirementCode getRequirementCodeById(String id) {
        return lookupManager.getRequirementCodeById(id);
    }

    @Override
    public RequirementCode updateRequirementCode(RequirementCode requirementCode) {
        return lookupManager.updateRequirementCode(requirementCode);
    }

    @Override
    public RequirementCode createRequirementCode(RequirementCode requirementCode) {
        return lookupManager.createRequirementCode(requirementCode);
    }

    @Override
    public boolean deleteRequirementCode (String id){
        return lookupManager.deleteRequirementCode(id);
    }

    @Override
    public RequirementExecutionMethod updateRequirementExecutionMethod(RequirementExecutionMethod requirementExecutionMethod) {
        return lookupManager.updateRequirementExecutionMethod(requirementExecutionMethod);
    }

    @Override
    public RequirementExecutionMethod createRequirementExecutionMethod(RequirementExecutionMethod requirementExecutionMethod){
        return lookupManager.createRequirementExecutionMethod(requirementExecutionMethod);
    }

    @Override
    public boolean deleteRequirementExecutionMethod(String id) {
        return lookupManager.deleteRequirementExecutionMethod(id);
    }

    @Override
    public RequirementExecutionMethod getRequirementExecutionMethodByCode(String code){
        return lookupManager.getRequirementExecutionMethodByCode(code);
    }

    @Override
    public RequirementExecutionMethod getRequirementExecutionMethodById(String id){
        return lookupManager.getRequirementExecutionMethodById(id);
    }

    @Override
    public RequirementWorkMethod updateRequirementWorkMethod(RequirementWorkMethod requirementWorkMethod) {
        return lookupManager.updateRequirementWorkMethod(requirementWorkMethod);
    }
    @Override
    public RequirementWorkMethod createRequirementWorkMethod(RequirementWorkMethod requirementWorkMethod){
        return lookupManager.createRequirementWorkMethod(requirementWorkMethod);
    }
    @Override
    public boolean deleteRequirementWorkMethod(String id){
        return lookupManager.deleteRequirementWorkMethod(id);
    }
    @Override
    public RequirementWorkMethod getRequirementWorkMethodByCode(String code){
        return lookupManager.getRequirementWorkMethodByCode(code);
    }
    @Override
    public RequirementWorkMethod getRequirementWorkMethodById(String id){
        return lookupManager.getRequirementWorkMethodById(id);
    }

    @Override
    public RequirementType updateRequirementType(RequirementType requirementType) {
        return lookupManager.updateRequirementType(requirementType);
    }
    @Override
    public RequirementType createRequirementType(RequirementType requirementType){
        return lookupManager.createRequirementType(requirementType);
    }

    @Override
    public boolean deleteRequirementType( String id){
        return lookupManager.deleteRequirementType(id);
    }

    @Override
    public RequirementType getRequirementTypeByCode(String code){
        return lookupManager.getRequirementTypeByCode(code);
    }

    @Override
    public RequirementType getRequirementTypeById ( String id){
        return lookupManager.getRequirementTypeById(id);
    }

    @Override
    public List<RequirementFundingSource> getRequirementFundingSources(){
        return lookupManager.getRequirementFundingSources();
    }

    @Override
    public RequirementFundingSource updateRequirementFundingSource(RequirementFundingSource requirementFundingSource) {
        return lookupManager.updateRequirementFundingSource(requirementFundingSource);
    }

    @Override
    public RequirementFundingSource createRequirementFundingSource (RequirementFundingSource requirementFundingSource){
        return lookupManager.createRequirementFundingSource(requirementFundingSource);
    }

    @Override
    public boolean deleteRequirementFundingSource(String id){
        return lookupManager.deleteRequirementFundingSource(id);
    }

    @Override
    public RequirementFundingSource getRequirementFundingSourceByCode(String code){
        return lookupManager.getRequirementFundingSourceByCode(code);
    }

    @Override
    public RequirementFundingSource getRequirementFundingSourceById(String id){
        return lookupManager.getRequirementFundingSourceById(id);
    }
}
