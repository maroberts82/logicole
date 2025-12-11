package logicole.gateway.services.realproperty;

import io.swagger.annotations.*;
import logicole.common.datamodels.realproperty.rpim.*;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.rest.ExternalRestApi;
import org.jboss.resteasy.annotations.providers.multipart.PartType;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;

@Api(tags = {"RealPropertyAuthoritativeData"})
@ApplicationScoped
@Path("/realPropertyAuthoritativeData")
public class AuthoritativeDataRestApi extends ExternalRestApi<AuthoritativeDataService> {

    @GET
    @Path("/getRpimAcquisition")
    public RpimAcquisition getRpimAcquisition(@QueryParam("rpuId") String rpuId) {
        return service.getRpimAcquisition(rpuId);
    }

    @GET
    @Path("/getRpimAddressStreetPostDirectionCodes")
    public List<RpimAddressStreetPostDirection> getRpimAddressStreetPostDirectionCodes() {
        return service.getRpimAddressStreetPostDirectionCodes();
    }

    @GET
    @Path("/getRpimAddressStreetTypeCodes")
    public List<RpimAddressStreetType> getRpimAddressStreetTypeCodes() {
        return service.getRpimAddressStreetTypeCodes();
    }

    @GET
    @Path("/getRpimAllocation")
    public List<RpimAllocation> getRpimAllocation(@QueryParam("rpuId") String rpuId) {
        return service.getRpimAllocation(rpuId);
    }

    @GET
    @Path("/getRpimAsset")
    public RpimAsset getRpimAsset(@QueryParam("rpuid") String rpuid) throws ApplicationException {
        return service.getRpimAsset(rpuid);
    }

    @GET
    @Path("/getRpimGrant")
    public RpimGrant getRpimGrant(@QueryParam("rpuId") String rpuid) throws ApplicationException {
        return service.getRpimGrant(rpuid);
    }

    @GET
    @Path("/getRpimAssetReview")
    public List<RpimAssetReview> getRpimAssetReview(@QueryParam("rpuId") String rpuId) {
        return service.getRpimAssetReview(rpuId);
    }

    @GET
    @Path("/getRpimConfiguration")
    public List<RpimConfiguration> getRpimConfiguration(@QueryParam("rpuId") String rpuId) {
        return service.getRpimConfiguration(rpuId);
    }

    @GET
    @Path("/getRpimConstructionMaterialCodes")
    public List<RpimConstructionMaterial> getRpimConstructionMaterialCodes() {
        return service.getRpimConstructionMaterialCodes();
    }

    @GET
    @Path("/getRpimFacility")
    public RpimFacility getRpimFacility(@QueryParam("rpuId") String rpuId) {
        return service.getRpimFacility(rpuId);
    }

    @GET
    @Path("/getRpimFunctionalCapabilityCodes")
    public List<RpimFunctionalCapability> getRpimFunctionalCapabilityCodes() {
        return service.getRpimFunctionalCapabilityCodes();
    }

    @GET
    @Path("/getRpimHistoricStatusCodes")
    public List<RpimHistoricStatus> getRpimHistoricStatusCodes() {
        return service.getRpimHistoricStatusCodes();
    }

    @GET
    @Path("/getRpimInstallation")
    public RpimInstallation getRpimInstallation(@QueryParam("installationCode") String installationCode) throws ApplicationException {
        return service.getRpimInstallation(installationCode);
    }

    @GET
    @Path("/getRpimReimbursableAgreementSupportCodes")
    public List<RpimReimbursableAgreementSupport> getRpimReimbursableAgreementSupportCodes() {
        return service.getRpimReimbursableAgreementSupportCodes();
    }

    @GET
    @Path("/getRpimRpaInterestTypeCodes")
    public List<RpimRpaInterestType> getRpimRpaInterestTypeCodes() {
        return service.getRpimRpaInterestTypeCodes();
    }

