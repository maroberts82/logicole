package logicole.gateway.services.realproperty;

import logicole.common.datamodels.DataUploadObject;
import logicole.common.datamodels.realproperty.staging.EFacilityMigrationContent;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.common.FileProcessorMDB;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.TextMessage;
import java.io.IOException;
import java.util.List;

@MessageDriven(name = "AuthoritativeDataManagerMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/AuthoritativeDataManager_Request"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "NonDurable"),
        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "AuthoritativeDataManager_Request"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "AuthoritativeDataManager_Request"),})

public class AuthoritativeDataManagerMDB extends FileProcessorMDB {

    @Inject
    private AuthoritativeDataService authoritativeDataService;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private ILogger logger;
    @Inject
    private DataloadService dataloadService;

    private static final String JMS_TYPE_RPIM_ADA_COMPLIANCE = "RpimAdaCompliance";
    private static final String JMS_TYPE_RPIM_ADDRESS_STREET_POST_DIR = "RpimAddressStreetPostDirection";
    private static final String JMS_TYPE_RPIM_ADDRESS_STREET_TYPE = "RpimAddressStreetType";
    private static final String JMS_TYPE_RPIM_ASSET_REVIEW_TYPE = "RpimAssetReviewType";
    private static final String JMS_TYPE_RPIM_COMMAND_CLAIMANT = "RpimCommandClaimant";
    private static final String JMS_TYPE_RPIM_CONSTRUCTION_MATERIAL = "RpimConstructionMaterial";
    private static final String JMS_TYPE_RPIM_EPA_REGION = "RpimEpaRegion";
    private static final String JMS_TYPE_RPIM_FUNCTIONAL_CAPABILITY = "RpimFunctionalCapability";
    private static final String JMS_TYPE_RPIM_GSA_REGION = "RpimGsaRegion";
    private static final String JMS_TYPE_RPIM_HISTORIC_STATUS = "RpimHistoricStatus";
    private static final String JMS_TYPE_RPIM_INSTALLATION_OPERATIONAL_STATUS = "RpimInstallationOperationalStatus";
    private static final String JMS_TYPE_RPIM_METRO_STATISTICAL_AREA = "RpimMetroStatisticalArea";
    private static final String JMS_TYPE_RPIM_ORGANIZATION_CODE = "RpimOrganizationCode";
    private static final String JMS_TYPE_RPIM_REIMBURSABLE_AGREEMENT_SUPPORT = "RpimReimbursableAgreementSupport";
    private static final String JMS_TYPE_RPIM_REPORTING_COMPONENT = "RpimReportingComponent";
    private static final String JMS_TYPE_RPIM_RPA_INTEREST_TYPE = "RpimRpaInterestType";
    private static final String JMS_TYPE_RPIM_RPA_OPERATIONAL_STATUS = "RpimRpaOperationalStatus";
    private static final String JMS_TYPE_RPIM_RPA_SUSTAINABILITY = "RpimRpaSustainability";
    private static final String JMS_TYPE_RPIM_RPA_TYPE = "RpimRpaType";
    private static final String JMS_TYPE_RPIM_SITE_OPERATIONAL_STATUS = "RpimSiteOperationalStatus";
    private static final String JMS_TYPE_RPIM_UNIT_OF_MEASURE_CODE = "RpimUnitOfMeasureCode";

