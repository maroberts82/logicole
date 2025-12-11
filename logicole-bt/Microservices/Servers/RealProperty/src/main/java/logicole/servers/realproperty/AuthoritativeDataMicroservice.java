package logicole.servers.realproperty;

import logicole.apis.realproperty.IAuthoritativeDataMicroserviceApi;
import logicole.common.datamodels.DataUploadObject;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.realproperty.rpim.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.realproperty.business.*;

import java.io.IOException;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class AuthoritativeDataMicroservice extends Microservice implements IAuthoritativeDataMicroserviceApi {

    @Inject
    private LookUpDataManager lookUpDataManager;

    @Inject
    private AuthoritativeDataManager authoritativeDataManager;

    @Inject
    private FacilityManager facilityManager;

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = authoritativeDataManager;
    }

    public AuthoritativeDataMicroservice() {
        super("Real Property Authoritative Data");
    }

    @Override
    public Boolean loadRpimFile(String fileType, byte[] fileContents) throws IOException, ApplicationException, NoSuchFieldException, IllegalAccessException {
        return authoritativeDataManager.loadRpimFile(fileType, fileContents);
    }

    @Override
    public boolean processRpimData(DataUploadObject uploadObject) throws ApplicationException {
        return authoritativeDataManager.processRpimData(uploadObject);
    }

    @Override
    public Integer getMaxUploadSize() {
        return authoritativeDataManager.getMaxUploadSize();
    }

    @Override
    public RpimAcquisition getRpimAcquisition(String rpuId) {
        return authoritativeDataManager.getRpimAcquisition(rpuId);
    }

    @Override
    public List<RpimAllocation> getRpimAllocation(String rpuId) {
        return authoritativeDataManager.getRpimAllocation(rpuId);
    }

    @Override
    public RpimAsset getRpimAsset(String rpuid) throws ApplicationException {
        return authoritativeDataManager.getRpimAsset(rpuid);
    }

    @Override
    public RpimGrant getRpimGrant(String rpuid) throws ApplicationException {
        return authoritativeDataManager.getRpimGrant(rpuid);
    }

    @Override
    public List<RpimAssetReview> getRpimAssetReview(String rpuId) {
        return authoritativeDataManager.getRpimAssetReview(rpuId);
    }

    @Override
    public List<RpimConfiguration> getRpimConfiguration(String rpuId) {
        return authoritativeDataManager.getRpimConfiguration(rpuId);
    }

    @Override
    public RpimFacility getRpimFacility(String rpuId) {
        return authoritativeDataManager.getRpimFacility(rpuId);
    }

    @Override
    public RpimInstallation getRpimInstallation(String installationCode) throws ApplicationException {
        return authoritativeDataManager.getRpimInstallation(installationCode);
    }

    @Override
    public RpimSite getRpimSite(String siteUid) throws ApplicationException {
        return authoritativeDataManager.getRpimSite(siteUid);
    }

    // RPIM data

    @Override
    public void deleteAllRpimEpaRegionRecords() { authoritativeDataManager.deleteAllRpimEpaRegionRecords(); }
    
    @Override
    public List<RpimEpaRegion> getRpimEpaRegionCodes() {
        return authoritativeDataManager.getRpimEpaRegionCodes();
    }

    @Override
    public void deleteAllRpimGsaRegionRecords() { authoritativeDataManager.deleteAllRpimGsaRegionRecords(); }
    
    @Override
    public List<RpimGsaRegion> getRpimGsaRegionCodes() {
        return authoritativeDataManager.getRpimGsaRegionCodes();
    }

    @Override
    public void deleteAllRpimCommandClaimantRecords() {
        authoritativeDataManager.deleteAllRpimCommandClaimantRecords();
    }
    
    @Override
    public List<RpimCommandClaimant> getRpimCommandClaimantCodes() {
        return authoritativeDataManager.getRpimCommandClaimantCodes();
    }

    @Override
    public void deleteAllRpimMetroStatisticalAreaRecords() {
        authoritativeDataManager.deleteAllRpimMetroStatisticalAreaRecords();
    }
    
    @Override
    public List<RpimMetroStatisticalArea> getRpimMetroStatisticalAreas() {
        return authoritativeDataManager.getRpimMetroStatisticalAreas();
    }

    @Override
    public void deleteAllRpimReportingComponentRecords() { authoritativeDataManager.deleteAllRpimReportingComponentRecords(); }
    
    @Override
    public List<RpimReportingComponent> getRpimReportingComponents() {
        return authoritativeDataManager.getRpimReportingComponents();
    }

    @Override
    public void deleteAllRpimInstallationOperationalStatusCodes() {
        authoritativeDataManager.deleteAllInstallationOperationalStatusRecords();
        return;
    }
    
    @Override
    public List<RpimInstallationOperationalStatus> getRpimInstallationOperationalStatusCodes() {
        return authoritativeDataManager.getRpimInstallationOperationalStatusCodes();
    }

    @Override
    public void deleteAllRpimSiteOperationalStatusRecords() { authoritativeDataManager.deleteAllRpimSiteOperationalStatusRecords(); }
    
    @Override
    public List<RpimSiteOperationalStatus> getRpimSiteOperationalStatusCodes() {
        return authoritativeDataManager.getRpimSiteOperationalStatusCodes();
    }

    @Override
    public void deleteAllRpimUnitOfMeasureCodeRecords() { authoritativeDataManager.deleteAllRpimUnitOfMeasureCodeRecords(); }
    
    @Override
    public List<RpimUnitOfMeasureCode> getRpimUnitOfMeasureCodes() {
        return authoritativeDataManager.getRpimUnitOfMeasureCodes();
    }

    @Override
    public void deleteAllRpimOrganizationCodeRecords() {
        authoritativeDataManager.deleteAllRpimOrganizationCodeRecords();
    }
    
    @Override
    public List<RpimOrganizationCode> getRpimOrganizationCodes() {
        return authoritativeDataManager.getRpimOrganizationCodes();
    }

    // RPIM data
    
    @Override
    public void deleteAllRpimAdaComplianceRecords() {
        authoritativeDataManager.deleteAllRpimAdaComplianceRecords();
    }
    
    @Override
    public List<RpimAdaCompliance> getRpimAdaComplianceCodes() {
        return authoritativeDataManager.getRpimAdaComplianceCodes();
    }

    @Override
    public void deleteAllRpimAddressStreetPostDirectionRecords() {
        authoritativeDataManager.deleteAllRpimAddressStreetPostDirectionRecords();
    }
    
    @Override
    public List<RpimAddressStreetPostDirection> getRpimAddressStreetPostDirectionCodes() {
        return authoritativeDataManager.getRpimAddressStreetPostDirectionCodes();
    }

    @Override
    public void deleteAllRpimAddressStreetTypeRecords() {
        authoritativeDataManager.deleteAllRpimAddressStreetTypeRecords();
    }
    
    @Override
    public List<RpimAddressStreetType> getRpimAddressStreetTypeCodes() {
        return authoritativeDataManager.getRpimAddressStreetTypeCodes();
    }

    @Override
    public void deleteAllRpimConstructionMaterialRecords() {
        authoritativeDataManager.deleteAllRpimConstructionMaterialRecords();
    }
    
    @Override
    public List<RpimConstructionMaterial> getRpimConstructionMaterialCodes() {
        return authoritativeDataManager.getRpimConstructionMaterialCodes();
    }

    @Override
    public void deleteAllRpimFunctionalCapabilityRecords() {
        authoritativeDataManager.deleteAllRpimFunctionalCapabilityRecords();
    }
    
    @Override
    public List<RpimFunctionalCapability> getRpimFunctionalCapabilityCodes() {
        return authoritativeDataManager.getRpimFunctionalCapabilityCodes();
    }

    @Override
    public void deleteAllRpimHistoricStatusRecords() {
        authoritativeDataManager.deleteAllRpimHistoricStatusRecords();
    }
    
    @Override
    public List<RpimHistoricStatus> getRpimHistoricStatusCodes() {
        return authoritativeDataManager.getRpimHistoricStatusCodes();
    }

    @Override
    public void deleteAllRpimReimbursableAgreementSupportRecords() {
        authoritativeDataManager.deleteAllRpimReimbursableAgreementSupportRecords();
    }
    
    @Override
    public List<RpimReimbursableAgreementSupport> getRpimReimbursableAgreementSupportCodes() {
        return authoritativeDataManager.getRpimReimbursableAgreementSupportCodes();
    }

    @Override
    public void deleteAllRpimRpaInterestTypeRecords() { authoritativeDataManager.deleteAllRpimRpaInterestTypeRecords(); }
    
    @Override
    public List<RpimRpaInterestType> getRpimRpaInterestTypeCodes() {
        return authoritativeDataManager.getRpimRpaInterestTypeCodes();
    }

    @Override
    public void deleteAllRpimRpaOperationalStatusRecords() { authoritativeDataManager.deleteAllRpimRpaOperationalStatusRecords(); }
    
    @Override
    public List<RpimRpaOperationalStatus> getRpimRpaOperationalStatusCodes() {
        return authoritativeDataManager.getRpimRpaOperationalStatusCodes();
    }

    @Override
    public void deleteAllRpimRpaSustainabilityRecords() { authoritativeDataManager.deleteAllRpimRpaSustainabilityRecords(); }
    
    @Override
    public List<RpimRpaSustainability> getRpimRpaSustainabilityCodes() {
        return authoritativeDataManager.getRpimRpaSustainabilityCodes();
    }

    @Override
    public void deleteAllRpimRpaTypeRecords() { authoritativeDataManager.deleteAllRpimRpaTypeRecords(); }
    
    @Override
    public List<RpimRpaType> getRpimRpaTypeCodes() {
        return authoritativeDataManager.getRpimRpaTypeCodes();
    }

    @Override
    public void deleteAllRpimAssetReviewTypeRecords() {
        authoritativeDataManager.deleteAllRpimAssetReviewTypeRecords();
    }
    @Override
    public List<RpimAssetReviewType> getAllRpimAssetReviewType() {
        return authoritativeDataManager.getAllRpimAssetReviewType();
    }

    @Override
    public void deleteDmisIdRecords(List<String> dmisIdList) {
        authoritativeDataManager.deleteDmisIdRecords(dmisIdList);
    }
}
