package logicole.servers.communications.business;

import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyType;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.InstallationTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.SiteTranslationWrapper;
import logicole.common.datamodels.communications.transmitproperty.BaseDmlssRestResponse;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;
import logicole.common.datamodels.realproperty.facility.FacilityReview;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.jsontransformation.JsonTransformationUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class CommunicationsDataSyncTranslationManager extends BaseManager {

    public static final String TRANSLATION_ERROR_FINISHING_MESSAGE = ") failed. Exception = ";
    private static final String SITE_DODAAC = "siteDodaac";

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private JsonTransformationUtil jsonTransformationUtil;
    @Inject
    private CommunicationsAdminManager communicationsAdminManager;
    @Inject
    private CommunicationsDataSyncTransmitManager communicationsDataSyncTransmitManager;

    public String translateFacilityForDataSync(FacilityTranslationWrapper facilityTranslationWrapper)
        throws ApplicationException {
        Map<String, String> substitutionValues = new HashMap<>();
        String stagingFacilityJson = null;
        String facilityJson = null;

        try {
            facilityJson = jsonUtil.serialize(facilityTranslationWrapper.facility);

            substitutionValues.put("categoryCode", facilityTranslationWrapper.categoryCode.code);
            substitutionValues.put("categoryCodeName", facilityTranslationWrapper.categoryCode.name);
            substitutionValues.put("categoryCodeServiceAgency", facilityTranslationWrapper.categoryCode.serviceAgencyCode);
            substitutionValues.put("rpaDesignCategoryCode", facilityTranslationWrapper.rpaCategoryCode.code);
            substitutionValues.put("rpaDesignCategoryName", facilityTranslationWrapper.rpaCategoryCode.name);
            substitutionValues.put("rpaDesignCategoryServiceBranch", facilityTranslationWrapper.rpaCategoryCode.serviceAgencyCode);

            stagingFacilityJson = jsonTransformationUtil.transformWithSubstituteDefaultValues(facilityJson,
                JsonTransformationUtil.FACILITY_TO_STAGING_FACILITY_SPEC,
                substitutionValues);
        } catch (IOException | ApplicationException ex) {
            processTranslationException(
                facilityTranslationWrapper.imageData,
                facilityTranslationWrapper.facility.siteDodaac,
                facilityTranslationWrapper.facility.getId(),
                ERealPropertyType.FACILITY,
                facilityTranslationWrapper.action,
                ex);

            throw new ApplicationException("Error translating Facility for data sync.", ex);
        }

        return stagingFacilityJson;
    }

    public String translateFacilityAllocationForDataSync(FacilityAllocation facilityAllocation,
                                                         CategoryCode categoryCode,
                                                         Facility relatedFacility,
                                                         ImageData imageData,
                                                         ERealPropertyAction action)
        throws ApplicationException {
        Map<String, String> substitutionValues = new HashMap<>();
        String stagingFacilityAllocationJson = null;
        String facilityAllocationJson = null;

        try {
            facilityAllocationJson = jsonUtil.serialize(facilityAllocation);

            substitutionValues.put("categoryCode", categoryCode.code);
            substitutionValues.put("categoryCodeName", categoryCode.name);
            substitutionValues.put("categoryCodeServiceAgency", categoryCode.serviceAgencyCode);
            substitutionValues = addRelatedFacilityInfo(substitutionValues, relatedFacility);

            stagingFacilityAllocationJson = jsonTransformationUtil.transformWithSubstituteDefaultValues(
                facilityAllocationJson,
                JsonTransformationUtil.FACILITY_ALLOCATION_TO_STAGING_FACILITY_ALLOCATION_SPEC,
                substitutionValues);
        } catch (IOException | ApplicationException ex) {
            processTranslationException(imageData,
                relatedFacility.siteDodaac,
                facilityAllocation.getId(),
                ERealPropertyType.FACILITY_ALLOCATION,
                action,
                ex);

            throw new ApplicationException("Error translating Facility Allocation for data sync.", ex);
        }

        return stagingFacilityAllocationJson;
    }

    public String translateFacilityConfigurationForDataSync(FacilityConfiguration facilityConfiguration,
                                                            CategoryCode categoryCode,
                                                            Facility relatedFacility,
                                                            ImageData imageData,
                                                            ERealPropertyAction action)
        throws ApplicationException {
        Map<String, String> substitutionValues = new HashMap<>();
        String stagingFacilityConfigurationJson = null;
        String facilityConfigurationJson = null;

        try {
            facilityConfigurationJson = jsonUtil.serialize(facilityConfiguration);

            substitutionValues.put("designCategoryCode", ((categoryCode.code != null) ? categoryCode.code : ""));
            substitutionValues.put("designCategoryCodeName", ((categoryCode.name != null) ?  categoryCode.name : ""));
            substitutionValues.put("designCatCodeServiceAgency",
                ((categoryCode.serviceAgencyCode != null) ? categoryCode.serviceAgencyCode : ""));
            substitutionValues = addRelatedFacilityInfo(substitutionValues, relatedFacility);

            stagingFacilityConfigurationJson = jsonTransformationUtil.transformWithSubstituteDefaultValues(
                facilityConfigurationJson,
                JsonTransformationUtil.FACILITY_CONFIGURATION_TO_STAGING_FACILITY_CONFIGURATION_SPEC,
                substitutionValues);
        } catch (IOException | ApplicationException ex) {
            processTranslationException(imageData,
                relatedFacility.siteDodaac,
                facilityConfiguration.getId(),
                ERealPropertyType.FACILITY_CONFIGURATION,
                action,
                ex);

            throw new ApplicationException("Error translating Facility Configuration for data sync.", ex);
        }

        return stagingFacilityConfigurationJson;
    }

    public String translateFacilityOccupancyForDataSync(FacilityOccupancy facilityOccupancy,
                                                        Facility relatedFacility,
                                                        ImageData imageData,
                                                        ERealPropertyAction action)
        throws ApplicationException {
        Map<String, String> substitutionValues = new HashMap<>();
        String stagingFacilityOccupancyJson = null;
        String facilityOccupancyJson = null;

        try {
            facilityOccupancyJson = jsonUtil.serialize(facilityOccupancy);

            substitutionValues = addRelatedFacilityInfo(substitutionValues, relatedFacility);

            stagingFacilityOccupancyJson = jsonTransformationUtil.transformWithSubstituteDefaultValues(
                facilityOccupancyJson,
                JsonTransformationUtil.FACILITY_OCCUPANCY_TO_STAGING_FACILITY_OCCUPANCY_SPEC,
                substitutionValues);
        } catch (IOException | ApplicationException ex) {
            processTranslationException(imageData,
                relatedFacility.siteDodaac,
                facilityOccupancy.getId(),
                ERealPropertyType.FACILITY_OCCUPANCY,
                action,
                ex);

            throw new ApplicationException("Error translating Facility Occupancy for data sync.", ex);
        }

        return stagingFacilityOccupancyJson;
    }

    public String translateFacilityReviewForDataSync(FacilityReview facilityReview,
                                                     Facility relatedFacility,
                                                     ImageData imageData,
                                                     ERealPropertyAction action)
        throws ApplicationException {
        Map<String, String> substitutionValues = new HashMap<>();
        String stagingFacilityReviewJson = null;
        String facilityReviewJson = null;

        try {
            facilityReviewJson = jsonUtil.serialize(facilityReview);

            substitutionValues = addRelatedFacilityInfo(substitutionValues, relatedFacility);

            stagingFacilityReviewJson = jsonTransformationUtil.transformWithSubstituteDefaultValues(
                facilityReviewJson,
                JsonTransformationUtil.FACILITY_REVIEW_TO_STAGING_FACILITY_REVIEW_SPEC,
                substitutionValues);
        } catch (IOException | ApplicationException ex) {
            processTranslationException(imageData,
                relatedFacility.siteDodaac,
                facilityReview.getId(),
                ERealPropertyType.FACILITY_REVIEW,
                action,
                ex);

            throw new ApplicationException("Error translating Facility Review for data sync.", ex);
        }

        return stagingFacilityReviewJson;
    }

    public String translateFacilityFunctionForDataSync(FacilityFunction facilityFunction,
                                                       CategoryCode categoryCode,
                                                       Facility relatedFacility,
                                                       ImageData imageData,
                                                       ERealPropertyAction action)
        throws ApplicationException {
        Map<String, String> substitutionValues = new HashMap<>();
        String stagingFacilityFunctionJson = null;
        String facilityFunctionsJson = null;

        try {
            facilityFunctionsJson = jsonUtil.serialize(facilityFunction);

            substitutionValues.put("functionalCategoryCode", ((categoryCode.code != null) ? categoryCode.code : ""));
            substitutionValues.put("functionalCategoryCodeName",
                ((categoryCode.name != null) ?  categoryCode.name : ""));
            substitutionValues.put("functionalCatCodeServiceAgency",
                ((categoryCode.serviceAgencyCode != null) ? categoryCode.serviceAgencyCode : ""));
            substitutionValues = addRelatedFacilityInfo(substitutionValues, relatedFacility);

            stagingFacilityFunctionJson = jsonTransformationUtil.transformWithSubstituteDefaultValues(
                facilityFunctionsJson,
                JsonTransformationUtil.FACILITY_FUNCTION_TO_STAGING_FACILITY_FUNCTION_SPEC,
                substitutionValues);
        } catch (IOException | ApplicationException ex) {
            processTranslationException(imageData,
                relatedFacility.siteDodaac,
                facilityFunction.getId(),
                ERealPropertyType.FACILITY_FUNCTION,
                action,
                ex);

            throw new ApplicationException("Error translating Facility Function for data sync.", ex);
        }

        return stagingFacilityFunctionJson;
    }

    public String translateFacilityPermitForDataSync(FacilityPermit facilityPermit,
                                                     Facility relatedFacility,
                                                     ImageData imageData,
                                                     ERealPropertyAction action) throws ApplicationException {
        Map<String, String> substitutionValues = new HashMap<>();
        String stagingFacilityPermitJson = null;
        String facilityPermitJson = null;

        try {
            facilityPermitJson = jsonUtil.serialize(facilityPermit);

            substitutionValues = addRelatedFacilityInfo(substitutionValues, relatedFacility);

            stagingFacilityPermitJson = jsonTransformationUtil.transformWithSubstituteDefaultValues(
                facilityPermitJson,
                JsonTransformationUtil.FACILITY_PERMIT_TO_STAGING_FACILITY_PERMIT_SPEC,
                substitutionValues);
        } catch (IOException | ApplicationException ex) {
            processTranslationException(imageData, relatedFacility.siteDodaac, facilityPermit.getId(), ERealPropertyType.FACILITY_PERMIT, action, ex);

            throw new ApplicationException("Error translating Facility Permit for data sync.", ex);
        }

        return stagingFacilityPermitJson;
    }

    public String translateFacilityMeasurementForDataSync(FacilityMeasurement facilityMeasurement,
                                                          CategoryCode categoryCode,
                                                          Facility relatedFacility,
                                                          ImageData imageData,
                                                          ERealPropertyAction action)
        throws ApplicationException {
        Map<String, String> substitutionValues = new HashMap<>();
        String stagingFacilityMeasurementJson = null;
        String facilityMeasurementJson = null;
        String variableMeasurementData = "secondaryMeasurementData";
        ERealPropertyType determinedType =
            (StringUtil.safeToUppercase(facilityMeasurement.measurementTypeRef.name).contains("PRIMARY"))
                ? ERealPropertyType.FACILITY_MEASUREMENT_PRIMARY
                : ERealPropertyType.FACILITY_MEASUREMENT_SECONDARY;

        if (StringUtil.isEmptyOrNull(categoryCode.uom2Code) && !StringUtil.isEmptyOrNull(categoryCode.uom3Code)) {
            variableMeasurementData = "tertiaryMeasurementData";
        }

        try {
            facilityMeasurementJson = jsonUtil.serialize(facilityMeasurement);

            substitutionValues.put("variableMeasurementData", variableMeasurementData);

            substitutionValues = addRelatedFacilityInfo(substitutionValues, relatedFacility);

            stagingFacilityMeasurementJson = jsonTransformationUtil.transformWithSubstituteDefaultValues(
                facilityMeasurementJson,
                JsonTransformationUtil.FACILITY_MEASUREMENT_TO_STAGING_FACILITY_MEASUREMENT_SPEC,
                substitutionValues);
        } catch (IOException | ApplicationException ex) {
            processTranslationException(imageData,
                relatedFacility.siteDodaac,
                facilityMeasurement.getId(),
                determinedType,
                action,
                ex);

            throw new ApplicationException("Error translating Facility Measurement for data sync.", ex);
        }

        return stagingFacilityMeasurementJson;
    }

    public String translateInstallationForDataSync(InstallationTranslationWrapper installationTranslationWrapper)
        throws ApplicationException {

        Map<String, String> substitutionValues = new HashMap<>();
        String stagingInstallationJson = null;
        String installationJson = null;

        try {
            installationJson = jsonUtil.serialize(installationTranslationWrapper.installationWrapper.installation);

            substitutionValues.put(SITE_DODAAC, installationTranslationWrapper.installationWrapper.dodaac);

            stagingInstallationJson = jsonTransformationUtil.transformWithSubstituteDefaultValues(
                installationJson,
                JsonTransformationUtil.INSTALLATION_TO_STAGING_INSTALLATION_SPEC,
                substitutionValues);
        } catch (IOException | ApplicationException ex) {
            processTranslationException(installationTranslationWrapper.imageData,
                installationTranslationWrapper.installationWrapper.dodaac,
                installationTranslationWrapper.installationWrapper.installation.getId(),
                ERealPropertyType.INSTALLATION,
                installationTranslationWrapper.installationWrapper.action,
                ex);

            throw new ApplicationException("Error translating Installation for data sync.", ex);
        }

        return stagingInstallationJson;
    }

    public String translateSiteForDataSync(SiteTranslationWrapper siteTranslationWrapper)
        throws ApplicationException {

        Map<String, String> substitutionValues = new HashMap<>();
        String stagingSiteJson = null;
        String siteJson = null;

        try {
            siteJson = jsonUtil.serialize(siteTranslationWrapper.siteWrapper.site);

            substitutionValues.put(SITE_DODAAC, siteTranslationWrapper.siteWrapper.dodaac);
            substitutionValues.put("installationName", siteTranslationWrapper.siteWrapper.installationName);
            substitutionValues.put("installationCode", siteTranslationWrapper.siteWrapper.installationCode);

            stagingSiteJson = jsonTransformationUtil.transformWithSubstituteDefaultValues(
                siteJson,
                JsonTransformationUtil.SITE_TO_STAGING_SITE_SPEC,
                substitutionValues);
        } catch (IOException | ApplicationException ex) {
            processTranslationException(siteTranslationWrapper.imageData,
                siteTranslationWrapper.siteWrapper.dodaac,
                siteTranslationWrapper.siteWrapper.site.getId(),
                ERealPropertyType.SITE,
                siteTranslationWrapper.siteWrapper.action,
                ex);

            throw new ApplicationException("Error translating Site for data sync.", ex);
        }

        return stagingSiteJson;
    }

    private Map<String, String> addRelatedFacilityInfo(Map<String, String> substitutionMap, Facility relatedFacility) {
        substitutionMap.put(SITE_DODAAC, relatedFacility.siteDodaac);
        substitutionMap.put("dmlssFacilitySerial", relatedFacility.dmlssFacilitySerial.toString());
        substitutionMap.put("rpsuid", ((relatedFacility.siteRef != null) ? relatedFacility.siteRef.rpsuid : ""));
        substitutionMap.put("facilityRpuid",
            ((relatedFacility.facilityRpuid != null) ? relatedFacility.facilityRpuid : ""));

        return substitutionMap;
    }

    public BaseDmlssRestResponse generateFailedBaseResponse(String dodaac,
                                                            String message,
                                                            String imageDataId) {
        BaseDmlssRestResponse baseDmlssRestResponse = new BaseDmlssRestResponse();

        baseDmlssRestResponse.dodaac = dodaac;
        baseDmlssRestResponse.message = message;
        baseDmlssRestResponse.responseStatus = "FAILED";
        baseDmlssRestResponse.receivedDate = EDateFormat.EDI_860.format(dateUtil.getCurrentUTCDate());
                 //new SimpleDateFormat("yyyy/MM/dd").format(dateUtil.getCurrentUTCDate());
        baseDmlssRestResponse.imageDataId = imageDataId;
        baseDmlssRestResponse.translationProcessCodeId =
            communicationsAdminManager.getProcessCodeByProcessCode(
                TranslationConstants.TRANSLATION_FORMAT_FAIL).getId();
        try {
            if (!StringUtil.isBlankOrNull(baseDmlssRestResponse.receivedDate)) {
                baseDmlssRestResponse.responseReceivedDate = new SimpleDateFormat("yyyy/MM/dd")
                        .parse(baseDmlssRestResponse.receivedDate);
            }
        } catch (ParseException e) {
            logger.error(String.format("Error converting received date - %s", e.getMessage()));
        }
        return baseDmlssRestResponse;
    }

    public void processTranslationException(ImageData imageData,
                                            String siteDodaac,
                                            String typeId,
                                            ERealPropertyType type,
                                            ERealPropertyAction action,
                                            Exception ex) {
        imageData = communicationsAdminManager.saveImageData(imageData);
        BaseDmlssRestResponse failedBaseResponse = generateFailedBaseResponse(siteDodaac,
            "Translation of " + type.toString() + " (id = "
                + typeId + TRANSLATION_ERROR_FINISHING_MESSAGE
                + ex.getMessage(),
            imageData.getId());

        communicationsDataSyncTransmitManager.queueBaseDmlssResponseResponse(imageData.responseUuid,
            type.toString(),
            type.name(),
            action.name(),
            siteDodaac,
            failedBaseResponse);
    }
}
