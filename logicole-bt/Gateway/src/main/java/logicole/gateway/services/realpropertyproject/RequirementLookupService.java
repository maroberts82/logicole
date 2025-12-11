package logicole.gateway.services.realpropertyproject;

import logicole.apis.realpropertyproject.IRequirementLookupMicroserviceApi;
import logicole.common.datamodels.asset.classification.FacilitySubsystem;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystem;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.realpropertyproject.lookupdata.*;
import logicole.common.datamodels.system.EBusinessArea;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.system.TagService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class RequirementLookupService extends BaseGatewayService<IRequirementLookupMicroserviceApi> {
    @Inject
    AssetClassificationService assetClassificationService;

    @Inject
    AssetMaintenanceProcedureService assetMaintenanceProcedureService;

    @Inject
    OrganizationService organizationService;

    @Inject
    TagService tagService;

    public RequirementLookupService() {
        super("Requirement");
    }

    public List<RequirementType> getRequirementTypes() {
        return microservice.getRequirementTypes();
    }

    public List<RequirementCode> getRequirementCodes() {
        return microservice.getRequirementCodes();
    }

    public List<ERequirementPriority> getRequirementPriorities() {
        return Arrays.asList(ERequirementPriority.values());
    }

    public List<TagRef> getRealPropertyTags() {
        return tagService.getTagRefsForBusinessArea(EBusinessArea.REAL_PROPERTY_REQUIREMENTS);
    }

    public List<String> getRequirementCriticalities() {
        List<String> criticalities = new ArrayList<>();
        for (ERequirementCriticality criticality : ERequirementCriticality.values()) {
            criticalities.add(criticality.displayText);
        }
        return criticalities;
    }

    public List<String> getRequirementHazardSeverities() {
        List<String> hazardSeverities = new ArrayList<>();
        for (ERequirementHazardSeverity hazardSeverity : ERequirementHazardSeverity.values()) {
            hazardSeverities.add(hazardSeverity.displayText);
        }
        return hazardSeverities;
    }

    public List<ERequirementProbability> getRequirementProbabilities() {
        return Arrays.asList(ERequirementProbability.values());
    }

    public List<RequirementWorkMethod> getRequirementWorkMethods() {
        return microservice.getRequirementWorkMethods();
    }

    public List<RequirementCategory> getRequirementCategories() {
        return microservice.getRequirementCategories();
    }

    public List<String> getRequirementClasses() {
        List<String> requirementClasses = new ArrayList<>();
        for (ERequirementClass requirementClass : ERequirementClass.values()) {
            requirementClasses.add(requirementClass.displayText);
        }
        return requirementClasses;
    }

    public List<String> getRequirementSources() {
        List<String> requirementSources = new ArrayList<>();
        for (ERequirementSource requirementSource : ERequirementSource.values()) {
            requirementSources.add(requirementSource.getCode());
        }
        return requirementSources;
    }

    public List<String> getRequirementEstimateSources() {
        List<String> estimateSources = new ArrayList<>();
        for (ERequirementEstimateSourceType estimateSource : ERequirementEstimateSourceType.values()) {
            estimateSources.add(estimateSource.displayText);
        }
        return estimateSources;
    }

    public List<RequirementExecutionMethod> getRequirementExecutionMethods() {
        return microservice.getRequirementExecutionMethods();
    }

    public List<RequirementTypeRef> getRequirementTypeRefs() {
        List<RequirementType> requirementTypes = getRequirementTypes();
        List<RequirementTypeRef> requirementTypeRefs = new ArrayList<>();
        for (RequirementType requirementType : requirementTypes) {
            requirementTypeRefs.add((RequirementTypeRef) requirementType.getRef());
        }
        return requirementTypeRefs;
    }

    public List<RequirementCodeRef> getRequirementCodeRefs() {
        List<RequirementCode> requirementCodes = getRequirementCodes();
        List<RequirementCodeRef> requirementCodeRefs = new ArrayList<>();
        for (RequirementCode requirementCode : requirementCodes) {
            requirementCodeRefs.add((RequirementCodeRef) requirementCode.getRef());
        }
        return requirementCodeRefs;
    }

    public List<RequirementWorkMethodRef> getRequirementWorkMethodRefs() {
        List<RequirementWorkMethod> requirementWorkMethods = getRequirementWorkMethods();
        List<RequirementWorkMethodRef> requirementWorkMethodRefs = new ArrayList<>();
        for (RequirementWorkMethod requirementWorkMethod : requirementWorkMethods) {
            requirementWorkMethodRefs.add((RequirementWorkMethodRef) requirementWorkMethod.getRef());
        }
        return requirementWorkMethodRefs;
    }

    public List<RequirementCategoryRef> getRequirementCategoryRefs() {
        List<RequirementCategory> requirementCategories = getRequirementCategories();
        List<RequirementCategoryRef> requirementCategoryRefs = new ArrayList<>();
        for (RequirementCategory requirementCategory : requirementCategories) {
            requirementCategoryRefs.add((RequirementCategoryRef) requirementCategory.getRef());
        }
        return requirementCategoryRefs;
    }

    public List<RequirementExecutionMethodRef> getRequirementExecutionMethodRefs() {
        List<RequirementExecutionMethod> requirementExecutionMethods = getRequirementExecutionMethods();
        List<RequirementExecutionMethodRef> requirementExecutionMethodRefs = new ArrayList<>();
        for (RequirementExecutionMethod requirementExecutionMethod : requirementExecutionMethods) {
            requirementExecutionMethodRefs.add((RequirementExecutionMethodRef) requirementExecutionMethod.getRef());
        }
        return requirementExecutionMethodRefs;
    }

    public List<String> getAllOverheadType() {
        List<String> overheadTypes = new ArrayList<>();
        for (ERequirementOverheadType overheadType : ERequirementOverheadType.values()) {
            overheadTypes.add(overheadType.displayText);
        }
        return overheadTypes;
    }

    public List<String> getRequirementProgramTypes() {
        List<String> programTypes = new ArrayList<>();
        for (ERequirementProgramType programType : ERequirementProgramType.values()) {
            programTypes.add(programType.displayText);
        }
        return programTypes;
    }

    public List<String> getRequirementProgramDesignStatus() {
        List<String> designStatus = new ArrayList<>();
        for (ERequirementProgramDesignStatus design : ERequirementProgramDesignStatus.values()) {
            designStatus.add(design.displayText);
        }
        return designStatus;
    }

    public RequirementCategory createRequirementCategory(RequirementCategory requirementCategory) {
        RequirementCategory foundRequirementCategory = microservice.getRequirementCategoryByCode(requirementCategory.code);
        if (foundRequirementCategory == null) {
            requirementCategory.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createRequirementCategory(requirementCategory);
        } else {
            throw new ApplicationException("Requirement Category already exists");
        }
    }

    public RequirementCategory updateRequirementCategory(RequirementCategory requirementCategory) {
        RequirementCategory foundRequirementCategory = microservice.getRequirementCategoryById(requirementCategory.getId());
        if (foundRequirementCategory == null) {
            throw new ApplicationException("RequirementCategory does not exist");
        } else {
            return microservice.updateRequirementCategory(requirementCategory);
        }
    }

    public boolean deleteRequirementCategory(String requirementCategoryId) {
        RequirementCategory foundRequirementCategory = microservice.getRequirementCategoryById(requirementCategoryId);
        if (foundRequirementCategory == null) {
            throw new ApplicationException("RequirementCategory does not exist");
        } else {
            return microservice.deleteRequirementCategory(requirementCategoryId);
        }
    }

    public RequirementCode updateRequirementCode(RequirementCode requirementCode) {
        RequirementCode foundRequirementCode = microservice.getRequirementCodeById(requirementCode.getId());
        if (foundRequirementCode == null) {
            throw new ApplicationException("Requirement Code does not exist");
        } else {
            return microservice.updateRequirementCode(requirementCode);
        }
    }

    public RequirementCode createRequirementCode(RequirementCode requirementCode) {
        RequirementCode foundRequirementCode = microservice.getRequirementCodeByCode(requirementCode.code);
        if (foundRequirementCode == null) {
            requirementCode.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createRequirementCode(requirementCode);
        } else {
            throw new ApplicationException("Requirement Code already exists");
        }
    }

    public boolean deleteRequirementCode(String id) {
        RequirementCode foundRequirementCode = microservice.getRequirementCodeById(id);
        if (foundRequirementCode == null) {
            throw new ApplicationException("Requirement Code does not exist");
        } else {
            return microservice.deleteRequirementCode(id);
        }
    }

    public RequirementExecutionMethod updateRequirementExecutionMethod(RequirementExecutionMethod requirementExecutionMethod) {
        RequirementExecutionMethod foundRequirementExecutionMethod = microservice.getRequirementExecutionMethodById(requirementExecutionMethod.getId());
        if (foundRequirementExecutionMethod == null) {
            throw new ApplicationException("Requirement Execution Method does not exist");
        } else {
            return microservice.updateRequirementExecutionMethod(requirementExecutionMethod);
        }
    }

    public RequirementExecutionMethod createRequirementExecutionMethod(RequirementExecutionMethod requirementExecutionMethod) {
        RequirementExecutionMethod foundRequirementExecutionMethod = microservice.getRequirementExecutionMethodByCode(requirementExecutionMethod.code);
        if (foundRequirementExecutionMethod == null) {
            requirementExecutionMethod.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createRequirementExecutionMethod(requirementExecutionMethod);
        } else {
            throw new ApplicationException("Requirement Execution Method already exists");
        }
    }

    public boolean deleteRequirementExecutionMethod(String id) {
        RequirementExecutionMethod foundRequirementExecutionMethod = microservice.getRequirementExecutionMethodById(id);
        if (foundRequirementExecutionMethod == null) {
            throw new ApplicationException("Requirement Execution Method does not exist");
        } else {
            return microservice.deleteRequirementExecutionMethod(id);
        }
    }

    public RequirementWorkMethod updateRequirementWorkMethod(RequirementWorkMethod requirementWorkMethod) {
        RequirementWorkMethod foundRequirementWorkMethod = microservice.getRequirementWorkMethodById(requirementWorkMethod.getId());
        if (foundRequirementWorkMethod == null) {
            throw new ApplicationException("Requirement Work Method does not exist");
        } else {
            return microservice.updateRequirementWorkMethod(requirementWorkMethod);
        }
    }

    public RequirementWorkMethod createRequirementWorkMethod(RequirementWorkMethod requirementWorkMethod) {
        RequirementWorkMethod foundRequirementWorkMethod = microservice.getRequirementWorkMethodByCode(requirementWorkMethod.code);
        if (foundRequirementWorkMethod == null) {
            requirementWorkMethod.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createRequirementWorkMethod(requirementWorkMethod);
        } else {
            throw new ApplicationException("Requirement Work Method already exists");
        }
    }

    public boolean deleteRequirementWorkMethod(String id) {
        RequirementWorkMethod foundRequirementWorkMethod = microservice.getRequirementWorkMethodById(id);
        if (foundRequirementWorkMethod == null) {
            throw new ApplicationException("Requirement Work Method does not exist");
        } else {
            return microservice.deleteRequirementWorkMethod(id);
        }
    }

    public RequirementType updateRequirementType(RequirementType requirementType) {
        RequirementType foundRequirementType = microservice.getRequirementTypeById(requirementType.getId());
        if (foundRequirementType == null) {
            throw new ApplicationException("Requirement Type does not exist");
        } else {
            return microservice.updateRequirementType(requirementType);
        }
    }

    public RequirementType createRequirementType(RequirementType requirementType) {
        RequirementType foundRequirementType = microservice.getRequirementTypeByCode(requirementType.code);
        if (foundRequirementType == null) {
            requirementType.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createRequirementType(requirementType);
        } else {
            throw new ApplicationException("Requirement Type already exists");
        }
    }

    public boolean deleteRequirementType(String id) {
        RequirementType foundRequirementType = microservice.getRequirementTypeById(id);
        if (foundRequirementType == null) {
            throw new ApplicationException("Requirement Type does not exist");
        } else {
            return microservice.deleteRequirementType(id);
        }
    }

    public RequirementFundingSource updateRequirementFundingSource(RequirementFundingSource requirementFundingSource) {
        RequirementFundingSource foundRequirementFundingSource = microservice.getRequirementFundingSourceByCode(requirementFundingSource.getId());
        if (foundRequirementFundingSource == null) {
            throw new ApplicationException("Requirement Funding Source does not exist");
        } else {
            return microservice.updateRequirementFundingSource(requirementFundingSource);
        }
    }

    public RequirementFundingSource createRequirementFundingSource(RequirementFundingSource requirementFundingSource) {
        RequirementFundingSource foundRequirementFundingSource = microservice.getRequirementFundingSourceByCode(requirementFundingSource.code);
        if (foundRequirementFundingSource == null) {
            return microservice.createRequirementFundingSource(requirementFundingSource);
        } else {
            throw new ApplicationException("Requirement Funding Source already exists");
        }
    }

    public boolean deleteRequirementFundingSource(String id) {
        RequirementFundingSource foundRequirementFundingSource = microservice.getRequirementFundingSourceById(id);
        if (foundRequirementFundingSource == null) {
            throw new ApplicationException("Requirement Funding Source does not exist");
        } else {
            return microservice.deleteRequirementFundingSource(id);
        }
    }

    public List<RequirementFundingSource> getRequirementFundingSources() {
        return microservice.getRequirementFundingSources();
    }

    public List<RequirementFundingSourceRef> getRequirementFundingSourceRefs() {
        List<RequirementFundingSource> requirementFundingSources = getRequirementFundingSources();
        List<RequirementFundingSourceRef> requirementFundingSourceRefs = new ArrayList<>();
        for (RequirementFundingSource requirementFundingSource : requirementFundingSources) {
            requirementFundingSourceRefs.add((RequirementFundingSourceRef) requirementFundingSource.getRef());
        }
        return requirementFundingSourceRefs;
    }

    public List<FacilitySystemRef> getFacilitySystemRefs() {
        List<FacilitySystem> facilitySystems = assetMaintenanceProcedureService.getAllFacilitySystems();
        List<FacilitySystemRef> facilitySystemRefs = new ArrayList<>();
        for (FacilitySystem facilitySystem : facilitySystems) {
            facilitySystemRefs.add(facilitySystem.getRef());
        }
        return facilitySystemRefs;
    }

    public List<FacilitySubsystemRef> getFacilitySubsystemForFacilitySystem(String facilitySystemCode) {
        List<FacilitySubsystem> facilitySubsystems = assetClassificationService.getFacilitySubsystemForFacilitySystem(facilitySystemCode);
        List<FacilitySubsystemRef> facilitySubsystemRefs = new ArrayList<>();
        for (FacilitySubsystem facilitySubsystem : facilitySubsystems) {
            facilitySubsystemRefs.add(facilitySubsystem.getRef());
        }
        return facilitySubsystemRefs;
    }
}
