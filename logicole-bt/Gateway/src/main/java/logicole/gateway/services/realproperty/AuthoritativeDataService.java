package logicole.gateway.services.realproperty;

import logicole.apis.realproperty.IAuthoritativeDataMicroserviceApi;
import logicole.common.datamodels.DataUploadObject;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.realproperty.rpim.*;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.constants.StringConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.filemanager.FileManagerAdminService;
import logicole.gateway.services.user.UserService;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import java.io.IOException;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.jms.*;

@ApplicationScoped
public class AuthoritativeDataService extends BaseGatewayService<IAuthoritativeDataMicroserviceApi> {

    @Inject
    FileManagerAdminService fileManagerAdminService;

    @Inject
    UserService userService;

    public AuthoritativeDataService() {
        super("RealProperty");
    }

    @Inject
    private JMSContext jmsContext;

    public RpimAcquisition getRpimAcquisition(String rpuId) {
        return microservice.getRpimAcquisition(rpuId);
    }

    public List<RpimAllocation> getRpimAllocation(String rpuId) {
        return microservice.getRpimAllocation(rpuId);
    }

    public List<RpimAssetReview> getRpimAssetReview(String rpuId) {
        return microservice.getRpimAssetReview(rpuId);
    }

    public List<RpimConfiguration> getRpimConfiguration(String rpuId) {
        return microservice.getRpimConfiguration(rpuId);
    }

    public RpimFacility getRpimFacility(String rpuId) {
        return microservice.getRpimFacility(rpuId);
    }

    public RpimAsset getRpimAsset(String rpuid) throws ApplicationException {
        return microservice.getRpimAsset(rpuid);
    }

    public RpimGrant getRpimGrant(String rpuid) throws ApplicationException {
        return microservice.getRpimGrant(rpuid);
    }

    public RpimInstallation getRpimInstallation(String installationCode) throws ApplicationException {
        return microservice.getRpimInstallation(installationCode);
    }

    public RpimSite getRpimSite(String siteUid) throws ApplicationException {
        return microservice.getRpimSite(siteUid);
    }

    public void deleteAllAddressStreetPostDirectionRecords() {
        microservice.deleteAllRpimAddressStreetPostDirectionRecords();
    }

    public List<RpimAddressStreetPostDirection> getRpimAddressStreetPostDirectionCodes() {
        return microservice.getRpimAddressStreetPostDirectionCodes();
    }

    public void deleteAllRpimAddressStreetTypeRecords() {
        microservice.deleteAllRpimAddressStreetTypeRecords();
    }

    public List<RpimAddressStreetType> getRpimAddressStreetTypeCodes() {
        return microservice.getRpimAddressStreetTypeCodes();
    }

    public void deleteAllRpimConstructionMaterialRecords() {
        microservice.deleteAllRpimConstructionMaterialRecords();
    }

    public List<RpimConstructionMaterial> getRpimConstructionMaterialCodes() {
        return microservice.getRpimConstructionMaterialCodes();
    }

    public void deleteAllRpimFunctionalCapabilityRecords() {
        microservice.deleteAllRpimFunctionalCapabilityRecords();
    }

    public List<RpimFunctionalCapability> getRpimFunctionalCapabilityCodes() {
        return microservice.getRpimFunctionalCapabilityCodes();
    }

    public void deleteAllRpimHistoricStatusRecords() {
        microservice.deleteAllRpimHistoricStatusRecords();
    }

    public List<RpimHistoricStatus> getRpimHistoricStatusCodes() {
        return microservice.getRpimHistoricStatusCodes();
    }

    public void deleteAllRpimSiteOperationalStatusRecords() {
        microservice.deleteAllRpimSiteOperationalStatusRecords();
    }

    public List<RpimSiteOperationalStatus> getRpimSiteOperationalStatusCodes() {
        return microservice.getRpimSiteOperationalStatusCodes();
    }

    public void deleteAllRpimUnitOfMeasureCodeRecords() {
        microservice.deleteAllRpimUnitOfMeasureCodeRecords();
    }

    public List<RpimUnitOfMeasureCode> getRpimUnitOfMeasureCodes() {
        return microservice.getRpimUnitOfMeasureCodes();
    }

    public void deleteAllRpimOrgnizationCodeRecords() {
        microservice.deleteAllRpimOrganizationCodeRecords();
    }

    public List<RpimOrganizationCode> getRpimOrganizationCodes() {
        return microservice.getRpimOrganizationCodes();
    }

    public void deleteAllRpimReimbursableAgreementSupportRecords() {
        microservice.deleteAllRpimReimbursableAgreementSupportRecords();
    }

    public List<RpimReimbursableAgreementSupport> getRpimReimbursableAgreementSupportCodes() {
        return microservice.getRpimReimbursableAgreementSupportCodes();
    }

    public void deleteAllRpimRpaInterestTypeRecords() {
        microservice.deleteAllRpimRpaInterestTypeRecords();
    }

    public List<RpimRpaInterestType> getRpimRpaInterestTypeCodes() {
        return microservice.getRpimRpaInterestTypeCodes();
    }

    public void deleteAllRpimRpaOperationalStatusRecords() {
        microservice.deleteAllRpimRpaOperationalStatusRecords();
    }

    public List<RpimRpaOperationalStatus> getRpimRpaOperationalStatusCodes() {
        return microservice.getRpimRpaOperationalStatusCodes();
    }

