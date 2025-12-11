package logicole.servers.realproperty.business;

import logicole.common.datamodels.DataUploadObject;
import logicole.common.datamodels.realproperty.RealPropertyConfig;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisId;
import logicole.common.datamodels.realproperty.rpim.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.realproperty.dao.RealPropertyConfigDao;
import logicole.servers.realproperty.dao.lookupdata.facility.DmisIdDao;
import logicole.servers.realproperty.dao.lookupdata.facility.RpimAssetReviewTypeDao;
import logicole.servers.realproperty.dao.rpim.*;
import org.bson.Document;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class AuthoritativeDataManager extends BaseManager {
    @Inject
    private RpimAssetDao rpimAssetDao;
    @Inject
    private RpimInstallationDao rpimInstallationDao;
    @Inject
    private RpimSiteDao rpimSiteDao;
    @Inject
    private RealPropertyConfigDao realPropertyConfigDao;

    // RPIM data
    @Inject
    private RpimEpaRegionDao rpimEpaRegionDao;
    @Inject
    private RpimGsaRegionDao rpimGsaRegionDao;
    @Inject
    private RpimCommandClaimantDao rpimCommandClaimantDao;
    @Inject
    private RpimMetroStatisticalAreaDao rpimMetroStatisticalAreaDao;
    @Inject
    private RpimReportingComponentDao rpimReportingComponentDao;
    @Inject
    private RpimInstallationOperationalStatusDao rpimInstallationOperationalStatusDao;
    @Inject
    private RpimSiteOperationalStatusDao rpimSiteOperationalStatusDao;
    @Inject
    private RpimUnitOfMeasureCodeDao rpimUnitOfMeasureCodeDao;
    @Inject
    private RpimOrganizationCodeDao rpimOrganizationCodeDao;
    @Inject
    private RpimGrantDao rpimGrantDao;


    // RPIR Facility Lookup Tables
    @Inject
    private RpimAcquisitionDao rpimAcquisitionDao;
    @Inject
    private RpimAllocationDao rpimAllocationDao;
    @Inject
    private RpimAssetReviewDao rpimAssetReviewDao;
    @Inject
    private RpimConfigurationDao rpimConfigurationDao;
    @Inject
    private RpimAdaComplianceDao rpimAdaComplianceDao;
    @Inject
    private RpimAddressStreetPostDirectionDao rpimAddressStreetPostDirectionDao;
    @Inject
    private RpimAddressStreetTypeDao rpimAddressStreetTypeDao;
    @Inject
    private RpimConstructionMaterialDao rpimConstructionMaterialDao;
    @Inject
    private RpimFacilityDao rpimFacilityDao;
    @Inject
    private RpimFunctionalCapabilityDao rpimFunctionalCapabilityDao;
    @Inject
    private RpimHistoricStatusDao rpimHistoricStatusDao;
    @Inject
    private RpimReimbursableAgreementSupportDao rpimReimbursableAgreementSupportDao;
    @Inject
    private RpimRpaInterestTypeDao rpimRpaInterestTypeDao;
    @Inject
    private RpimRpaOperationalStatusDao rpimRpaOperationalStatusDao;
    @Inject
    private RpimRpaSustainabilityDao rpimRpaSustainabilityDao;
    @Inject
    private RpimRpaTypeDao rpimRpaTypeDao;
    @Inject
    private RpimAssetReviewTypeDao rpimAssetReviewTypeDao;
    @Inject
    private DmisIdDao dmisIdDao;
    @Inject
    private JSONUtil jsonUtil;

    // Installation
    private static final String[] INSTALLATION_PROPERTIES = {"installationCode", "installationName",
            "installationVirtualIndicator", "installationCreationDate", "installationCloseDate", "installationOperationalStatusCode",
            "installationReportingComponentCode"};

    // Site
    private static final String[] SITE_PROPERTIES = {"installationCode", "installationName", "realPropertySiteUniqueIdentifier",
            "siteCode", "siteName", "siteReportingComponentCode", "siteCommandClaimantCode", "siteCreationDate",
            "siteCloseDate", "siteReleaseDate", "siteOperationalStatusCode", "sitePrimaryIndicator","siteRuralUrbanCode",
            "siteRuralUrbanDescription", "siteLatitudeCoordinate", "siteLongitudeCoordinate", "siteLandTotalAreaQuantity",
            "siteLandTotalAreaUnitOfMeasureCode", "congressionalDistrictCode", "congressionalDistrictName", "epaRegionCode",
            "gsaRegionCode","gsaRegionName", "metroStatisticalAreaCode", "metroStatisticalAreaName", "leasedSiteIndicator",
            "addressStreetTypeCode", "addressTypeCode", "locationDirectionsText",
            "addressStreetNumber", "addressStreetName", "addressStreetPostdirectionCode", "addressUnitNumber",
            "addresseeTitleName", "cityCode", "cityName", "countyCode", "countyName", "countryCode", "countryName",
            "postalCode", "stateOrCountryPrimarySubdivisionCode", "stateName", "federalOrStateCode"};

    // Facility
    private static final String[] ACQUSITION_PROPERTIES = {"realPropertySiteUniqueIdentifier", "realPropertyUniqueIdentifier", "facilityNumber",
            "acquisitionBasicCostAmount", "acquisitionCostAmount", "acquisitionDate", "acquisitionFundSourceCode",
            "acquisitionMethodCode", "acquisitionMethodName", "acquisitionOrganizationCode", "acquisitionOrganizationName",
            "acquisitionOriginalAssetRecordedCostAmount"};
    private static final String[] ALLOCATION_PROPERTIES = {"realPropertySiteUniqueIdentifier", "realPropertyUniqueIdentifier",
            "facilityNumber", "assetAllocationCurrentUseCATCode", "assetAllocationCurrentUseFACCode", "assetAllocationCurrentUseFACName",
            "assetAllocationOperationalFundSourceCode", "assetAllocationOperationalFundingOrganizationCode",
            "assetAllocationOperationalFundingOrganizationName", "assetAllocationSharedUseIndicator", "assetAllocationSizeQuantity",
            "assetAllocationSizeUnitOfMeasureCode", "assetAllocationSizeUnitOfMeasureName", "assetAllocationSustainmentFundCode",
            "assetAllocationSustainmentOrganizationCode", "assetAllocationSustainmentOrganizationName",
            "assetAllocationUserOrganizationCode", "assetAllocationUserOrganizationName", "reimbursableAgreementSupportCode",
            "reimbursableAgreementSupportDescription"};
    private static final String[] ASSET_REVIEW_PROPERTIES = {"realPropertySiteUniqueIdentifier",
            "realPropertyUniqueIdentifier", "facilityNumber", "assetReviewDate", "assetReviewFairMarketValueAmount",
            "assetReviewTypeCode", "assetReviewTypeName"};
    private static final String[] CONFIGURATION_PROPERTIES = {"realPropertySiteUniqueIdentifier",
            "realPropertyUniqueIdentifier", "facilityNumber", "assetConfigurationDesignUseCATCode",
            "assetConfigurationDesignUseFACCode", "assetConfigurationDesignUseFACName", "assetConfigurationDesignUseSizeQuantity",
            "assetConfigurationDesignUseTotalSizeUnitOfMeasureCode", "assetConfigurationDesignUseTotalSizeUnitOfMeasureName"};
    private static final String[] FACILITY_PROPERTIES = {"realPropertySiteUniqueIdentifier", "realPropertyUniqueIdentifier", "facilityNumber",
            "cipPhaseIndicator", "constructionMaterialCode", "constructionMaterialDescription", "constructionTypeCode",
            "constructionTypeDescription", "facilityAmericansWithDisabilitiesActComplianceCode",
            "facilityAmericansWithDisabilitiesActComplianceName", "facilityBookValueAmount", "facilityBuiltDate", "facilityConditionIndex",
            "facilityCurrentPeriodDepreciationAmount", "facilityDepthQuantity", "facilityDepthUnitOfMeasureCode",
            "facilityDepthUnitOfMeasurementName", "facilityEstimatedUsefulLifeAdjustmentQuantity", "facilityEstimatedUsefulLifeQuantity",
            "facilityHeightQuantity", "facilityHeightUnitOfMeasureCode", "facilityHeightUnitOfMeasureName", "facilityLengthQuantity",
            "facilityLengthUnitOfMeasureCode", "facilityLengthUnitOfMeasureName", "facilityModuleQuantity",
            "facilityPlantReplacementValueAmount", "facilityReplacementProgramFundCode", "facilityReplacementProgramOrganizationCode",
            "facilityReplacementProgramOrganizationName", "facilityRestorationAndModernizationProgramFundCode",
            "facilityRestorationAndModernizationProgramOrganizationCode", "facilityRestorationAndModernizationProgramOrganizationName",
            "facilitySustainabilityCode", "facilitySustainabilityDescription", "facilityTotalAccumulatedDepreciationAmount",
            "facilityTotalCapitalImprovementCostAmount", "facilityWidthQuantity", "facilityWidthUnitOfMeasureCode",
            "facilityWidthUnitOfMeasureName", "floorAboveGroundQuantity", "floorBelowGroundQuantity"};
    private static final String[] ASSET_PROPERTIES =
           {"installationCode", "installationName", "realPropertySiteUniqueIdentifier", "siteCode", "siteName", "realPropertyUniqueIdentifier","rpaName",
            "rpaTypeCode", "rpaInterestTypeCode", "rpaPlacedInServiceDate", "rpaCommandClaimantCode", "siteOperationalStatusCode",
            "rpaUtilizationRate", "rpaAnnualOperatingCostAmount", "rpaHistoricStatusDate", "rpaHistoricStatusCode",
            "rpaPredominantCurrentUseCatCode", "rpaPredominantCurentUseCatCodeName", "rpaPredominantCurrentUseFacCode",
            "rpaPredominantCurrentUseFacName", "rpaTotalUnitOfMeasureQuantity","rpaTotalUnitOfMeasureCode",
            "SiteReportingComponentCode", "rpaCurrentUseFunctionalCapabilityCode", "rpaDescriptionText",
            "rpaFinancialReportingOrganizationCode","rpaFinancialReportingOrganizationName", "rpaNeighborhoodName",
            "rpaPredominantDesignUseCatCode","rpaPredominantDesignUseCatCodeName","rpaPredominantDesignUseFacCode","rpaPredominantDesignUseFacName",
            "costSharingPartner", "targetAssetOwner","targetAssetOwnerName","disposalCompletionDate","facilityNumber","landAcquisitionTractIdentifier",
            "departmentRegularCode","departmentRegularCodeName","subAccountCode","addressTypeCode", "addresseeTitleName",
            "addressStreetName","addressStreetNumber","addressStreetTypeCode","addressStreetPostdirectionCode","addressUnitNumber",
            "countryCode","countryName","stateOrCountryPrimarySubdivisionCode","stateName","countyCode","countyName",
            "cityCode","cityName","locationDirectionsText", "postalCode","majorRangeAndTestFacilityIndicator"};

    // Lookup Tables
    private static final String[] RPIM_ADA_COMPLIANCE_PROPERTIES = {"code", "description"};
    private static final String[] RPIM_ADDRESS_ST_POST_DIR_PROPERTIES = {"code", "title"};
    private static final String[] RPIM_ADDRESS_STREET_TYPE_PROPERTIES = {"code", "title"};
    private static final String[] RPIM_ASSET_REVIEW_TYPE_PROPERTIES = {"code", "title", "definition"};
    private static final String[] RPIM_COMMAND_CLAIMANT_PROPERTIES = {"code", "description", "service", "reportingComponentCode"};
    private static final String[] RPIM_CONSTRUCTION_MATERIAL_PROPERTIES = {"code", "title", "description"};
    private static final String[] RPIM_EPA_REGION_PROPERTIES = {"code", "description"};
    private static final String[] RPIM_FUNCTIONAL_CAPABILITY_PROPERTIES = {"code", "definition"};
    private static final String[] RPIM_GSA_REGION_PROPERTIES = {"code", "description"};
    private static final String[] RPIM_HISTORIC_STATUS_PROPERTIES = {"code", "title", "definition"};
    private static final String[] RPIM_INSTALLATION_OPERATIONAL_STATUS_PROPERTIES = {"code", "description"};
    private static final String[] RPIM_METRO_STATISTICAL_AREA_PROPERTIES = {"code", "description", "statisticalArea",
                                                                            "principalCityName", "fipsStateCode", "fipsPlaceCode" };
    private static final String[] RPIM_ORGANIZATION_CODE_PROPERTIES = {"code", "codeTitle", "codeDefinition"};
    private static final String[] RPIM_REIMBURSABLE_AGREEMENT_SUPPORT_PROPERTIES = {"code", "description", "supportPercentage"};
    private static final String[] RPIM_REPORTING_COMPONENT_PROPERTIES = {"code", "description"};
    private static final String[] RPIM_RPA_INTEREST_TYPE_PROPERTIES = {"code", "title", "definition"};
    private static final String[] RPIM_RPA_OPERATIONAL_STATUS_PROPERTIES = {"code", "title", "definition"};
    private static final String[] RPIM_RPA_SUSTAINABILITY_PROPERTIES = {"code", "title", "definition"};
    private static final String[] RPIM_RPA_TYPE_PROPERTIES = {"code", "title"};
    private static final String[] RPIM_SITE_OPERATIONAL_STATUS_PROPERTIES = {"code", "title", "definition"};
    private static final String[] RPIM_UNIT_OF_MEASURE_CODE_PROPERTIES = {"code", "description"};
    private static final String[] DMIS_ID_PROPERTIES = {"dmisId", "facilityTypeCode", "facilityName", "dmisParentId",
                                                        "authorizedTricareEnrollSiteInd", "dhpCodeInd"};
    private static final String[] DMIS_ID_PROPERTIES_5 = {"dmisId", "facilityTypeCode", "facilityName", "dmisParentId",
            "authorizedTricareEnrollSiteInd"};
    //Constants..
    private static final String RPIM_ADA_COMPLIANCE_RECORD_NAME = "RpimAdaComplianceRecord";
    private static final String RPIM_ADDRESS_ST_POST_DIR_RECORD_NAME = "RpimAddressStreetPostDirectionRecord";
    private static final String RPIM_ADDRESS_STREET_TYPE_RECORD_NAME = "RpimAddressStreetTypeRecord";
    private static final String RPIM_ASSET_REVIEW_TYPE_RECORD_NAME = "RpimAssetReviewTypeRecord";
    private static final String RPIM_COMMAND_CLAIMAINT_RECORD_NAME = "RpimCommandClaimantRecord";
    private static final String RPIM_CONSTRUCTION_MATERIAL_RECORD_NAME ="RpimConstructionMaterialRecord";
    private static final String RPIM_EPA_REGION_RECORD_NAME = "RpimEpaRegionRecord";
    private static final String RPIM_FUNCTIONAL_CAPABILITY_RECORD_NAME = "RpimFunctionalCapabilityRecord";
    private static final String RPIM_GSA_REGION_RECORD_NAME = "RpimGsaRegionRecord";
    private static final String RPIM_HISTORIC_STATUS_RECORD_NAME = "RpimHistoricStatusRecord";
    private static final String RPIM_INSTALLATION_OPERATIONAL_STATUS_RECORD_NAME = "RpimInstallationOperationalStatusRecord";
    private static final String RPIM_METRO_STATISTICAL_AREA_RECORD_NAME = "RpimMetroStatisticalAreaRecord";
    private static final String RPIM_ORGANIZATION_CODE_RECORD_NAME = "RpimOrganizationCodeRecord";
    private static final String RPIM_REIMBURSABLE_AGREEMENT_SUPPORT_NAME = "RpimReimbursableAgreementSupportRecord";
    private static final String RPIM_REPORTING_COMPONENT_RECORD_NAME = "RpimReportingComponentRecord";
    private static final String RPIM_RPA_INTEREST_TYPE_RECORD_NAME = "RpimRpaInterestTypeRecord";
    private static final String RPIM_RPA_OPERATIONAL_STATUS_RECORD_NAME = "RpimRpaOperationalStatusRecord";
    private static final String RPIM_RPA_SUSTAINABILITY_RECORD_NAME = "RpimRpaSustainabilityRecord";
    private static final String RPIM_RPA_TYPE_RECORD_NAME = "RpimRpaTypeRecord";
    private static final String RPIM_SITE_OPERATIONAL_STATUS_RECORD_NAME = "RpimSiteOperationalStatusRecord";
    private static final String RPIM_UNIT_OF_MEASURE_CODE_RECORD_NAME = "RpimUnitOfMeasureCodeRecord";
    private static final String DMIS_ID_RECORD_NAME = "DmisIdRecord";

    private static final String MANAGED_BY_NODE_REF_ID = "58d0581bdf121dce611b7170";
    private static final String MANAGED_BY_NODE_REF_ANCESTRY = ",58d0581bdf121dce611b7170,";
    private static final String MANAGED_BY_NODE_REF_NAME = "Logicole";


    private static final Document emptyBsonDocument = new Document();
    
    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  rpimAssetDao;
    }

    public Integer getMaxUploadSize() {
        RealPropertyConfig config = realPropertyConfigDao.getMaxUploadSize();
        return Integer.valueOf(config.value);
    }

    public Boolean loadRpimFile(String fileType, byte[] fileContents) throws IOException, ApplicationException, NoSuchFieldException, IllegalAccessException {
        String input = new String(fileContents);
        BufferedReader inputReader = new BufferedReader(new StringReader(input));
        String inputLine = null;
        while ((inputLine = inputReader.readLine()) != null && inputLine.length() > 0) {
            String[] tokens = inputLine.split("\\|");
            switch (fileType) {
                case "Installation":
                    buildAndLoadInstallationRecord(tokens);
                    break;
                case "Site":
                    buildAndLoadSiteRecord(tokens);
                    break;
                case "Asset":
                    buildAndLoadAssetRecord(tokens);
                    break;
                default:
                    throw new ApplicationException("Unrecognized file type encountered:  " + fileType);
            }
        }
        inputReader.close();

        return true;
    }

    public boolean processRpimData(DataUploadObject uploadObject) {
        String[] tokens = uploadObject.data.split("\\|");
        boolean success = false;

        try {
            switch (uploadObject.fileType) {
                case "RpimInstallationRecord":
                    success = buildAndLoadInstallationRecord(tokens);
                    break;
                case "RpimSiteRecord":
                    success = buildAndLoadSiteRecord(tokens);
                    break;
                case "RpimAssetRecord":
                    success = buildAndLoadAssetRecord(tokens);
                    break;
                case "RpimAcquisitionRecord":
                    success = buildAndLoadAcquisitionRecord(tokens);
                    break;
                case "RpimAllocationRecord":
                    success = buildAndLoadAllocationRecord(tokens);
                    break;
                case "RpimAssetReviewRecord":
                    success = buildAndLoadAssetReviewRecord(tokens);
                    break;
                case "RpimConfigurationRecord":
                    success = buildAndLoadConfigurationRecord(tokens);
                    break;
                case "RpimFacilityRecord":
                    success = buildAndLoadFacilityRecord(tokens);
                    break;
                case RPIM_ADA_COMPLIANCE_RECORD_NAME:
                    success = buildAndLoadAdaComplianceRecord(tokens);
                    break;
                case RPIM_ADDRESS_ST_POST_DIR_RECORD_NAME:
                    success = buildAndLoadRpimAddressStPostDirRecord(tokens);
                    break;
                case RPIM_ADDRESS_STREET_TYPE_RECORD_NAME:
                    success = buildAndLoadRpimAddressSteetTypeRecord(tokens);
                    break;
                case RPIM_ASSET_REVIEW_TYPE_RECORD_NAME:
                    success = buildAndLoadRpimAssetReviewTypeRecord(tokens);
                    break;
                case RPIM_COMMAND_CLAIMAINT_RECORD_NAME:
                    success = buildAndLoadRpimCommandClaimantRecord(tokens);
                    break;
                case RPIM_CONSTRUCTION_MATERIAL_RECORD_NAME:
                    success = buildAndLoadRpimConstructionMaterialRecord(tokens);
                    break;
                case RPIM_EPA_REGION_RECORD_NAME:
                    success = buildAndLoadEpaRegionRecord(tokens);
                    break;
                case RPIM_FUNCTIONAL_CAPABILITY_RECORD_NAME:
                    success = buildAndLoadRpimFunctionalCapabilityRecord(tokens);
                    break;
                case RPIM_GSA_REGION_RECORD_NAME:
                    success = buildAndLoadRpimGsaRegionRecord(tokens) ;
                    break;
                case RPIM_HISTORIC_STATUS_RECORD_NAME:
                    success = buildAndLoadRpimHistoricStatusRecord(tokens);
                    break;
                case RPIM_INSTALLATION_OPERATIONAL_STATUS_RECORD_NAME:
                    success = buildAndLoadRpimInstallationOperationalStatusRecord(tokens);
                    break;
                case RPIM_METRO_STATISTICAL_AREA_RECORD_NAME:
                    success = buildAndLoadRpimMetroStatisticalAreaRecord(tokens);
                    break;
                case RPIM_ORGANIZATION_CODE_RECORD_NAME:
                    success = buildAndLoadRpimOrganizationCodeRecord(tokens);
                    break;
                case RPIM_REIMBURSABLE_AGREEMENT_SUPPORT_NAME:
                    success = buildAndLoadRpimReimbursableAgreementSupportRecord(tokens);
                    break;
                case RPIM_REPORTING_COMPONENT_RECORD_NAME:
                    success = buildAndLoadRpimReportingComponentRecord(tokens);
                    break;
                case RPIM_RPA_INTEREST_TYPE_RECORD_NAME:
                    success = buildAndLoadRpimRpaInterestTypeRecord(tokens);
                    break;
                case RPIM_RPA_OPERATIONAL_STATUS_RECORD_NAME:
                    success = buildAndLoadRpimRpaOperationalStatusRecord(tokens);
                    break;
                case RPIM_RPA_SUSTAINABILITY_RECORD_NAME:
                    success = buildAndLoadRpimRpaSustainabilityRecord(tokens);
                    break;
                case RPIM_RPA_TYPE_RECORD_NAME:
                    success = buildAndLoadRpimRpaTypeRecord(tokens);
                    break;
                case RPIM_SITE_OPERATIONAL_STATUS_RECORD_NAME:
                    success = buildAndLoadRpimSiteOperationalStatusRecord(tokens);
                    break;
                case RPIM_UNIT_OF_MEASURE_CODE_RECORD_NAME:
                    success = buildAndLoadRpimUnitOfMeasureCodeRecord(tokens);
                    break;
                case DMIS_ID_RECORD_NAME:
                    success = buildAndLoadDmisIdRecord(tokens);
                    break;
                default:
                    throw new ApplicationException("Unrecognized file/record type encountered:  " + uploadObject.fileType);
            }
        } catch (IllegalAccessException | NoSuchFieldException e) {
            throw new FatalProcessingException("Failed importing file " + uploadObject.fileType, e);
        }
        return success;
    }

    private boolean buildAndLoadAcquisitionRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException {

        RpimAcquisition acq = new RpimAcquisition();
        boolean retVal = false;
        if (tokens.length == ACQUSITION_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, acq, ACQUSITION_PROPERTIES, RpimAcquisition.class);
            RpimAcquisition persisted = rpimAcquisitionDao.findByRpuid(acq.realPropertyUniqueIdentifier);
            if (persisted == null) {
                rpimAcquisitionDao.insert(acq);
            } else {
                acq.setId(persisted.getId());
                rpimAcquisitionDao.update(acq);
            }
            retVal = true;
        }
        return retVal;
    }

    private boolean buildAndLoadAllocationRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException {

        RpimAllocation alloc = new RpimAllocation();
        boolean retVal = false;
        if (tokens.length == ALLOCATION_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, alloc, ALLOCATION_PROPERTIES, RpimAllocation.class);
            List<RpimAllocation> persisted = rpimAllocationDao.findByRpuid(alloc.realPropertyUniqueIdentifier);
            if (persisted.size() == 0) {
                rpimAllocationDao.insert(alloc);
            } else {
                RpimAllocation item = persisted.get(0);
                alloc.setId(item.getId());
                rpimAllocationDao.update(alloc);
            }
            retVal = true;
        }
        return retVal;
    }

    private boolean buildAndLoadAssetReviewRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException {

        RpimAssetReview assetReview = new RpimAssetReview();
        boolean retVal = false;
        if (tokens.length == ASSET_REVIEW_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, assetReview, ASSET_REVIEW_PROPERTIES, RpimAssetReview.class);
            List<RpimAssetReview> list = rpimAssetReviewDao.findByRpuId(assetReview.realPropertyUniqueIdentifier);
            if (list.size() == 0) {
                rpimAssetReviewDao.insert(assetReview);
            } else {
                RpimAssetReview item = list.get(0);
                assetReview.setId(item.getId());
                rpimAssetReviewDao.update(assetReview);
            }
            retVal = true;
        }
        return retVal;
    }

    private boolean buildAndLoadFacilityRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException {

        RpimFacility facility = new RpimFacility();
        boolean retVal = false;
        if (tokens.length == FACILITY_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, facility, FACILITY_PROPERTIES, RpimFacility.class);
            RpimFacility item = rpimFacilityDao.findByRpuid(facility.realPropertyUniqueIdentifier);
            if (item == null) {
                rpimFacilityDao.insert(facility);
            } else {
                facility.setId(item.getId());
                rpimFacilityDao.update(facility);
            }
            retVal = true;
        }
        return retVal;
    }

    private boolean buildAndLoadConfigurationRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException {

        RpimConfiguration config = new RpimConfiguration();
        boolean retVal = false;
        if (tokens.length == CONFIGURATION_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, config, CONFIGURATION_PROPERTIES, RpimConfiguration.class);
            List<RpimConfiguration> items = rpimConfigurationDao.findByRpuid(config.realPropertyUniqueIdentifier);
            if (items.size() == 0) {
                rpimConfigurationDao.insert(config);
            } else {
                RpimConfiguration item = items.get(0);
                config.setId(item.getId());
                rpimConfigurationDao.update(config);
            }
            retVal = true;
        }
        return retVal;
    }

    public boolean buildAndLoadAssetRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimAsset asset = new RpimAsset();
        boolean retVal = false;
        if (tokens.length == ASSET_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, asset, ASSET_PROPERTIES, RpimAsset.class);
            RpimAsset item = rpimAssetDao.findByRpuid(asset.realPropertyUniqueIdentifier);

            if (item == null) {
                rpimAssetDao.insert(asset);
            } else {
                asset.setId(item.getId());
                rpimAssetDao.update(asset);
            }
            retVal = true;
        }
        return retVal;

    }

    public boolean buildAndLoadInstallationRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException {
        RpimInstallation installation = new RpimInstallation();
        boolean retVal = false;
        if (tokens.length == INSTALLATION_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, installation, INSTALLATION_PROPERTIES, RpimInstallation.class);
            RpimInstallation item = rpimInstallationDao.findByInstalltionCode(installation.installationCode);
            if (item == null) {
                rpimInstallationDao.insert(installation);
            } else {
                installation.setId(item.getId());
                rpimInstallationDao.update(installation);
            }
            retVal = true;
        }
        return retVal;
    }

    public boolean buildAndLoadSiteRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimSite site = new RpimSite();
        boolean retVal = false;
        if (tokens.length == SITE_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, site, SITE_PROPERTIES, RpimSite.class);
            RpimSite item = rpimSiteDao.findByRpSiteId(site.realPropertySiteUniqueIdentifier);
            if (item == null) {
                rpimSiteDao.insert(site);
            } else {
                site.setId(item.getId());
                rpimSiteDao.update(site);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadAdaComplianceRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimAdaCompliance rpimAdaCompliance = new RpimAdaCompliance();
        boolean retVal = false;
        if (tokens.length == RPIM_ADA_COMPLIANCE_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimAdaCompliance, RPIM_ADA_COMPLIANCE_PROPERTIES, RpimAdaCompliance.class);
            RpimAdaCompliance ada = rpimAdaComplianceDao.findByCode(rpimAdaCompliance.code);
            if (ada == null) {
                rpimAdaComplianceDao.insert(rpimAdaCompliance);
            } else {
                rpimAdaCompliance.setId(ada.getId());
                rpimAdaComplianceDao.update(rpimAdaCompliance);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimAddressStPostDirRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimAddressStreetPostDirection rpimAddressStreetPostDirection = new RpimAddressStreetPostDirection();
        boolean retVal = false;
        if (tokens.length == RPIM_ADDRESS_ST_POST_DIR_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimAddressStreetPostDirection, RPIM_ADDRESS_ST_POST_DIR_PROPERTIES, RpimAddressStreetPostDirection.class);
            RpimAddressStreetPostDirection raspd = rpimAddressStreetPostDirectionDao.findByCode(rpimAddressStreetPostDirection.code);
            if (raspd == null) {
                rpimAddressStreetPostDirectionDao.insert(rpimAddressStreetPostDirection);
            } else {
                rpimAddressStreetPostDirection.setId(raspd.getId());
                rpimAddressStreetPostDirectionDao.update(rpimAddressStreetPostDirection);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimAddressSteetTypeRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimAddressStreetType rpimAddressStreetType = new RpimAddressStreetType();
        boolean retVal = false;
        if (tokens.length == RPIM_ADDRESS_STREET_TYPE_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimAddressStreetType, RPIM_ADDRESS_STREET_TYPE_PROPERTIES, RpimAddressStreetType.class);
            RpimAddressStreetType rast = rpimAddressStreetTypeDao.findByCode(rpimAddressStreetType.code);
            if (rast == null) {
                rpimAddressStreetTypeDao.insert(rpimAddressStreetType);
            } else {
                rpimAddressStreetType.setId(rast.getId());
                rpimAddressStreetTypeDao.update(rpimAddressStreetType);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimAssetReviewTypeRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimAssetReviewType rpimAssetReviewType = new RpimAssetReviewType();
        boolean retVal = false;
        if (tokens.length == RPIM_ASSET_REVIEW_TYPE_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimAssetReviewType, RPIM_ASSET_REVIEW_TYPE_PROPERTIES, RpimAssetReviewType.class);
            RpimAssetReviewType rart = rpimAssetReviewTypeDao.findByCode(rpimAssetReviewType.code);
            if (rart == null) {
                rpimAssetReviewTypeDao.insert(rpimAssetReviewType);
            } else {
                rpimAssetReviewType.setId(rart.getId());
                rpimAssetReviewTypeDao.update(rpimAssetReviewType);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimCommandClaimantRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimCommandClaimant rpimCommandClaimant = new RpimCommandClaimant();
        boolean retVal = false;
        if (tokens.length == RPIM_COMMAND_CLAIMANT_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimCommandClaimant, RPIM_COMMAND_CLAIMANT_PROPERTIES, RpimCommandClaimant.class);
            RpimCommandClaimant rcc = rpimCommandClaimantDao.findByCode(rpimCommandClaimant.code);
            if (rcc == null) {
                rpimCommandClaimantDao.insert(rpimCommandClaimant);
            } else {
                rpimCommandClaimant.setId(rcc.getId());
                rpimCommandClaimantDao.update(rpimCommandClaimant);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimConstructionMaterialRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimConstructionMaterial rpimConstructionMaterial = new RpimConstructionMaterial();
        boolean retVal = false;
        if (tokens.length == RPIM_CONSTRUCTION_MATERIAL_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimConstructionMaterial, RPIM_CONSTRUCTION_MATERIAL_PROPERTIES, RpimConstructionMaterial.class);
            RpimConstructionMaterial rcm = rpimConstructionMaterialDao.findByCode(rpimConstructionMaterial.code);
            if (rcm == null) {
                rpimConstructionMaterialDao.insert(rpimConstructionMaterial);
            } else {
                rpimConstructionMaterial.setId(rcm.getId());
                rpimConstructionMaterialDao.update(rpimConstructionMaterial);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadEpaRegionRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimEpaRegion rpimEpaRegion = new RpimEpaRegion();
        boolean retVal = false;
        if (tokens.length == RPIM_EPA_REGION_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimEpaRegion, RPIM_EPA_REGION_PROPERTIES, RpimEpaRegion.class);
            RpimEpaRegion rer = rpimEpaRegionDao.findByCode(rpimEpaRegion.code);
            if (rer == null) {
                rpimEpaRegionDao.insert(rpimEpaRegion);
            } else {
                rpimEpaRegion.setId(rer.getId());
                rpimEpaRegionDao.update(rpimEpaRegion);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimFunctionalCapabilityRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimFunctionalCapability rpimFunctionalCapability = new RpimFunctionalCapability();
        boolean retVal = false;
        if (tokens.length == RPIM_FUNCTIONAL_CAPABILITY_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimFunctionalCapability, RPIM_FUNCTIONAL_CAPABILITY_PROPERTIES, RpimFunctionalCapability.class);
            RpimFunctionalCapability rfc = rpimFunctionalCapabilityDao.findByCode(rpimFunctionalCapability.code);
            if (rfc == null) {
                rpimFunctionalCapabilityDao.insert(rpimFunctionalCapability);
            } else {
                rpimFunctionalCapability.setId(rfc.getId());
                rpimFunctionalCapabilityDao.update(rpimFunctionalCapability);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimGsaRegionRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimGsaRegion rpimGsaRegion = new RpimGsaRegion();
        boolean retVal = false;
        if (tokens.length == RPIM_GSA_REGION_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimGsaRegion, RPIM_GSA_REGION_PROPERTIES, RpimGsaRegion.class);
            RpimGsaRegion rgr = rpimGsaRegionDao.findByCode(rpimGsaRegion.code);
            if (rgr == null) {
                rpimGsaRegionDao.insert(rpimGsaRegion);
            } else {
                rpimGsaRegion.setId(rgr.getId());
                rpimGsaRegionDao.update(rpimGsaRegion);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimHistoricStatusRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimHistoricStatus rpimHistoricStatus = new RpimHistoricStatus();
        boolean retVal = false;
        if (tokens.length == RPIM_HISTORIC_STATUS_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimHistoricStatus, RPIM_HISTORIC_STATUS_PROPERTIES, RpimHistoricStatus.class);
            RpimHistoricStatus rhs = rpimHistoricStatusDao.findByCode(rpimHistoricStatus.code);
            if (rhs == null) {
                rpimHistoricStatusDao.insert(rpimHistoricStatus);
            } else {
                rpimHistoricStatus.setId(rhs.getId());
                rpimHistoricStatusDao.update(rpimHistoricStatus);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimInstallationOperationalStatusRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimInstallationOperationalStatus rpimInstallationOperationalStatus = new RpimInstallationOperationalStatus();
        boolean retVal = false;
        if (tokens.length == RPIM_INSTALLATION_OPERATIONAL_STATUS_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimInstallationOperationalStatus, RPIM_INSTALLATION_OPERATIONAL_STATUS_PROPERTIES, RpimInstallationOperationalStatus.class);
            RpimInstallationOperationalStatus rios = rpimInstallationOperationalStatusDao.findByCode(rpimInstallationOperationalStatus.code);
            if (rios == null) {
                rpimInstallationOperationalStatusDao.insert(rpimInstallationOperationalStatus);
            } else {
                rpimInstallationOperationalStatus.setId(rios.getId());
                rpimInstallationOperationalStatusDao.update(rpimInstallationOperationalStatus);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimMetroStatisticalAreaRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimMetroStatisticalArea rpimMetroStatisticalArea = new RpimMetroStatisticalArea();
        boolean retVal = false;
        if (tokens.length == RPIM_METRO_STATISTICAL_AREA_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimMetroStatisticalArea, RPIM_METRO_STATISTICAL_AREA_PROPERTIES, RpimMetroStatisticalArea.class);
            RpimMetroStatisticalArea rmsa = rpimMetroStatisticalAreaDao.findByCodePlaceAndState(rpimMetroStatisticalArea.code,
                                                                                                rpimMetroStatisticalArea.fipsStateCode,
                                                                                                rpimMetroStatisticalArea.fipsPlaceCode);
            if (rmsa == null) {
                rpimMetroStatisticalAreaDao.insert(rpimMetroStatisticalArea);
            } else {
                rpimMetroStatisticalArea.setId(rmsa.getId());
                rpimMetroStatisticalAreaDao.update(rpimMetroStatisticalArea);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimOrganizationCodeRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimOrganizationCode rpimOrganizationCode = new RpimOrganizationCode();
        boolean retVal = false;
        if (tokens.length == RPIM_ORGANIZATION_CODE_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimOrganizationCode, RPIM_ORGANIZATION_CODE_PROPERTIES, RpimOrganizationCode.class);
            RpimOrganizationCode roc = rpimOrganizationCodeDao.findByCode(rpimOrganizationCode.code);
            if (roc == null) {
                rpimOrganizationCodeDao.insert(rpimOrganizationCode);
            } else {
                rpimOrganizationCode.setId(roc.getId());
                rpimOrganizationCodeDao.update(rpimOrganizationCode);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimReimbursableAgreementSupportRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimReimbursableAgreementSupport rpimReimbursableAgreementSupport = new RpimReimbursableAgreementSupport();
        boolean retVal = false;
        if (tokens.length == RPIM_REIMBURSABLE_AGREEMENT_SUPPORT_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimReimbursableAgreementSupport, RPIM_REIMBURSABLE_AGREEMENT_SUPPORT_PROPERTIES, RpimReimbursableAgreementSupport.class);
            RpimReimbursableAgreementSupport rras = rpimReimbursableAgreementSupportDao.findByCode(rpimReimbursableAgreementSupport.code);
            if (rras == null) {
                rpimReimbursableAgreementSupportDao.insert(rpimReimbursableAgreementSupport);
            } else {
                rpimReimbursableAgreementSupport.setId(rras.getId());
                rpimReimbursableAgreementSupportDao.update(rpimReimbursableAgreementSupport);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimReportingComponentRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimReportingComponent rpimReportingComponent = new RpimReportingComponent();
        boolean retVal = false;
        if (tokens.length == RPIM_REPORTING_COMPONENT_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimReportingComponent, RPIM_REPORTING_COMPONENT_PROPERTIES, RpimReportingComponent.class);
            RpimReportingComponent rrc = rpimReportingComponentDao.findByCode(rpimReportingComponent.code);
            if (rrc == null) {
                rpimReportingComponentDao.insert(rpimReportingComponent);
            } else {
                rpimReportingComponent.setId(rrc.getId());
                rpimReportingComponentDao.update(rpimReportingComponent);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimRpaInterestTypeRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimRpaInterestType rpimRpaInterestType = new RpimRpaInterestType();
        boolean retVal = false;
        if (tokens.length == RPIM_RPA_INTEREST_TYPE_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimRpaInterestType, RPIM_RPA_INTEREST_TYPE_PROPERTIES, RpimRpaInterestType.class);
            RpimRpaInterestType rrit = rpimRpaInterestTypeDao.findByCode(rpimRpaInterestType.code);
            if (rrit == null) {
                rpimRpaInterestTypeDao.insert(rpimRpaInterestType);
            } else {
                rpimRpaInterestType.setId(rrit.getId());
                rpimRpaInterestTypeDao.update(rpimRpaInterestType);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimRpaOperationalStatusRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimRpaOperationalStatus rpimRpaOperationalStatus = new RpimRpaOperationalStatus();
        boolean retVal = false;
        if (tokens.length == RPIM_RPA_OPERATIONAL_STATUS_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimRpaOperationalStatus, RPIM_RPA_OPERATIONAL_STATUS_PROPERTIES, RpimRpaOperationalStatus.class);
            RpimRpaOperationalStatus rrit = rpimRpaOperationalStatusDao.findByCode(rpimRpaOperationalStatus.code);
            if (rrit == null) {
                rpimRpaOperationalStatusDao.insert(rpimRpaOperationalStatus);
            } else {
                rpimRpaOperationalStatus.setId(rrit.getId());
                rpimRpaOperationalStatusDao.update(rpimRpaOperationalStatus);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimRpaSustainabilityRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimRpaSustainability rpimRpaSustainability = new RpimRpaSustainability();
        boolean retVal = false;
        if (tokens.length == RPIM_RPA_SUSTAINABILITY_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimRpaSustainability, RPIM_RPA_SUSTAINABILITY_PROPERTIES, RpimRpaSustainability.class);
            RpimRpaSustainability rrs = rpimRpaSustainabilityDao.findByCode(rpimRpaSustainability.code);
            if (rrs == null) {
                rpimRpaSustainabilityDao.insert(rpimRpaSustainability);
            } else {
                rpimRpaSustainability.setId(rrs.getId());
                rpimRpaSustainabilityDao.update(rpimRpaSustainability);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimRpaTypeRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimRpaType rpimRpaType = new RpimRpaType();
        boolean retVal = false;
        if (tokens.length == RPIM_RPA_TYPE_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimRpaType, RPIM_RPA_TYPE_PROPERTIES, RpimRpaType.class);
            RpimRpaType rrt = rpimRpaTypeDao.findByCode(rpimRpaType.code);
            if (rrt == null) {
                rpimRpaTypeDao.insert(rpimRpaType);
            } else {
                rpimRpaType.setId(rrt.getId());
                rpimRpaTypeDao.update(rpimRpaType);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimSiteOperationalStatusRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimSiteOperationalStatus rpimSiteOperationalStatus = new RpimSiteOperationalStatus();
        boolean retVal = false;
        if (tokens.length == RPIM_SITE_OPERATIONAL_STATUS_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimSiteOperationalStatus, RPIM_SITE_OPERATIONAL_STATUS_PROPERTIES, RpimSiteOperationalStatus.class);
            RpimSiteOperationalStatus rsos = rpimSiteOperationalStatusDao.findByCode(rpimSiteOperationalStatus.code);
            if (rsos == null) {
                rpimSiteOperationalStatusDao.insert(rpimSiteOperationalStatus);
            } else {
                rpimSiteOperationalStatus.setId(rsos.getId());
                rpimSiteOperationalStatusDao.update(rpimSiteOperationalStatus);
            }
            retVal = true;
        }
        return retVal;
    }
    
    public boolean buildAndLoadRpimUnitOfMeasureCodeRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        RpimUnitOfMeasureCode rpimUnitOfMeasureCode = new RpimUnitOfMeasureCode();
        boolean retVal = false;
        if (tokens.length == RPIM_UNIT_OF_MEASURE_CODE_PROPERTIES.length) {
            jsonUtil.moveDataToObject(tokens, rpimUnitOfMeasureCode, RPIM_UNIT_OF_MEASURE_CODE_PROPERTIES, RpimUnitOfMeasureCode.class);
            RpimUnitOfMeasureCode rumc = rpimUnitOfMeasureCodeDao.findByCode(rpimUnitOfMeasureCode.code);
            if (rumc == null) {
                rpimUnitOfMeasureCodeDao.insert(rpimUnitOfMeasureCode);
            } else {
                rpimUnitOfMeasureCode.setId(rumc.getId());
                rpimUnitOfMeasureCodeDao.update(rpimUnitOfMeasureCode);
            }
            retVal = true;
        }
        return retVal;
    }

    public boolean buildAndLoadDmisIdRecord(String[] tokens) throws NoSuchFieldException, IllegalAccessException, ApplicationException {
        DmisId dmisIdCode = new DmisId();
        boolean retVal = false;
        if (tokens.length == DMIS_ID_PROPERTIES_5.length ||
            tokens.length == DMIS_ID_PROPERTIES.length) {
            if (tokens.length == DMIS_ID_PROPERTIES_5.length) {
                jsonUtil.moveDataToObject(tokens, dmisIdCode, DMIS_ID_PROPERTIES_5, DmisId.class);
                dmisIdCode.dhpCodeInd = "";
            } else {
                if (tokens.length == DMIS_ID_PROPERTIES.length) {
                    jsonUtil.moveDataToObject(tokens, dmisIdCode, DMIS_ID_PROPERTIES, DmisId.class);
                }
            }
            DmisId rumc = dmisIdDao.findByCode(dmisIdCode.dmisId);
            if (rumc == null) {
                dmisIdCode.managedByNodeRef.id = MANAGED_BY_NODE_REF_ID;
                dmisIdCode.managedByNodeRef.name = MANAGED_BY_NODE_REF_NAME;
                dmisIdCode.managedByNodeRef.ancestry = MANAGED_BY_NODE_REF_ANCESTRY;
                dmisIdDao.insert(dmisIdCode);
            } else {
                dmisIdCode.setId(rumc.getId());
                dmisIdCode.managedByNodeRef = rumc.managedByNodeRef;
                dmisIdDao.update(dmisIdCode);
            }
            retVal = true;
        }

        return retVal;
    }
    
    public RpimAsset getRpimAsset(String rpuid) throws ApplicationException {
        return rpimAssetDao.findByRpuid(rpuid);
    }

    public RpimGrant getRpimGrant(String rpuid) throws ApplicationException {
        return rpimGrantDao.findByRpuid(rpuid);
    }

    public RpimInstallation getRpimInstallation(String installationCode) throws ApplicationException {
        return rpimInstallationDao.findByRpuid(installationCode);
    }

    public RpimSite getRpimSite(String siteUid) throws ApplicationException {
        return rpimSiteDao.findByRpSiteId(siteUid);
    }

    // RPIM data
    
    public void deleteAllRpimEpaRegionRecords() { rpimEpaRegionDao.deleteMany(emptyBsonDocument); }

    public List<RpimEpaRegion> getRpimEpaRegionCodes() {
        return rpimEpaRegionDao.findAll();
    }

    public void deleteAllRpimGsaRegionRecords() { rpimGsaRegionDao.deleteMany(emptyBsonDocument); }
    
    public List<RpimGsaRegion> getRpimGsaRegionCodes() {
        return rpimGsaRegionDao.findAll();
    }

    public void deleteAllRpimCommandClaimantRecords() { rpimCommandClaimantDao.deleteMany(emptyBsonDocument); }
    
    public List<RpimCommandClaimant> getRpimCommandClaimantCodes() {
        return rpimCommandClaimantDao.findAll();
    }

    public void deleteAllRpimMetroStatisticalAreaRecords() {
        rpimMetroStatisticalAreaDao.deleteMany(emptyBsonDocument);
    }
    
    public List<RpimMetroStatisticalArea> getRpimMetroStatisticalAreas() {
        return rpimMetroStatisticalAreaDao.findAll();
    }

    public void deleteAllRpimReportingComponentRecords() { rpimReportingComponentDao.deleteMany(emptyBsonDocument); }
    
    public List<RpimReportingComponent> getRpimReportingComponents() {
        return rpimReportingComponentDao.findAll();
    }

    public void deleteAllInstallationOperationalStatusRecords() {
        rpimInstallationOperationalStatusDao.deleteMany(emptyBsonDocument);
        return;
    }
    
    public List<RpimInstallationOperationalStatus> getRpimInstallationOperationalStatusCodes() {
        return rpimInstallationOperationalStatusDao.findAll();
    }

    // RPIM Facility Lookup Tables

    public RpimAcquisition getRpimAcquisition(String rpuId) {
        return rpimAcquisitionDao.findByRpuid(rpuId);
    }

    public List<RpimAllocation> getRpimAllocation(String rpuId) {
        return rpimAllocationDao.findByRpuid(rpuId);
    }

    public void deleteAllRpimAdaComplianceRecords() {
        rpimAdaComplianceDao.deleteMany(emptyBsonDocument);
    }
    
    public List<RpimAdaCompliance> getRpimAdaComplianceCodes() {
        return rpimAdaComplianceDao.findAll();
    }

    public void deleteAllRpimAddressStreetPostDirectionRecords() {
        rpimAddressStreetPostDirectionDao.deleteMany(emptyBsonDocument);
    }
    
    public List<RpimAddressStreetPostDirection> getRpimAddressStreetPostDirectionCodes() {
        return rpimAddressStreetPostDirectionDao.findAll();
    }

    public void deleteAllRpimAddressStreetTypeRecords() {
        rpimAddressStreetTypeDao.deleteMany(emptyBsonDocument);
    }
    
    public List<RpimAddressStreetType> getRpimAddressStreetTypeCodes() {
        return rpimAddressStreetTypeDao.findAll();
    }

    public List<RpimAssetReview> getRpimAssetReview(String rpuId) {
        return rpimAssetReviewDao.findByRpuId(rpuId);
    }

    public List<RpimConfiguration> getRpimConfiguration(String rpuId) {
        return rpimConfigurationDao.findByRpuid(rpuId);
    }

    public void deleteAllRpimConstructionMaterialRecords() {
        rpimConstructionMaterialDao.deleteMany(emptyBsonDocument);
    }
    
    public List<RpimConstructionMaterial> getRpimConstructionMaterialCodes() {
        return rpimConstructionMaterialDao.findAll();
    }

    public RpimFacility getRpimFacility(String rpuId) {
        return rpimFacilityDao.findByRpuid(rpuId);
    }

    public void deleteAllRpimFunctionalCapabilityRecords() {
        rpimFunctionalCapabilityDao.deleteMany(emptyBsonDocument);
    }
    
    public List<RpimFunctionalCapability> getRpimFunctionalCapabilityCodes() {
        return rpimFunctionalCapabilityDao.findAll();
    }

    public void deleteAllRpimHistoricStatusRecords() {
        rpimHistoricStatusDao.deleteMany(emptyBsonDocument);
        return;
    }
    
    public List<RpimHistoricStatus> getRpimHistoricStatusCodes() {
        return rpimHistoricStatusDao.findAll();
    }

    public void deleteAllRpimSiteOperationalStatusRecords() { rpimSiteOperationalStatusDao.deleteMany(emptyBsonDocument); }
    
    public List<RpimSiteOperationalStatus> getRpimSiteOperationalStatusCodes() {
        return rpimSiteOperationalStatusDao.findAll();
    }

    public void deleteAllRpimUnitOfMeasureCodeRecords() { rpimUnitOfMeasureCodeDao.deleteMany(emptyBsonDocument); }
    
    public List<RpimUnitOfMeasureCode> getRpimUnitOfMeasureCodes() {
        return rpimUnitOfMeasureCodeDao.findAll();
    }

    public void deleteAllRpimOrganizationCodeRecords() {
        rpimOrganizationCodeDao.deleteMany(emptyBsonDocument);
    }
    
    public List<RpimOrganizationCode> getRpimOrganizationCodes() {
        return rpimOrganizationCodeDao.findAll();
    }

    public void deleteAllRpimReimbursableAgreementSupportRecords() {
        rpimReimbursableAgreementSupportDao.deleteMany(emptyBsonDocument);
    }
    
    public List<RpimReimbursableAgreementSupport> getRpimReimbursableAgreementSupportCodes() {
        return rpimReimbursableAgreementSupportDao.findAll();
    }

    public void deleteAllRpimRpaInterestTypeRecords() { rpimRpaInterestTypeDao.deleteMany(emptyBsonDocument); }
    
    public List<RpimRpaInterestType> getRpimRpaInterestTypeCodes() {
        return rpimRpaInterestTypeDao.findAll();
    }

    public void deleteAllRpimRpaOperationalStatusRecords() { rpimRpaOperationalStatusDao.deleteMany(emptyBsonDocument); }
    
    public List<RpimRpaOperationalStatus> getRpimRpaOperationalStatusCodes() {
        return rpimRpaOperationalStatusDao.findAll();
    }

    public void deleteAllRpimRpaSustainabilityRecords() { rpimRpaSustainabilityDao.deleteMany(emptyBsonDocument); }
    
    public List<RpimRpaSustainability> getRpimRpaSustainabilityCodes() {
        return rpimRpaSustainabilityDao.findAll();
    }

    public void deleteAllRpimRpaTypeRecords() { rpimRpaTypeDao.deleteMany(emptyBsonDocument); }
    
    public List<RpimRpaType> getRpimRpaTypeCodes() {
        return rpimRpaTypeDao.findAll();
    }
    
    public void deleteAllRpimAssetReviewTypeRecords() {
        rpimAssetReviewTypeDao.deleteMany(emptyBsonDocument);
    }
    
    public List<RpimAssetReviewType> getAllRpimAssetReviewType() {
        return rpimAssetReviewTypeDao.findAll();
    }

    public void deleteDmisIdRecords(List<String> dmisIdList) {
        dmisIdDao.deleteDmisIdRecords(dmisIdList);
    }
}
