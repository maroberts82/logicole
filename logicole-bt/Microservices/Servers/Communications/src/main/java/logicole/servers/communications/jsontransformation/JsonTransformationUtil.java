package logicole.servers.communications.jsontransformation;

import com.bazaarvoice.jolt.Chainr;
import com.bazaarvoice.jolt.JsonUtils;
import com.bazaarvoice.jolt.exception.JsonUnmarshalException;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.FileUtil;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class JsonTransformationUtil {
    public static final String AUTH_TOKEN_SPEC = "TransformationSpecs/AuthTokenTransformationSpec.jolt";
    public static final String RP_DATA_SYNC_RESPONSE_SPEC =
        "TransformationSpecs/RealPropertyDataSyncResponseTransformationSpec.jolt";
    public static final String BASE_DMLSS_REST_RESPONSE_SPEC =
        "TransformationSpecs/BaseDmlssRestResponseTransformationSpec.jolt";
    public static final String EQUIPMENT_REQUEST_SYNC_RESPONSE_SPEC =
        "TransformationSpecs/EquipmentRequestSyncResponseTransformationSpec.jolt";
    public static final String FACILITY_TO_STAGING_FACILITY_SPEC =
        "TransformationSpecs/FacilityToStagingFacilityTransformationSpec.jolt";
    public static final String FACILITY_ALLOCATION_TO_STAGING_FACILITY_ALLOCATION_SPEC =
        "TransformationSpecs/FacilityAllocationToStagingFacilityAllocationTransformationSpec.jolt";
    public static final String FACILITY_CONFIGURATION_TO_STAGING_FACILITY_CONFIGURATION_SPEC =
        "TransformationSpecs/FacilityConfigurationToStagingFacilityConfigurationTransformationSpec.jolt";
    public static final String FACILITY_OCCUPANCY_TO_STAGING_FACILITY_OCCUPANCY_SPEC =
        "TransformationSpecs/FacilityOccupancyToStagingFacilityOccupancyTransformationSpec.jolt";
    public static final String FACILITY_REVIEW_TO_STAGING_FACILITY_REVIEW_SPEC =
        "TransformationSpecs/FacilityReviewToStagingFacilityReviewTransformationSpec.jolt";
    public static final String FACILITY_FUNCTION_TO_STAGING_FACILITY_FUNCTION_SPEC =
        "TransformationSpecs/FacilityFunctionToStagingFacilityFunctionTransformationSpec.jolt";
    public static final String FACILITY_PERMIT_TO_STAGING_FACILITY_PERMIT_SPEC =
        "TransformationSpecs/FacilityPermitToStagingFacilityPermitTransformationSpec.jolt";
    public static final String FACILITY_MEASUREMENT_TO_STAGING_FACILITY_MEASUREMENT_SPEC =
        "TransformationSpecs/FacilityMeasurementToStagingFacilityMeasurementTransformationSpec.jolt";
    public static final String INSTALLATION_TO_STAGING_INSTALLATION_SPEC =
        "TransformationSpecs/InstallationToStagingInstallationTransformationSpec.jolt";
    public static final String SITE_TO_STAGING_SITE_SPEC =
        "TransformationSpecs/SiteToStagingSiteTransformationSpec.jolt";
    public static final String REMOVE_MAXIMO_TAGS_WITH_NULL_VALUE_SPEC =
        "TransformationSpecs/RemoveMaximoTagsWithNullValue";

    @Inject
    private ILogger logger;
    @Inject
    private FileUtil fileUtil;

    public String transformJsonString(String inputJsonString, String transformationSpec) throws ApplicationException {
        String specString;
        Object transformedJson;

        try {
            specString = fileUtil.getClasspathFileString(transformationSpec);

            List authTokenSpec = JsonUtils.jsonToList(specString);
            Chainr chainr = Chainr.fromSpec(authTokenSpec);
            Object inputJson = JsonUtils.jsonToObject(inputJsonString);
            transformedJson = chainr.transform(inputJson);
        } catch (IOException e) {
            throw new ApplicationException("Could not load " + transformationSpec + " from class path", e);
        } catch (JsonUnmarshalException e) {
            throw new ApplicationException("Invalid input JSON", e);
        }

        return JsonUtils.toJsonString(transformedJson);
    }

    public String transformWithSubstituteDefaultValues(String inputJsonString,
                                                       String transformationSpec,
                                                       Map<String, String> defaultSubstitutionValues) throws ApplicationException {
        String substitutionKey;
        String substitutionVal;
        String specString;
        Object transformedJson;

        try {
            specString = fileUtil.getClasspathFileString(transformationSpec);

            if (defaultSubstitutionValues != null) {
                for (Map.Entry<String, String> entry : defaultSubstitutionValues.entrySet()) {
                    substitutionKey = entry.getKey();
                    substitutionVal = entry.getValue();

                    specString = specString.replaceAll("%%" + substitutionKey + "%%", substitutionVal);
                }
            }

            List authTokenSpec = JsonUtils.jsonToList(specString);
            Chainr chainr = Chainr.fromSpec(authTokenSpec);
            Object inputJson = JsonUtils.jsonToObject(inputJsonString);
            transformedJson = chainr.transform(inputJson);
        } catch (IOException e) {
            throw new ApplicationException("Could not load " + transformationSpec + " from class path", e);
        } catch (JsonUnmarshalException e) {
            throw new ApplicationException("Invalid input JSON", e);
        }

        logger.info(JsonUtils.toJsonString(transformedJson));

        return JsonUtils.toJsonString(transformedJson);
    }
}