    private static final String RPIM_ADA_COMPLIANCE_RECORD_NAME = "RpimAdaComplianceRecord";
    private static final String RPIM_ADDRESS_STREET_POST_DIRECTION_RECORD_NAME = "RpimAddressStreetPostDirectionRecord";
    private static final String RPIM_ADDRESS_STREET_TYPE_RECORD_NAME = "RpimAddressStreetTypeRecord";
    private static final String RPIM_ASSET_REVIEW_TYPE_RECORD_NAME = "RpimAssetReviewTypeRecord";
    private static final String RPIM_COMMAND_CLAIMANT_RECORD_NAME = "RpimCommandClaimantRecord";
    private static final String RPIM_CONSTRUCTION_MATERIAL_RECORD_NAME = "RpimConstructionMaterialRecord";
    private static final String RPIM_EPA_REGION_RECORD_NAME = "RpimEpaRegionRecord";
    private static final String RPIM_FUNCTIONAL_CAPABILITY_RECORD_NAME = "RpimFunctionalCapabilityRecord";
    private static final String RPIM_GSA_REGION_RECORD_NAME = "RpimGsaRegionRecord";
    private static final String RPIM_HISTORIC_STATUS_RECORD_NAME = "RpimHistoricStatusRecord";
    private static final String RPIM_INSTALLATION_OPERATIONAL_STATUS_RECORD_NAME = "RpimInstallationOperationalStatusRecord";
    private static final String RPIM_METRO_STATISTICAL_AREA_RECORD_NAME = "RpimMetroStatisticalAreaRecord";
    private static final String RPIM_ORGANIZATION_CODE_RECORD_NAME = "RpimOrganizationCodeRecord";
    private static final String RPIM_REIMBURSABLE_AGREEMENT_SUPPORT_RECORD_NAME = "RpimReimbursableAgreementSupportRecord";
    private static final String RPIM_REPORTING_COMPONENT_RECORD_NAME = "RpimReportingComponentRecord";
    private static final String RPIM_RPA_INTEREST_TYPE_RECORD_NAME = "RpimRpaInterestTypeRecord";
    private static final String RPIM_RPA_OPERATIONAL_STATUS_RECORD_NAME = "RpimRpaOperationalStatusRecord";
    private static final String RPIM_RPA_SUSTAINABILITY_RECORD_NAME = "RpimRpaSustainabilityRecord";
    private static final String RPIM_RPA_TYPE_RECORD_NAME = "RpimRpaTypeRecord";
    private static final String RPIM_SITE_OPERATIONAL_STATUS_RECORD_NAME = "RpimSiteOperationalStatusRecord";
    private static final String RPIM_UNIT_OF_MEASURE_CODE_RECORD_NAME = "RpimUnitOfMeasureCodeRecord";

    public static final String JMS_TYPE_LOAD_FAC_REQUEST = "loadFacilityFromDmlssRequest";

