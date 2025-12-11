package logicole.apis.realproperty;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.DataUploadObject;
import logicole.common.datamodels.realproperty.rpim.*;
import logicole.common.general.exception.ApplicationException;

import javax.annotation.PostConstruct;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;

@Path("/authoritativeData")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAuthoritativeDataMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getRpimAcquisition")
    RpimAcquisition getRpimAcquisition(@QueryParam("rpuId") String rpuId);

    @GET
    @Path("/getRpimAllocation")
    List<RpimAllocation> getRpimAllocation(@QueryParam("rpuId") String rpuId);

    @GET
    @Path("/getRpimAssetReview")
    List<RpimAssetReview> getRpimAssetReview(@QueryParam("rpuId") String rpuId);

    @GET
    @Path("/getRpimConfiguration")
    List<RpimConfiguration> getRpimConfiguration(@QueryParam("rpuId") String rpuId);

    @GET
    @Path("/getRpimFacility")
    RpimFacility getRpimFacility(@QueryParam("rpuId") String rpuId);

    @GET
    @Path("/getRpimAsset")
    RpimAsset getRpimAsset(@QueryParam("rpuid") String rpuid) throws ApplicationException;

    @GET
    @Path("/getRpimGrant")
    RpimGrant getRpimGrant(@QueryParam("rpuid") String rpuid) throws ApplicationException;

    @GET
    @Path("/getRpimInstallation")
    RpimInstallation getRpimInstallation(@QueryParam("installationCode") String installationCode) throws ApplicationException;

    @GET
    @Path("/getRpimSite")
    RpimSite getRpimSite(@QueryParam("siteUid") String siteUid) throws ApplicationException;

    // RPIM data

    @GET
    @Path("/deleteAllRpimAddressStreetPostDirectionRecords")
    void deleteAllRpimAddressStreetPostDirectionRecords();
    
    @GET
    @Path("/getRpimAddressStreetPostDirectionCodes")
    List<RpimAddressStreetPostDirection> getRpimAddressStreetPostDirectionCodes();

    @GET
    @Path("/deleteAllRpimAddressStreetTypeRecords")
    void deleteAllRpimAddressStreetTypeRecords();
    
    @GET
    @Path("/getRpimAddressStreetTypeCodes")
    List<RpimAddressStreetType> getRpimAddressStreetTypeCodes();

    @GET
    @Path("/deleteAllRpimConstructionMaterialRecords")
    void deleteAllRpimConstructionMaterialRecords();
    
    @GET
    @Path("/getRpimConstructionMaterialCodes")
    List<RpimConstructionMaterial> getRpimConstructionMaterialCodes();

    @GET
    @Path("/deleteAllRpimFunctionalCapabilityRecords")
    void deleteAllRpimFunctionalCapabilityRecords();
    
    @GET
    @Path("/getRpimFunctionalCapabilityCodes")
    List<RpimFunctionalCapability> getRpimFunctionalCapabilityCodes();

    @GET
    @Path("//deleteAllRpimHistoricStatusRecords")
    void deleteAllRpimHistoricStatusRecords();
    
    @GET
    @Path("/getRpimHistoricStatusCodes")
    List<RpimHistoricStatus> getRpimHistoricStatusCodes();

    @GET
    @Path("/deleteAllRpimReimbursableAgreementSupportRecords")
    void deleteAllRpimReimbursableAgreementSupportRecords();
    
    @GET
    @Path("/getRpimReimbursableAgreementSupportCodes")
    List<RpimReimbursableAgreementSupport> getRpimReimbursableAgreementSupportCodes();

    @GET
    @Path("/deleteAllRpimRpaInterestTypeRecords")
    void deleteAllRpimRpaInterestTypeRecords();
    
    @GET
    @Path("/getRpimRpaInterestTypeCodes")
    List<RpimRpaInterestType> getRpimRpaInterestTypeCodes();

    @GET
    @Path("/deleteAllRpimRpaOperationalStatusRecords")
    void deleteAllRpimRpaOperationalStatusRecords();
    
    @GET
    @Path("/getRpimRpaOperationalStatusCodes")
    List<RpimRpaOperationalStatus> getRpimRpaOperationalStatusCodes();

    @GET
    @Path("/deleteAllRpimRpaSustainabilityRecords")
    void deleteAllRpimRpaSustainabilityRecords();
    
    @GET
    @Path("/getRpimRpaSustainabilityCodes")
    List<RpimRpaSustainability> getRpimRpaSustainabilityCodes();

    @GET
    @Path("/deleteAllRpimRpaTypeRecords")
    void deleteAllRpimRpaTypeRecords();
    
    @GET
    @Path("/getRpimRpaTypeCodes")
    List<RpimRpaType> getRpimRpaTypeCodes();

    @GET
    @Path("/deleteAllRpimAdaComplianceRecords")
    void deleteAllRpimAdaComplianceRecords();
    
    @GET
    @Path("/getRpimAdaComplianceCodes")
    List<RpimAdaCompliance> getRpimAdaComplianceCodes();

    @GET
    @Path("/deleteAllRpimEpaRegionRecords")
    void deleteAllRpimEpaRegionRecords();
    
    @GET
    @Path("/getRpimEpaRegionCodes")
    List<RpimEpaRegion> getRpimEpaRegionCodes();

    @GET
    @Path("/deleteAllRpimGsaRegionRecords")
    void deleteAllRpimGsaRegionRecords();
    
    @GET
    @Path("/getRpimGsaRegionCodes")
    List<RpimGsaRegion> getRpimGsaRegionCodes();

    @GET
    @Path("/deleteAllRpimCommandClaimantRecords")
    void deleteAllRpimCommandClaimantRecords();
    
    @GET
    @Path("/getRpimCommandClaimantCodes")
    List<RpimCommandClaimant> getRpimCommandClaimantCodes();

    @GET
    @Path("/deleteAllRpimMetroStatisticalAreaRecords")
    void deleteAllRpimMetroStatisticalAreaRecords();
    
    @GET
    @Path("/getRpimMetroStatisticalAreas")
    List<RpimMetroStatisticalArea> getRpimMetroStatisticalAreas();

    @GET
    @Path("/deleteAllRpimReportingComponentRecords")
    void deleteAllRpimReportingComponentRecords();
    
    @GET
    @Path("/getRpimReportingComponents")
    List<RpimReportingComponent> getRpimReportingComponents();

    @GET
    @Path("/deleteAllRpimInstallationOperationalStatusCodes")
    void deleteAllRpimInstallationOperationalStatusCodes();
    
    @GET
    @Path("/getRpimInstallationOperationalStatusCodes")
    List<RpimInstallationOperationalStatus> getRpimInstallationOperationalStatusCodes();

    @GET
    @Path("/deleteAllRpimSiteOperationalStatusRecords")
    void deleteAllRpimSiteOperationalStatusRecords();
    
    @GET
    @Path("/getRpimSiteOperationalStatusCodes")
    List<RpimSiteOperationalStatus> getRpimSiteOperationalStatusCodes();

    @GET
    @Path("/deleteAllRpimUnitOfMeasureCodeRecords")
    void deleteAllRpimUnitOfMeasureCodeRecords();
    
    @GET
    @Path("/getRpimUnitOfMeasureCodes")
    List<RpimUnitOfMeasureCode> getRpimUnitOfMeasureCodes();

    @GET
    @Path("/deleteAllRpimOrganizationCodeRecords")
    void deleteAllRpimOrganizationCodeRecords();
    
    @GET
    @Path("/getRpimOrganizationCodes")
    List<RpimOrganizationCode> getRpimOrganizationCodes();

    @GET
    @Path("/deleteAllRpimAssetReviewTypeRecords")
    void deleteAllRpimAssetReviewTypeRecords();
    
    @GET
    @Path("/getAllRpimAssetReviewType")
    List<RpimAssetReviewType> getAllRpimAssetReviewType();

    @POST
    @Path("/loadRpimFile")
    Boolean loadRpimFile(@QueryParam("fileType") String fileType,
                         byte[] fileContents) throws IOException, ApplicationException, NoSuchFieldException, IllegalAccessException;

    @POST
    @Path("/processRpimData")
    boolean processRpimData(DataUploadObject uploadObject) throws ApplicationException;

    @GET
    @Path("/getMaxUploadSize")
    Integer getMaxUploadSize();

    @POST
    @Path("/deleteDmisIdRecords")
    void deleteDmisIdRecords(List<String> dmisIdList);
}
