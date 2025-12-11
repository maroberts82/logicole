package logicole.gateway.services.realpropertyproject;

import io.swagger.annotations.Api;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.*;
import logicole.common.datamodels.system.TagRef;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"RealPropertyProject"})
@ApplicationScoped
@Path("/requirementlookup")
public class RequirementLookupRestApi extends ExternalRestApi<RequirementLookupService> {

    @GET
    @Path("/getRequirementTypes")
    public List<RequirementType> getRequirementTypes() {
        return service.getRequirementTypes();
    }

    @GET
    @Path("/getRequirementTypeRefs")
    public List<RequirementTypeRef> getRequirementTypeRefs() {
        return service.getRequirementTypeRefs();
    }

    @GET
    @Path("/getRequirementClasses")
    public List<String> getRequirementClasses() { return service.getRequirementClasses(); }

    @GET
    @Path("/getRequirementCodes")
    public List<RequirementCode> getRequirementCodes() {
        return service.getRequirementCodes();
    }

    @POST
    @Path("/updateRequirementCode")
    public RequirementCode updateRequirementCode(RequirementCode requirementCode) {
        return service.updateRequirementCode(requirementCode);
    }

    @POST
    @Path("/createRequirementCode")
    public RequirementCode createRequirementCode(RequirementCode requirementCode) {
        return service.createRequirementCode(requirementCode);
    }

    @GET
    @Path("/deleteRequirementCode")
    public boolean deleteRequirementCode(@QueryParam("RequirementCodeId") String id) {
        return service.deleteRequirementCode(id);
    }

    @GET
    @Path("/getRequirementCodeRefs")
    public List<RequirementCodeRef> getRequirementCodeRefs() {
        return service.getRequirementCodeRefs();
    }

    @GET
    @Path("/getRequirementPriorities")
    public List<ERequirementPriority> getRequirementPriorities() {
        return service.getRequirementPriorities();
    }

    @GET
    @Path("/getRealPropertyTags")
    public List<TagRef> getRealPropertyTags() { return service.getRealPropertyTags(); }

    @GET
    @Path("/getRequirementCriticalities")
    public List<String> getRequirementCriticalities() {
        return service.getRequirementCriticalities();
    }

    @GET
    @Path("/getRequirementHazardSeverities")
    public List<String> getRequirementHazardSeverities() {
        return service.getRequirementHazardSeverities();
    }

    @GET
    @Path("/getRequirementProbabilities")
    public List<ERequirementProbability> getRequirementProbabilities() {
        return service.getRequirementProbabilities();
    }

    @GET
    @Path("/getRequirementWorkMethods")
    public List<RequirementWorkMethod> getRequirementWorkMethods() {
        return service.getRequirementWorkMethods();
    }

    @GET
    @Path("/getRequirementWorkMethodRefs")
    public List<RequirementWorkMethodRef> getRequirementWorkMethodRefs() {
        return service.getRequirementWorkMethodRefs();
    }

    @GET
    @Path("/getRequirementCategories")
    public List<RequirementCategory> getRequirementCategories() {
        return service.getRequirementCategories();
    }

    @POST
    @Path("/updateRequirementCategory")
    public RequirementCategory updateRequirementCategory(RequirementCategory requirementCategory) {
        return service.updateRequirementCategory(requirementCategory);
    }

    @POST
    @Path("/createRequirementCategory")
    public RequirementCategory createRequirementCategory(RequirementCategory requirementCategory) {
        return service.createRequirementCategory(requirementCategory);
    }

    @GET
    @Path("/deleteRequirementCategory")
    public boolean deleteRequirementCategory(@QueryParam("RequirementCategoryId") String requirementCategoryId) {
        return service.deleteRequirementCategory(requirementCategoryId);
    }

    @GET
    @Path("/getRequirementCategoryRefs")
    public List<RequirementCategoryRef> getRequirementCategoryRefs() {
        return service.getRequirementCategoryRefs();
    }

    @GET
    @Path("/getRequirementSources")
    public List<String> getRequirementSources() {
        return service.getRequirementSources();
    }

    @GET
    @Path("/getRequirementEstimateSources")
    public List<String> getRequirementEstimateSources() {
        return service.getRequirementEstimateSources();
    }

    @GET
    @Path("/getRequirementExecutionMethods")
    public List<RequirementExecutionMethod> getRequirementExecutionMethods() {
        return service.getRequirementExecutionMethods();
    }