    @Override
    protected void processMessage(Message message) {

        String jmsType = determineJmsType(message);

        try {
            //TODO Consider using Constants for the jmsTypes
            String name = null;
            switch (jmsType) {
                case "RpimInstallationFile":
                    name = "RpimInstallationRecord";
                    break;
                case "RpimSiteFile":
                    name = "RpimSiteRecord";
                    break;
                case "RpimAssetFile":
                    name = "RpimAssetRecord";
                    break;
                case "RpimAcquisition":
                    name = "RpimAcquisitionRecord";
                    break;
                case "RpimAllocation":
                    name = "RpimAllocationRecord";
                    break;
                case "RpimAssetReview":
                    name = "RpimAssetReviewRecord";
                    break;
                case "RpimConfiguration":
                    name = "RpimConfigurationRecord";
                    break;
                case "RpimFacility":
                    name = "RpimFacilityRecord";
                    break;
                case "DmisId":
                    name = "DmisIdRecord";
                    break;
                case JMS_TYPE_RPIM_ADA_COMPLIANCE:
                    authoritativeDataService.deleteAllRpimAdaComplianceRecords();
                    name = RPIM_ADA_COMPLIANCE_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_ADDRESS_STREET_POST_DIR:
                    authoritativeDataService.deleteAllAddressStreetPostDirectionRecords();
                    name = RPIM_ADDRESS_STREET_POST_DIRECTION_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_ADDRESS_STREET_TYPE:
                    authoritativeDataService.deleteAllRpimAddressStreetTypeRecords();
                    name = RPIM_ADDRESS_STREET_TYPE_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_ASSET_REVIEW_TYPE:
                    authoritativeDataService.deleteAllRpimAssetReviewTypeRecords();
                    name = RPIM_ASSET_REVIEW_TYPE_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_COMMAND_CLAIMANT:
                    authoritativeDataService.deleteAllRpimCommandClaimantRecords();
                    name = RPIM_COMMAND_CLAIMANT_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_CONSTRUCTION_MATERIAL:
                    authoritativeDataService.deleteAllRpimConstructionMaterialRecords();
                    name = RPIM_CONSTRUCTION_MATERIAL_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_EPA_REGION:
                    authoritativeDataService.deleteAllRpimEpaRegionRecords();
                    name = RPIM_EPA_REGION_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_FUNCTIONAL_CAPABILITY:
                    authoritativeDataService.deleteAllRpimFunctionalCapabilityRecords();
                    name = RPIM_FUNCTIONAL_CAPABILITY_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_GSA_REGION:
                    authoritativeDataService.deleteAllGsaRegionRecords();
                    name = RPIM_GSA_REGION_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_HISTORIC_STATUS:
                    authoritativeDataService.deleteAllRpimHistoricStatusRecords();
                    name = RPIM_HISTORIC_STATUS_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_INSTALLATION_OPERATIONAL_STATUS:
                    authoritativeDataService.deleteAllRpimInstallationOperationalStatusCodes();
                    name = RPIM_INSTALLATION_OPERATIONAL_STATUS_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_METRO_STATISTICAL_AREA:
                    authoritativeDataService.deleteAllRpimMetroStatisticalAreaRecords();
                    name = RPIM_METRO_STATISTICAL_AREA_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_ORGANIZATION_CODE:
                    authoritativeDataService.deleteAllRpimOrgnizationCodeRecords();
                    name = RPIM_ORGANIZATION_CODE_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_REIMBURSABLE_AGREEMENT_SUPPORT:
                    authoritativeDataService.deleteAllRpimReimbursableAgreementSupportRecords();
                    name = RPIM_REIMBURSABLE_AGREEMENT_SUPPORT_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_REPORTING_COMPONENT:
                    authoritativeDataService.deleteAllRpimReportingComponentRecords();
                    name = RPIM_REPORTING_COMPONENT_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_RPA_INTEREST_TYPE:
                    authoritativeDataService.deleteAllRpimRpaInterestTypeRecords();
                    name = RPIM_RPA_INTEREST_TYPE_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_RPA_OPERATIONAL_STATUS:
                    authoritativeDataService.deleteAllRpimRpaOperationalStatusRecords();
                    name = RPIM_RPA_OPERATIONAL_STATUS_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_RPA_SUSTAINABILITY:
                    authoritativeDataService.deleteAllRpimRpaSustainabilityRecords();
                    name = RPIM_RPA_SUSTAINABILITY_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_RPA_TYPE:
                    authoritativeDataService.deleteAllRpimRpaTypeRecords();
                    name = RPIM_RPA_TYPE_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_SITE_OPERATIONAL_STATUS:
                    authoritativeDataService.deleteAllRpimSiteOperationalStatusRecords();
                    name = RPIM_SITE_OPERATIONAL_STATUS_RECORD_NAME;
                    break;
                case JMS_TYPE_RPIM_UNIT_OF_MEASURE_CODE:
                    authoritativeDataService.deleteAllRpimUnitOfMeasureCodeRecords();
                    name = RPIM_UNIT_OF_MEASURE_CODE_RECORD_NAME;
                    break;
                case JMS_TYPE_LOAD_FAC_REQUEST:
                    name = "LoadFacility";
                    break;
                case "DataImport":
                    name = "DataImport";
                    break;
                default:
                    throw new ApplicationException("Unable to process. Unrecognized file type encountered:  " + jmsType);
            }

            if (name == "DataImport") {
                processRecord(message);
            } else if (name == "LoadFacility") {
                processFacility(message);
            } else {
                if (name.equals("DmisIdRecord")) {
                    List<String> dmisIds = sendToQueueDmisIds(name, message, "AuthoritativeDataManager_Request");
                    if (dmisIds != null && dmisIds.size() > 0) {
                        authoritativeDataService.deleteDmisIdRecords(dmisIds);
                    }
                } else {
                    sendToQueue(name, message, "AuthoritativeDataManager_Request");
                }
            }
        } catch (ApplicationException e) {
            logger.error(e.getMessage());
        }
    }

    @Override
    public void processRecord(Message message) throws ApplicationException {
        try {
            TextMessage textMessage = (TextMessage) message;
            String messageText = textMessage.getText();
            DataUploadObject dataUploadObject = jsonUtil.deserialize(messageText, DataUploadObject.class);
            authoritativeDataService.processRpimData(dataUploadObject);
        } catch (JMSException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void processFacility(Message message) throws ApplicationException {
        try {
            TextMessage textMessage = (TextMessage) message;
            String[] parts = textMessage.getText().split(":");

            String dodaac = parts[0];
            EFacilityMigrationContent facilityMigrationContent = Enum.valueOf(EFacilityMigrationContent.class, parts[1]);
            dataloadService.processLoadFacilityRequest(dodaac, facilityMigrationContent);
        } catch (JMSException e) {
            throw new RuntimeException(e);
        }
    }
}
