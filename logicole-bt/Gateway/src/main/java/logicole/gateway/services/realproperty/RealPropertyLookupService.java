package logicole.gateway.services.realproperty;

import logicole.apis.realproperty.IRealPropertyLookupMicroserviceApi;
import logicole.common.datamodels.realproperty.address.AddressStreetPostDirection;
import logicole.common.datamodels.realproperty.address.AddressStreetType;
import logicole.common.datamodels.realproperty.address.AddressType;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimant;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimantRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.*;
import logicole.common.datamodels.realproperty.lookupdata.installation.*;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class RealPropertyLookupService extends BaseGatewayService<IRealPropertyLookupMicroserviceApi> {
    public RealPropertyLookupService() {
        super("RealProperty");
    }

    public List<EpaRegion> getEpaRegionCodes() {
        return microservice.getEpaRegionCodes();
    }

    public List<GsaRegion> getGsaRegionCodes() {
        return microservice.getGsaRegionCodes();
    }

    public List<CommandClaimant> getCommandClaimantCodes() {
        return microservice.getCommandClaimantCodes();
    }

    public List<MetroStatisticalArea> getMetroStatisticalAreas() {
        return microservice.getMetroStatisticalAreas();
    }

    public List<ReportingComponent> getReportingComponents() {
        return microservice.getReportingComponents();
    }

    public List<InstallationOperationalStatus> getInstallationOperationalStatusCodes() {
        return microservice.getInstallationOperationalStatusCodes();
    }

    public List<SiteOperationalStatus> getSiteOperationalStatusCodes() {
        return microservice.getSiteOperationalStatusCodes();
    }

    public List<FacCode> getFacCodes() {
        return microservice.getFacCodes();
    }

    public List<CategoryCode> getCategoryCodes() {
        return microservice.getCategoryCodes();
    }

    public CategoryCode getCategoryCodeById(String categoryCodeId) {
        return microservice.getCategoryCodeById(categoryCodeId);
    }

    public List<CategoryCode> getCategoryCodesByIds(List<String> categoryCodeIds) {
        return microservice.getCategoryCodesByIds(categoryCodeIds);
    }

    public List<MainAccountCode> getMainAccountCodes() {
        return microservice.getMainAccountCodes();
    }

    public List<OrganizationCode> getOrganizationCodes() {
        return microservice.getOrganizationCodes();
    }

    public List<PermitType> getPermitTypes() {
        return microservice.getPermitTypes();
    }

    public List<AdaCompliance> getAdaComplianceCodes() {
        return microservice.getAdaComplianceCodes();
    }

    public List<AddressStreetPostDirection> getAddressStreetPostDirectionCodes() {
        return microservice.getAddressStreetPostDirectionCodes();
    }

    public List<AddressStreetType> getAddressStreetTypeCodes() {
        return microservice.getAddressStreetTypeCodes();
    }

    public List<AddressType> getAddressTypeCodes() {
        return microservice.getAddressTypeCodes();
    }

    public List<ConstructionMaterial> getConstructionMaterialCodes() {
        return microservice.getConstructionMaterialCodes();
    }

    public List<FunctionalCapability> getFunctionalCapabilityCodes() {
        return microservice.getFunctionalCapabilityCodes();
    }

    public List<HistoricStatus> getHistoricStatusCodes() {
        return microservice.getHistoricStatusCodes();
    }

    public List<ReimbursableAgreementSupport> getReimbursableAgreementSupportCodes() {
        return microservice.getReimbursableAgreementSupportCodes();
    }

    public List<RpaInterestType> getRpaInterestTypeCodes() {
        return microservice.getRpaInterestTypeCodes();
    }

    public List<RpaOperationalStatus> getRpaOperationalStatusCodes() {
        return microservice.getRpaOperationalStatusCodes();
    }

    public List<RpaSustainability> getRpaSustainabilityCodes() {
        return microservice.getRpaSustainabilityCodes();
    }

    public List<RpaType> getRpaTypeCodes() {
        return microservice.getRpaTypeCodes();
    }

    public InstallationOperationalStatus updateInstallationOperationalStatus(InstallationOperationalStatus status) {
        return microservice.updateInstallationOperationalStatus(status);
    }

    public List<CommandClaimantRef> getCommandClaimantRefs() {
        List<CommandClaimant> commandClaimantCodes = microservice.getCommandClaimantCodes();
        List<CommandClaimantRef> commandClaimantRefs = new ArrayList<>();
        for (CommandClaimant commandClaimant : commandClaimantCodes) {
            commandClaimantRefs.add((CommandClaimantRef) commandClaimant.getRef());
        }
        return commandClaimantRefs;
    }

    public List<MainAccountCodeRef> getMainAccountCodeRefs() {
        List<MainAccountCode> mainAccountCodes = microservice.getMainAccountCodes();
        List<MainAccountCodeRef> mainAccountCodeRefs = new ArrayList<>();
        for (MainAccountCode mainAccountCode : mainAccountCodes) {
            mainAccountCodeRefs.add((MainAccountCodeRef) mainAccountCode.getRef());
        }
        return mainAccountCodeRefs;
    }

    public List<OrganizationCodeRef> getOrganizationCodeRefs() {
        List<OrganizationCode> organizationCodes = microservice.getOrganizationCodes();
        List<OrganizationCodeRef> organizationCodeRefs = new ArrayList<>();
        for (OrganizationCode organizationCode : organizationCodes) {
            organizationCodeRefs.add((OrganizationCodeRef) organizationCode.getRef());
        }
        return organizationCodeRefs;
    }

    public List<AdaComplianceRef> getAdaComplianceRefs() {
        List<AdaCompliance> adaComplianceCodes = getAdaComplianceCodes();
        List<AdaComplianceRef> adaComplianceRefs = new ArrayList<>();
        for (AdaCompliance adaCompliance : adaComplianceCodes) {
            adaComplianceRefs.add((AdaComplianceRef) adaCompliance.getRef());
        }
        return adaComplianceRefs;
    }

    public List<ConstructionMaterialRef> getConstructionMaterialRefs() {
        List<ConstructionMaterial> constructionMaterials = getConstructionMaterialCodes();
        List<ConstructionMaterialRef> constructionMaterialRefs = new ArrayList<>();
        for (ConstructionMaterial constructionMaterial : constructionMaterials) {
            constructionMaterialRefs.add((ConstructionMaterialRef) constructionMaterial.getRef());
        }
        return constructionMaterialRefs;
    }

    public List<FunctionalCapabilityRef> getFunctionalCapabilityRefs() {
        List<FunctionalCapability> functionalCapabilities = getFunctionalCapabilityCodes();
        List<FunctionalCapabilityRef> functionalCapabilityRefs = new ArrayList<>();
        for (FunctionalCapability functionalCapability : functionalCapabilities) {
            functionalCapabilityRefs.add((FunctionalCapabilityRef) functionalCapability.getRef());
        }
        return functionalCapabilityRefs;
    }

    public List<HistoricStatusRef> getHistoricStatusRefs() {
        List<HistoricStatus> historicStatuses = getHistoricStatusCodes();
        List<HistoricStatusRef> historicStatusRefs = new ArrayList<>();
        for (HistoricStatus historicStatus : historicStatuses) {
            historicStatusRefs.add((HistoricStatusRef) historicStatus.getRef());
        }
        return historicStatusRefs;
    }

    public List<ReimbursableAgreementSupportRef> getReimbursableAgreementSupportCodeRefs() {
        List<ReimbursableAgreementSupport> reimbursableAgreementSupportCodes = microservice.getReimbursableAgreementSupportCodes();
        List<ReimbursableAgreementSupportRef> reimbursableAgreementSupportRefs = new ArrayList<>();
        for (ReimbursableAgreementSupport reimbursableAgreementSupportCode : reimbursableAgreementSupportCodes) {
            reimbursableAgreementSupportRefs.add((ReimbursableAgreementSupportRef) reimbursableAgreementSupportCode.getRef());
        }
        return reimbursableAgreementSupportRefs;
    }

    public List<RpaInterestTypeRef> getRpaInterestTypeRefs() {
        List<RpaInterestType> rpaInterestTypes = getRpaInterestTypeCodes();
        List<RpaInterestTypeRef> rpaInterestTypeRefs = new ArrayList<>();
        for (RpaInterestType rpaInterestType : rpaInterestTypes) {
            rpaInterestTypeRefs.add((RpaInterestTypeRef) rpaInterestType.getRef());
        }
        return rpaInterestTypeRefs;
    }

    public List<RpaOperationalStatusRef> getRpaOperationalStatusRefs() {
        List<RpaOperationalStatus> rpaOperationalStatuses = getRpaOperationalStatusCodes();
        List<RpaOperationalStatusRef> rpaOperationalStatusRefs = new ArrayList<>();
        for (RpaOperationalStatus rpaOperationalStatus : rpaOperationalStatuses) {
            rpaOperationalStatusRefs.add((RpaOperationalStatusRef) rpaOperationalStatus.getRef());
        }
        return rpaOperationalStatusRefs;
    }

    public List<RpaSustainabilityRef> getRpaSustainabilityRefs() {
        List<RpaSustainability> rpaSustainabilities = getRpaSustainabilityCodes();
        List<RpaSustainabilityRef> rpaSustainabilityRefs = new ArrayList<>();
        for (RpaSustainability rpaSustainability : rpaSustainabilities) {
            rpaSustainabilityRefs.add((RpaSustainabilityRef) rpaSustainability.getRef());
        }
        return rpaSustainabilityRefs;
    }

    public List<RpaTypeRef> getRpaTypeCodeRefs() {
        List<RpaType> rpaTypes = getRpaTypeCodes();
        List<RpaTypeRef> rpaTypeRefs = new ArrayList<>();
        for (RpaType rpaType : rpaTypes) {
            rpaTypeRefs.add((RpaTypeRef) rpaType.getRef());
        }
        return rpaTypeRefs;
    }

    // DHA-Service Managed Tables

    public List<ConditionCode> getConditionCodes() {
        return microservice.getConditionCodes();
    }

    public List<ConstructionType> getConstructionTypes() {
        return microservice.getConstructionTypes();
    }

    public List<MeasurementUnits> getMeasurementUnits() {
        return microservice.getMeasurementUnits();
    }

    public List<NfpaConstructionType> getNfpaConstructionTypes() {
        return microservice.getNfpaConstructionTypes();
    }

    public List<OccupancyType> getOccupancyTypes() {
        return microservice.getOccupancyTypes();
    }

    public List<RecordType> getRecordTypes() {
        return microservice.getRecordTypes();
    }

    public List<FacilityType> getFacilityTypes() {
        return microservice.getFacilityTypes();
    }

    public List<MeasurementType> getMeasurementTypes() {
        return microservice.getMeasurementTypes();
    }

    public List<AssetReviewType> getAllAssetReviewType() {
        return microservice.getAllAssetReviewType();
    }

    public List<ConditionCodeRef> getConditionCodeRefs() {
        List<ConditionCode> conditionCodes = getConditionCodes();
        List<ConditionCodeRef> conditionCodeRefs = new ArrayList<>();
        for (ConditionCode conditionCode : conditionCodes) {
            conditionCodeRefs.add((ConditionCodeRef) conditionCode.getRef());
        }
        return conditionCodeRefs;
    }

    public List<ConstructionTypeRef> getConstructionTypeRefs() {
        List<ConstructionType> constructionTypes = getConstructionTypes();
        List<ConstructionTypeRef> constructionTypeRefs = new ArrayList<>();
        for (ConstructionType constructionType : constructionTypes) {
            constructionTypeRefs.add((ConstructionTypeRef) constructionType.getRef());
        }
        return constructionTypeRefs;
    }

    public List<NfpaConstructionTypeRef> getNfpaConstructionTypeRefs() {
        List<NfpaConstructionType> nfpaConstructionTypes = getNfpaConstructionTypes();
        List<NfpaConstructionTypeRef> nfpaConstructionTypeRefs = new ArrayList<>();
        for (NfpaConstructionType nfpaConstructionType : nfpaConstructionTypes) {
            nfpaConstructionTypeRefs.add((NfpaConstructionTypeRef) nfpaConstructionType.getRef());
        }
        return nfpaConstructionTypeRefs;
    }

    public List<OccupancyTypeRef> getOccupancyTypeRefs() {
        List<OccupancyType> occupancyTypes = getOccupancyTypes();
        List<OccupancyTypeRef> occupancyTypeRefs = new ArrayList<>();
        for (OccupancyType occupancyType : occupancyTypes) {
            occupancyTypeRefs.add((OccupancyTypeRef) occupancyType.getRef());

        }
        return occupancyTypeRefs;
    }

    public List<RecordTypeRef> getRecordTypeRefs() {
        List<RecordType> recordTypes = getRecordTypes();
        List<RecordTypeRef> recordTypeRefs = new ArrayList<>();
        for (RecordType recordType : recordTypes) {
            recordTypeRefs.add((RecordTypeRef) recordType.getRef());
        }
        return recordTypeRefs;
    }

    public List<FacilityTypeRef> getFacilityTypeRefs() {
        List<FacilityType> facilityTypes = getFacilityTypes();
        List<FacilityTypeRef> facilityTypeRefs = new ArrayList<>();
        for (FacilityType facilityType : facilityTypes) {
            facilityTypeRefs.add((FacilityTypeRef) facilityType.getRef());
        }
        return facilityTypeRefs;
    }

    public List<MeasurementTypeRef> getMeasurementTypeRefs() {
        List<MeasurementType> measurementTypes = getMeasurementTypes();
        List<MeasurementTypeRef> measurementTypeRefs = new ArrayList<>();
        for (MeasurementType measurementType : measurementTypes) {
            measurementTypeRefs.add((MeasurementTypeRef) measurementType.getRef());
        }
        return measurementTypeRefs;
    }

    public AssetReviewType updateAssetReviewType(AssetReviewType assetReviewType) {
        AssetReviewType foundAssetReviewType = microservice.getAssetReviewTypeById(assetReviewType.getId());
        if (foundAssetReviewType == null) {
            throw new ApplicationException("Asset Review Type does not exist");
        } else {
            if (!foundAssetReviewType.code.equalsIgnoreCase(assetReviewType.code) && microservice.getAssetReviewTypeByCode(assetReviewType.code) != null) {
                throw new ApplicationException("Asset Review Type already exists");
            }
            foundAssetReviewType.code = assetReviewType.code;
            foundAssetReviewType.definition = assetReviewType.definition;
            foundAssetReviewType.title = assetReviewType.title;
            return microservice.updateAssetReviewType(foundAssetReviewType);
        }
    }

    public AssetReviewType createAssetReviewType(AssetReviewType assetReviewType) {
        AssetReviewType foundAssetReviewType = microservice.getAssetReviewTypeByCode(assetReviewType.code);
        if (foundAssetReviewType == null) {
            return microservice.createAssetReviewType(assetReviewType);
        } else {
            throw new ApplicationException("Asset Review Type already exists");
        }
    }

    public boolean deleteAssetReviewType(String assetReviewTypeId) {
        AssetReviewType foundAssetReviewType = microservice.getAssetReviewTypeById(assetReviewTypeId);
        if (foundAssetReviewType == null) {
            throw new ApplicationException("Asset Review Type does not exist");
        } else {
            return microservice.deleteAssetReviewType(assetReviewTypeId);
        }
    }

    public CategoryCode updateCategoryCode(CategoryCode categoryCode) {
        CategoryCode foundCategoryCode = microservice.getCategoryCodeById(categoryCode.getId());
        if (foundCategoryCode == null) {
            throw new ApplicationException("Category Code does not exist");
        } else {
            if (!foundCategoryCode.code.equalsIgnoreCase(categoryCode.code) || !foundCategoryCode.serviceAgencyCode.equalsIgnoreCase(categoryCode.serviceAgencyCode)) {
                CategoryCode foundCategoryCodeByCode = microservice.getCategoryCodeByCodeAndAgency(categoryCode.code, categoryCode.serviceAgencyCode);
                if (foundCategoryCodeByCode != null) {
                    throw new ApplicationException("Category Code already exists");
                }
            }
            foundCategoryCode.code = categoryCode.code;
            foundCategoryCode.serviceAgencyCode = categoryCode.serviceAgencyCode;
            foundCategoryCode.primaryUomCode = categoryCode.primaryUomCode;
            foundCategoryCode.uom1Code = categoryCode.uom1Code;
            foundCategoryCode.uom2Code = categoryCode.uom2Code;
            foundCategoryCode.uom3Code = categoryCode.uom3Code;
            foundCategoryCode.name = categoryCode.name;
            foundCategoryCode.isRetired = categoryCode.isRetired;
            if (categoryCode.facCodeRef != null) {
                FacCode facCode = microservice.getFacCodeByCode(categoryCode.facCodeRef.code);
                foundCategoryCode.facCodeRef = (FacCodeRef)facCode.getRef();
            }
            return microservice.updateCategoryCode(foundCategoryCode);
        }
    }

    public CategoryCode createCategoryCode(CategoryCode categoryCode) {
        CategoryCode foundCategoryCode = microservice.getCategoryCodeByCodeAndAgency(categoryCode.code, categoryCode.serviceAgencyCode);
        if (foundCategoryCode == null) {
            return microservice.createCategoryCode(categoryCode);
        } else {
            throw new ApplicationException("Category Code already exists");
        }
    }

    public boolean deleteCategoryCode(String categoryCodeId) {
        CategoryCode foundCategoryCode = microservice.getCategoryCodeById(categoryCodeId);
        if (foundCategoryCode == null) {
            throw new ApplicationException("Category Code does not exist");
        } else {
            return microservice.deleteCategoryCode(categoryCodeId);
        }
    }

    public CommandClaimant updateCommandClaimant(CommandClaimant commandClaimant) {
        CommandClaimant foundCommandClaimant = microservice.getCommandClaimantById(commandClaimant.getId());
        if (foundCommandClaimant == null) {
            throw new ApplicationException("Command Claimant does not exist");
        } else {
            if (!foundCommandClaimant.code.equalsIgnoreCase(commandClaimant.code) && microservice.getCommandClaimantByCode(commandClaimant.code) != null) {
                throw new ApplicationException("Command Claimant already exists");
            }
            foundCommandClaimant.code = commandClaimant.code;
            foundCommandClaimant.description = commandClaimant.description;
            foundCommandClaimant.reportingComponentCode = commandClaimant.reportingComponentCode;
            foundCommandClaimant.service = commandClaimant.service;
            return microservice.updateCommandClaimant(foundCommandClaimant);
        }
    }

    public CommandClaimant createCommandClaimant(CommandClaimant commandClaimant) {
        CommandClaimant foundCommandClaimant = microservice.getCommandClaimantByCode(commandClaimant.code);
        if (foundCommandClaimant == null) {
            return microservice.createCommandClaimant(commandClaimant);
        } else {
            throw new ApplicationException("Command Claimant already exists");
        }
    }

    public CategoryCode getCategoryCodeByCode(String categoryCode, String categoryCodeServiceAgency) {
        return microservice.getCategoryCodeByCode(categoryCode, categoryCodeServiceAgency);
    }
    public boolean deleteCommandClaimant(String commandClaimantId) {
        CommandClaimant foundCommandClaimant = microservice.getCommandClaimantById(commandClaimantId);
        if (foundCommandClaimant == null) {
            throw new ApplicationException("Command Claimant does not exist");
        } else {
            return microservice.deleteCommandClaimant(commandClaimantId);
        }
    }

    public ConstructionMaterial updateConstructionMaterialCode(ConstructionMaterial constructionMaterial) {
        ConstructionMaterial foundConstructionMaterial = microservice.getConstructionMaterialById(constructionMaterial.getId());
        if (foundConstructionMaterial == null) {
            throw new ApplicationException("Construction Material does not exist");
        } else {
            if (!foundConstructionMaterial.code.equalsIgnoreCase(constructionMaterial.code) && microservice.getConstructionMaterialByCode(constructionMaterial.code) != null) {
                throw new ApplicationException("Construction Material already exists");
            }
            foundConstructionMaterial.code = constructionMaterial.code;
            foundConstructionMaterial.description = constructionMaterial.description;
            foundConstructionMaterial.title = constructionMaterial.title;
            return microservice.updateConstructionMaterialCode(foundConstructionMaterial);
        }
    }

    public ConstructionMaterial createConstructionMaterialCode(ConstructionMaterial constructionMaterial) {
        ConstructionMaterial foundConstructionMaterial = microservice.getConstructionMaterialByCode(constructionMaterial.code);
        if (foundConstructionMaterial == null) {
            return microservice.createConstructionMaterialCode(constructionMaterial);
        } else {
            throw new ApplicationException("Construction Material already exists");
        }
    }

    public boolean deleteConstructionMaterialCode(String constructionMaterialId) {
        ConstructionMaterial foundConstructionMaterial = microservice.getConstructionMaterialById(constructionMaterialId);
        if (foundConstructionMaterial == null) {
            throw new ApplicationException("Construction Material does not exist");
        } else {
            return microservice.deleteConstructionMaterialCode(constructionMaterialId);
        }
    }

    public FacCode updateFacCode(FacCode facCode) {
        FacCode foundFacCode = microservice.getFacCodeById(facCode.getId());
        if (foundFacCode == null) {
            throw new ApplicationException("FAC Code does not exist");
        } else {
            if (!foundFacCode.code.equalsIgnoreCase(facCode.code) && microservice.getFacCodeByCode(facCode.code) != null) {
                throw new ApplicationException("FAC Code already exists");
            }
            foundFacCode.code = facCode.code;
            foundFacCode.name = facCode.name;
            foundFacCode.isRetired = facCode.isRetired;
            return microservice.updateFacCode(foundFacCode);
        }
    }

    public FacCode createFacCode(FacCode facCode) {
        FacCode foundFacCode= microservice.getFacCodeByCode(facCode.code);
        if (foundFacCode == null) {
            return microservice.createFacCode(facCode);
        } else {
            throw new ApplicationException("FAC Code already exists");
        }
    }

    public boolean deleteFacCode(String facCodeId) {
        FacCode foundFacCode = microservice.getFacCodeById(facCodeId);
        if (foundFacCode == null) {
            throw new ApplicationException("FAC Code does not exist");
        } else {
            return microservice.deleteFacCode(facCodeId);
        }
    }

    public ReimbursableAgreementSupport updateReimbursableAgreementSupport(ReimbursableAgreementSupport reimbursableAgreementSupport) {
        ReimbursableAgreementSupport foundReimbursableAgreementSupport = microservice.getReimbursableAgreementSupportById(reimbursableAgreementSupport.getId());
        if (foundReimbursableAgreementSupport == null) {
            throw new ApplicationException("Reimbursable Agreement Support does not exist");
        } else {
            if (!foundReimbursableAgreementSupport.code.equalsIgnoreCase(reimbursableAgreementSupport.code) &&
                    microservice.getReimbursableAgreementSupportByCode(reimbursableAgreementSupport.code) != null) {
                throw new ApplicationException("Reimbursable Agreement Support already exists");
            }
            foundReimbursableAgreementSupport.code = reimbursableAgreementSupport.code;
            foundReimbursableAgreementSupport.description = reimbursableAgreementSupport.description;
            foundReimbursableAgreementSupport.supportPercentage = reimbursableAgreementSupport.supportPercentage;
            return microservice.updateReimbursableAgreementSupport(reimbursableAgreementSupport);
        }
    }

    public ReimbursableAgreementSupport createReimbursableAgreementSupport(ReimbursableAgreementSupport reimbursableAgreementSupport) {
        ReimbursableAgreementSupport foundReimbursableAgreementSupport= microservice.getReimbursableAgreementSupportByCode(reimbursableAgreementSupport.code);
        if (foundReimbursableAgreementSupport == null) {
            return microservice.createReimbursableAgreementSupport(reimbursableAgreementSupport);
        } else {
            throw new ApplicationException("Reimbursable Agreement Support already exists");
        }
    }

    public boolean deleteReimbursableAgreementSupport(String reimbursableAgreementSupportId) {
        ReimbursableAgreementSupport foundReimbursableAgreementSupport = microservice.getReimbursableAgreementSupportById(reimbursableAgreementSupportId);
        if (foundReimbursableAgreementSupport == null) {
            throw new ApplicationException("Reimbursable Agreement Support does not exist");
        } else {
            return microservice.deleteReimbursableAgreementSupport(reimbursableAgreementSupportId);
        }
    }

    public RpaInterestType updateRpaInterestType(RpaInterestType rpaInterestType) {
        RpaInterestType foundRpaInterestType = microservice.getRpaInterestTypeById(rpaInterestType.getId());
        if (foundRpaInterestType == null) {
            throw new ApplicationException("RPA Interest Type does not exist");
        } else {
            if (!foundRpaInterestType.code.equalsIgnoreCase(rpaInterestType.code) && microservice.getRpaInterestTypeByCode(rpaInterestType.code) != null) {
                throw new ApplicationException("RPA Interest Type already exists");
            }
            foundRpaInterestType.code = rpaInterestType.code;
            foundRpaInterestType.definition = rpaInterestType.definition;
            foundRpaInterestType.title = rpaInterestType.title;
            return microservice.updateRpaInterestType(rpaInterestType);
        }
    }

    public RpaInterestType createRpaInterestType(RpaInterestType rpaInterestType) {
        RpaInterestType foundRpaInterestType = microservice.getRpaInterestTypeByCode(rpaInterestType.code);
        if (foundRpaInterestType == null) {
            return microservice.createRpaInterestType(rpaInterestType);
        } else {
            throw new ApplicationException("RPA Interest Type already exists");
        }
    }

    public boolean deleteRpaInterestType(String rpaInterestTypeId) {
        RpaInterestType foundRpaInterestType = microservice.getRpaInterestTypeById(rpaInterestTypeId);
        if (foundRpaInterestType == null) {
            throw new ApplicationException("RPA Interest Type does not exist");
        } else {
            return microservice.deleteRpaInterestType(rpaInterestTypeId);
        }
    }

    public RpaOperationalStatus updateRpaOperationalStatus(RpaOperationalStatus rpaOperationalStatus) {
        RpaOperationalStatus foundRpaOperationalStatus = microservice.getRpaOperationalStatusById(rpaOperationalStatus.getId());
        if (foundRpaOperationalStatus == null) {
            throw new ApplicationException("RPA Operational Status does not exist");
        } else {
            if (!foundRpaOperationalStatus.code.equalsIgnoreCase(rpaOperationalStatus.code) && microservice.getRpaOperationalStatusByCode(rpaOperationalStatus.code) != null) {
                throw new ApplicationException("RPA Operational Status already exists");
            }
            foundRpaOperationalStatus.code = rpaOperationalStatus.code;
            foundRpaOperationalStatus.definition = rpaOperationalStatus.definition;
            foundRpaOperationalStatus.title = rpaOperationalStatus.title;
            return microservice.updateRpaOperationalStatus(rpaOperationalStatus);
        }
    }

    public RpaOperationalStatus createRpaOperationalStatus(RpaOperationalStatus rpaOperationalStatus) {
        RpaOperationalStatus foundRpaOperationalStatus= microservice.getRpaOperationalStatusByCode(rpaOperationalStatus.code);
        if (foundRpaOperationalStatus == null) {
            return microservice.createRpaOperationalStatus(rpaOperationalStatus);
        } else {
            throw new ApplicationException("RPA Operational Status already exists");
        }
    }

    public boolean deleteRpaOperationalStatus(String rpaOperationalStatusId) {
        RpaOperationalStatus foundRpaOperationalStatus = microservice.getRpaOperationalStatusById(rpaOperationalStatusId);
        if (foundRpaOperationalStatus == null) {
            throw new ApplicationException("RPA Operational Status does not exist");
        } else {
            return microservice.deleteRpaOperationalStatus(rpaOperationalStatusId);
        }
    }

    public RpaSustainability updateRpaSustainability(RpaSustainability rpaSustainability) {
        RpaSustainability foundRpaSustainability = microservice.getRpaSustainabilityById(rpaSustainability.getId());
        if (foundRpaSustainability == null) {
            throw new ApplicationException("RPA Sustainability does not exist");
        } else {
            if (!foundRpaSustainability.code.equalsIgnoreCase(rpaSustainability.code) && microservice.getRpaSustainabilityByCode(rpaSustainability.code) != null) {
                throw new ApplicationException("RPA Sustainability already exists");
            }
            foundRpaSustainability.code = rpaSustainability.code;
            foundRpaSustainability.definition = rpaSustainability.definition;
            foundRpaSustainability.title = rpaSustainability.title;
            return microservice.updateRpaSustainability(rpaSustainability);
        }
    }

    public RpaSustainability createRpaSustainability(RpaSustainability rpaSustainability) {
        RpaSustainability foundRpaSustainability= microservice.getRpaSustainabilityByCode(rpaSustainability.code);
        if (foundRpaSustainability == null) {
            return microservice.createRpaSustainability(rpaSustainability);
        } else {
            throw new ApplicationException("RPA Sustainability already exists");
        }
    }

    public boolean deleteRpaSustainability(String rpaSustainabilityId) {
        RpaSustainability foundRpaSustainability = microservice.getRpaSustainabilityById(rpaSustainabilityId);
        if (foundRpaSustainability == null) {
            throw new ApplicationException("RPA Sustainability does not exist");
        } else {
            return microservice.deleteRpaSustainability(rpaSustainabilityId);
        }
    }

    public RpaType updateRpaType(RpaType rpaType) {
        RpaType foundRpaType = microservice.getRpaTypeById(rpaType.getId());
        if (foundRpaType == null) {
            throw new ApplicationException("RPA Type does not exist");
        } else {
            if (!foundRpaType.code.equalsIgnoreCase(rpaType.code) && microservice.getRpaTypeByCode(rpaType.code) != null) {
                throw new ApplicationException("RPA Type already exists");
            }
            foundRpaType.code = rpaType.code;
            foundRpaType.title = rpaType.title;
            return microservice.updateRpaType(rpaType);
        }
    }

    public RpaType createRpaType(RpaType rpaType) {
        RpaType foundRpaType = microservice.getRpaTypeByCode(rpaType.code);
        if (foundRpaType == null) {
            return microservice.createRpaType(rpaType);
        } else {
            throw new ApplicationException("RPA Type already exists");
        }
    }

    public boolean deleteRpaType(String rpaTypeId) {
        RpaType foundRpaType = microservice.getRpaTypeById(rpaTypeId);
        if (foundRpaType == null) {
            throw new ApplicationException("RPA Type does not exist");
        } else {
            return microservice.deleteRpaType(rpaTypeId);
        }
    }

    public List<DmisId> getAllDmis() {
        return microservice.getAllDmis();
    }

    public DmisId getDmisById(String id) {
        return microservice.getDmisById(id);
    }

    public List<DmisIdRef> getDmisIdRefs() {
        List<DmisId> dmisIdList = microservice.getAllDmis();

        List<DmisIdRef> dmisIdRefs = new ArrayList<>();

        for (DmisId dmisId : dmisIdList) {
                dmisIdRefs.add((DmisIdRef) dmisId.getRef());
        }

        return dmisIdRefs;
    }

    public DmisId createDmis(DmisId dmisId) {
        DmisId foundDmisId = microservice.getDmisByDmisId(dmisId.dmisId);
        if (foundDmisId == null) {
            dmisId.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createDmis(dmisId);
        } else {
            throw new ApplicationException("DMIS ID already exists");
        }
    }

    public DmisId saveDmis(DmisId dmisId) {
        DmisId foundDmisId = microservice.getDmisById(dmisId.getId());

        if (foundDmisId == null) {
            throw new ApplicationException("DMIS ID does not exist");
        } else {
            foundDmisId = microservice.getDmisByDmisId(dmisId.dmisId);

            if (foundDmisId != null && !foundDmisId.getId().equals(dmisId.getId())){
                throw new ApplicationException("DMIS ID already exists");
            }

            return microservice.saveDmis(dmisId);
        }
    }

    public boolean deleteDmis(String id) {
        DmisId foundDmisId = microservice.getDmisById(id);
        if (foundDmisId == null) {
            throw new ApplicationException("Dmis ID does not exist");
        } else {
            return microservice.deleteDmis(id);
        }
    }

    public List<InstrumentType> getInstrumentTypes() {
        return microservice.getInstrumentTypes();
    }

    public List<InstrumentTypeRef> getInstrumentTypeRefs() {
        List<InstrumentType> instrumentTypes = microservice.getInstrumentTypes();
        List<InstrumentTypeRef> instrumentTypesRefs = new ArrayList<>();
        for (InstrumentType type : instrumentTypes) {
            instrumentTypesRefs.add((InstrumentTypeRef) type.getRef());
        }

        return instrumentTypesRefs;
    }

    public List<GrantAuthorityType> getGrantAuthorityTypeCodes() {
        return microservice.getGrantAuthorityTypeCodes();
    }

    public List<GrantAuthorityTypeRef> getGrantAuthorityTypeCodeRefs() {
        List<GrantAuthorityType> authorityTypes = microservice.getGrantAuthorityTypeCodes();
        List<GrantAuthorityTypeRef> authorityTypeRefs = new ArrayList<>();
        for (GrantAuthorityType type : authorityTypes) {
            authorityTypeRefs.add((GrantAuthorityTypeRef) type.getRef());
        }

        return authorityTypeRefs;
    }

    public List<GrantCapitalLeaseCriteria> getGrantCapitalLeaseCriteriaCodes() {
        return microservice.getGrantCapitalLeaseCriteriaCodes();
    }

    public List<GrantCapitalLeaseCriteriaRef> getGrantCapitalLeaseCriteriaCodeRefs() {
        List<GrantCapitalLeaseCriteria> capitalLeaseCriteria = microservice.getGrantCapitalLeaseCriteriaCodes();
        List<GrantCapitalLeaseCriteriaRef> capitalLeaseCriteriaRefs = new ArrayList<>();
        for (GrantCapitalLeaseCriteria type : capitalLeaseCriteria) {
            capitalLeaseCriteriaRefs.add((GrantCapitalLeaseCriteriaRef) type.getRef());
        }

        return capitalLeaseCriteriaRefs;
    }

    public List<GrantStatus> getGrantStatusCodes() {
        return microservice.getGrantStatusCodes();
    }

    public List<GrantStatusRef> getGrantStatusCodeRefs() {
        List<GrantStatus> statuses = microservice.getGrantStatusCodes();
        List<GrantStatusRef> statusRefs = new ArrayList<>();
        for (GrantStatus type : statuses) {
            statusRefs.add((GrantStatusRef) type.getRef());
        }

        return statusRefs;
    }

    public List<FacilityOrgFunction> getFacilityOrgFunctions() {
        return microservice.getFacilityOrgFunctions();
    }

    public List<FacilityOrgFunctionRef> getFacilityOrgFunctionRefs() {
        List<FacilityOrgFunction> statuses = microservice.getFacilityOrgFunctions();
        List<FacilityOrgFunctionRef> statusRefs = new ArrayList<>();
        for (FacilityOrgFunction type : statuses) {
            statusRefs.add((FacilityOrgFunctionRef) type.getRef());
        }

        return statusRefs;
    }

    public List<FacilityAttribute> getFacilityAttributes() {
        return microservice.getFacilityAttributes();
    }

    public List<FacilityAttributeRef> getFacilityAttributeRefs() {
        List<FacilityAttribute> facilityAttributeList = microservice.getFacilityAttributes();

        List<FacilityAttributeRef> facilityAttributeRefs = new ArrayList<>();

        for (FacilityAttribute facilityAttributeId : facilityAttributeList) {
            facilityAttributeRefs.add((FacilityAttributeRef) facilityAttributeId.getRef());
        }

        return facilityAttributeRefs;
    }

    public FacilityAttribute createFacilityAttribute(FacilityAttribute facilityAttribute) {
        FacilityAttribute foundAssetAttribute = microservice.getFacilityAttributeByCode(facilityAttribute.code);
        if (foundAssetAttribute == null) {
            facilityAttribute.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createFacilityAttribute(facilityAttribute);
        } else {
            throw new ApplicationException("Facility Attribute already exists");
        }
    }

    public FacilityAttribute saveFacilityAttribute(FacilityAttribute facilityAttribute) {
        FacilityAttribute foundFacilityAttribute = microservice.getFacilityAttributeById(facilityAttribute.getId());
        if (foundFacilityAttribute == null) {
            throw new ApplicationException("Facility Attribute does not exist");
        } else {
            return microservice.saveFacilityAttribute(facilityAttribute);
        }
    }

    public boolean deleteFacilityAttribute(String id) {
        FacilityAttribute foundFacilityAttribute = microservice.getFacilityAttributeById(id);
        if (foundFacilityAttribute == null) {
            throw new ApplicationException("Facility Attribute does not exist");
        } else {
            return microservice.deleteFacilityAttribute(id);
        }
    }

}