    @POST
    @Path("/updateRequirementExecutionMethod")
    public RequirementExecutionMethod updateRequirementExecutionMethod(RequirementExecutionMethod requirementExecutionMethod) {
        return service.updateRequirementExecutionMethod(requirementExecutionMethod);
    }

    @POST
    @Path("/createRequirementExecutionMethod")
    public RequirementExecutionMethod createRequirementExecutionMethod(RequirementExecutionMethod requirementExecutionMethod) {
        return service.createRequirementExecutionMethod(requirementExecutionMethod);
    }

    @GET
    @Path("/deleteRequirementExecutionMethod")
    public boolean deleteRequirementExecutionMethod(@QueryParam("RequirementExecutionMethodId") String id) {
        return service.deleteRequirementExecutionMethod(id);
    }

    @GET
    @Path("/getRequirementExecutionMethodRefs")
    public List<RequirementExecutionMethodRef> getRequirementExecutionMethodRefs() {
        return service.getRequirementExecutionMethodRefs();
    }

    @GET
    @Path("/getAllOverheadType")
    public List<String> getAllOverheadType() {
        return service.getAllOverheadType();
    }

    @GET
    @Path("/getRequirementProgramTypes")
    public List<String> getRequirementProgramTypes() {
        return service.getRequirementProgramTypes();
    }

    @GET
    @Path("/getRequirementProgramDesignStatus")
    public List<String> getRequirementProgramDesignStatus() {
        return service.getRequirementProgramDesignStatus();
    }

    @POST
    @Path("/updateRequirementWorkMethod")
    public RequirementWorkMethod updateRequirementWorkMethod(RequirementWorkMethod requirementWorkMethod) {
        return service.updateRequirementWorkMethod(requirementWorkMethod);
    }

    @POST
    @Path("/createRequirementWorkMethod")
    public RequirementWorkMethod createRequirementWorkMethod(RequirementWorkMethod requirementWorkMethod) {
        return service.createRequirementWorkMethod(requirementWorkMethod);
    }

    @GET
    @Path("/deleteRequirementWorkMethod")
    public boolean deleteRequirementWorkMethod(@QueryParam("RequirementWorkMethodId") String id) {
        return service.deleteRequirementWorkMethod(id);
    }

    @POST
    @Path("/updateRequirementType")
    public RequirementType updateRequirementType(RequirementType requirementType) {
        return service.updateRequirementType(requirementType);
    }

    @POST
    @Path("/createRequirementType")
    public RequirementType createRequirementType(RequirementType requirementType) {
        return service.createRequirementType(requirementType);
    }

    @GET
    @Path("/deleteRequirementType")
    public boolean deleteRequirementType(@QueryParam("RequirementTypeId") String id) {
        return service.deleteRequirementType(id);
    }

    @POST
    @Path("/updateRequirementFundingSource")
    public RequirementFundingSource updateRequirementFundingSource(RequirementFundingSource requirementFundingSource) {
        return service.updateRequirementFundingSource(requirementFundingSource);
    }

    @POST
    @Path("/createRequirementFundingSource")
    public RequirementFundingSource createRequirementFundingSource(RequirementFundingSource requirementFundingSource){
        return service.createRequirementFundingSource(requirementFundingSource);
    }

    @GET
    @Path("/deleteRequirementFundingSource")
    public boolean deleteRequirementFundingSource(@QueryParam("RequirementFundingSourceId") String id){
        return service.deleteRequirementFundingSource(id);
    }

    @GET
    @Path("/getRequirementFundingSources")
    public List<RequirementFundingSource> getRequirementFundingSources() {
        return service.getRequirementFundingSources();
    }

    @GET
    @Path("/getRequirementFundingSourceRefs")
    public List<RequirementFundingSourceRef> getRequirementFundingSourceRefs() {
        return service.getRequirementFundingSourceRefs();
    }

    @GET
    @Path("/getFacilitySystemRefs")
    public List<FacilitySystemRef> getFacilitySystemRefs() {
        return service.getFacilitySystemRefs();
    }

    @GET
    @Path("/getFacilitySubsystemForFacilitySystem")
    public List<FacilitySubsystemRef> getFacilitySubsystemForFacilitySystem(@QueryParam("facilitySystemCode") String facilitySystemCode) {
        return service.getFacilitySubsystemForFacilitySystem(facilitySystemCode);
    }
}