    public void deleteAllRpimRpaSustainabilityRecords() {
        microservice.deleteAllRpimRpaSustainabilityRecords();
    }

    public List<RpimRpaSustainability> getRpimRpaSustainabilityCodes() {
        return microservice.getRpimRpaSustainabilityCodes();
    }

    public void deleteAllRpimRpaTypeRecords() {
        microservice.deleteAllRpimRpaTypeRecords();
    }

    public List<RpimRpaType> getRpimRpaTypeCodes() {
        return microservice.getRpimRpaTypeCodes();
    }

    public void deleteAllRpimEpaRegionRecords() {
        microservice.deleteAllRpimEpaRegionRecords();
    }

    public List<RpimEpaRegion> getRpimEpaRegionCodes() {
        return microservice.getRpimEpaRegionCodes();
    }

    public void deleteAllGsaRegionRecords() {
        microservice.deleteAllRpimGsaRegionRecords();
    }

    public List<RpimGsaRegion> getRpimGsaRegionCodes() {
        return microservice.getRpimGsaRegionCodes();
    }

    public void deleteAllRpimCommandClaimantRecords() {
        microservice.deleteAllRpimCommandClaimantRecords();
    }

    public List<RpimCommandClaimant> getRpimCommandClaimantCodes() {
        return microservice.getRpimCommandClaimantCodes();
    }

    public void deleteAllRpimMetroStatisticalAreaRecords() {
        microservice.deleteAllRpimMetroStatisticalAreaRecords();
    }

    public List<RpimMetroStatisticalArea> getRpimMetroStatisticalAreas() {
        return microservice.getRpimMetroStatisticalAreas();
    }

    public void deleteAllRpimReportingComponentRecords() {
        microservice.deleteAllRpimReportingComponentRecords();
    }

    public List<RpimReportingComponent> getRpimReportingComponents() {
        return microservice.getRpimReportingComponents();
    }

    public void deleteAllRpimInstallationOperationalStatusCodes() {
        microservice.deleteAllRpimInstallationOperationalStatusCodes();
        return;
    }

    public List<RpimInstallationOperationalStatus> getRpimInstallationOperationalStatusCodes() {
        return microservice.getRpimInstallationOperationalStatusCodes();
    }

    public void deleteAllRpimAdaComplianceRecords() {
        microservice.deleteAllRpimAdaComplianceRecords();
    }

    public List<RpimAdaCompliance> getRpimAdaComplianceCodes() {
        return microservice.getRpimAdaComplianceCodes();
    }

    public void deleteAllRpimAssetReviewTypeRecords() {
        microservice.deleteAllRpimAssetReviewTypeRecords();
    }

    public void deleteDmisIdRecords(List<String> dmisIdList) {
        microservice.deleteDmisIdRecords(dmisIdList);
    }

    public List<RpimAssetReviewType> getAllRpimAssetReviewType() {
        return microservice.getAllRpimAssetReviewType();
    }

    public String importRpimFile(String fileType, MultipartFormDataInput form) throws ApplicationException {
        Integer maxUploadSize = getMaxUploadSize();
        if (StringUtil.isEmptyOrNull(fileType) ||
                fileType.equals(StringConstants.UNDEFINED)) {
            throw new ApplicationException("No File Type defined. Please select a file type first.");
        }
        FileManager fileDetails = fileManagerAdminService.uploadManaged(form, maxUploadSize);

        Queue queue = jmsContext.createQueue("AuthoritativeDataManager_Request");
        String fileId = fileDetails.getId();
        TextMessage textMessage = jmsContext.createTextMessage(fileId);
        JMSProducer jmsProducer = jmsContext.createProducer();
        jmsProducer.setJMSType(fileType);
        jmsProducer.send(queue, textMessage);

        return "FileManager was successfully uploaded";
    }

    public String importRpimFile(String fileType,
                                 String fileId) throws ApplicationException, IOException, NoSuchFieldException, IllegalAccessException {

        byte[] fileContents = fileManagerAdminService.getFileContentsAsPrimitiveByte(fileId);
        FileManager fileInfo = fileManagerAdminService.getFileInfo(fileId);

        Boolean success = microservice.loadRpimFile(fileType, fileContents);

        UserProfile user = userService.getUserProfileById(fileInfo.uploadedBy);
        if (success) {
            //TODO - use the user profile to send an email that the file has completed
        } else {
            //TODO - use the user profile to send an email that there was an error uploading the file
        }

        fileManagerAdminService.removeFile(fileId);
        return "Successfully imported file.";
    }

    public String processRpimData(DataUploadObject uploadObject) throws ApplicationException {

        boolean success = microservice.processRpimData(uploadObject);
        if (success) {
            //TODO - use the user profile to send an email that the file has completed
        } else {
            //TODO - use the user profile to send an email that there was an error uploading the file
        }
        return "Successfully imported file.";
    }

    public boolean removeAttachment(String fileId) throws IOException {
        //This removes the file
        try {
            fileManagerAdminService.removeFile(fileId);
        } catch (FatalProcessingException | ApplicationException e) {
            throw new FatalProcessingException("Was not able to upload the file");
        }

        //TODO call the MicroService to remove the attachment from your data

        return true;
    }

    public Integer getMaxUploadSize() {
        return microservice.getMaxUploadSize();
    }

}