    @GET
    @Path("/getRpimRpaOperationalStatusCodes")
    public List<RpimRpaOperationalStatus> getRpimRpaOperationalStatusCodes() {
        return service.getRpimRpaOperationalStatusCodes();
    }

    @GET
    @Path("/getRpimRpaSustainabilityCodes")
    public List<RpimRpaSustainability> getRpimRpaSustainabilityCodes() {
        return service.getRpimRpaSustainabilityCodes();
    }

    @GET
    @Path("/getRpimRpaTypeCodes")
    public List<RpimRpaType> getRpimRpaTypeCodes() {
        return service.getRpimRpaTypeCodes();
    }

    @GET
    @Path("/getRpimEpaRegionCodes")
    public List<RpimEpaRegion> getRpimEpaRegionCodes() {
        return service.getRpimEpaRegionCodes();
    }

    @GET
    @Path("/getRpimGsaRegionCodes")
    public List<RpimGsaRegion> getRpimGsaRegionCodes() {
        return service.getRpimGsaRegionCodes();
    }

    @GET
    @Path("/getRpimCommandClaimantCodes")
    public List<RpimCommandClaimant> getRpimCommandClaimantCodes() {
        return service.getRpimCommandClaimantCodes();
    }

    @GET
    @Path("/getRpimMetroStatisticalAreas")
    public List<RpimMetroStatisticalArea> getRpimMetroStatisticalAreas() {
        return service.getRpimMetroStatisticalAreas();
    }

    @GET
    @Path("/getRpimReportingComponents")
    public List<RpimReportingComponent> getRpimReportingComponents() {
        return service.getRpimReportingComponents();
    }

    @GET
    @Path("/getRpimInstallationOperationalStatusCodes")
    public List<RpimInstallationOperationalStatus> getRpimInstallationOperationalStatusCodes() {
        return service.getRpimInstallationOperationalStatusCodes();
    }

    @GET
    @Path("/getRpimSiteOperationalStatusCodes")
    public List<RpimSiteOperationalStatus> getRpimSiteOperationalStatusCodes() {
        return service.getRpimSiteOperationalStatusCodes();
    }

    @GET
    @Path("/getRpimUnitOfMeasureCodes")
    public List<RpimUnitOfMeasureCode> getRpimUnitOfMeasureCodes() {
        return service.getRpimUnitOfMeasureCodes();
    }

    @GET
    @Path("/getRpimSite")
    public RpimSite getRpimSite(@QueryParam("siteUid") String siteUid) throws ApplicationException {
        return service.getRpimSite(siteUid);
    }

    @GET
    @Path("/getRpimAdaComplianceCodes")
    public List<RpimAdaCompliance> getRpimAdaComplianceCodes() {
        return service.getRpimAdaComplianceCodes();
    }

    @GET
    @Path("/getRpimOrganizationCodes")
    public List<RpimOrganizationCode> getRpimOrganizationCodes() {
        return service.getRpimOrganizationCodes();
    }

    @GET
    @Path("/getAllRpimAssetReviewType")
    public List<RpimAssetReviewType> getAllRpimAssetReviewType() {
        return service.getAllRpimAssetReviewType();
    }

    @POST
    @Path("/importRpimFile")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.TEXT_PLAIN)
    @ApiOperation(value = "Import a file", notes = "The return value will be the file ID")
    @ApiImplicitParams(
            {
                    @ApiImplicitParam(value = "Select a file to import",
                            dataType = "java.io.File", name = "file",
                            paramType = "formData", required = true)
            })
    public String importRpimFile(@QueryParam("fileType") String fileType,
                                 @ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form)
            throws ApplicationException, IOException {
        return service.importRpimFile(fileType, form);
    }

    @GET
    @Path("/getMaxUploadSize")
    public Integer getMaxUploadSize() {
        return service.getMaxUploadSize();
    }

    @GET
    @Path("/removeAttachment")
    public boolean removeAttachment(@QueryParam("fileId") String fileId) throws IOException {
        return service.removeAttachment(fileId);
    }

}
