package logicole.gateway.services.realproperty;

import io.swagger.annotations.*;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.InstallationSiteOrganizationParent;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.rest.ExternalRestApi;
import org.jboss.resteasy.annotations.providers.multipart.PartType;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Api(tags = {"Installation"})
@ApplicationScoped
@Path("/realProperty")
public class InstallationRestApi extends ExternalRestApi<InstallationService> {

    @GET
    @Path("/getInstallationById")
    public Installation getInstallationById(@QueryParam("id") String id) {
        return service.getInstallationById(id);
    }

    @GET
    @Path("/getAllInstallations")
    public List<Installation> getAllInstallations(@QueryParam("filtered") boolean filtered) {
        return service.getAllInstallations(filtered);
    }

    @GET
    @Path("/getSiteById")
    public Site getSiteById(@QueryParam("id") String id) {
        return service.getSiteById(id);
    }

    @POST
    @Path("/getSitesByIds")
    public List<Site> getSitesByIds(List<String> siteIds) {
        return service.getSitesByIds(siteIds);
    }

    @GET
    @Path("/getSiteByUid")
    public Site getSiteByUid(@QueryParam("rpsuid") String rpsuid) {
        return service.getSiteByUid(rpsuid);
    }

    @GET
    @Path("/getAllSites")
    public List<Site> getAllSites(@QueryParam("filtered") boolean filtered) {
        return service.getAllSites(filtered);
    }

    @GET
    @Path("/getSitesByEpaRegion")
    public List<Site> getSitesByEpaRegion(String epaRegionId) {
        return service.getSitesByEpaRegion(epaRegionId);
    }

    @POST
    @Path("/createSite")
    public Site createSite(@QueryParam("organizationParentId") String organizationParentId, Site site) throws ApplicationException {
        return service.createSite(organizationParentId, site);
    }

    @POST
    @Path("/updateSite")
    public Site updateSite(@QueryParam("organizationParentId") String organizationParentId, Site site) throws ApplicationException {
        return service.updateSite(organizationParentId, site);
    }

    @GET
    @Path("/setSiteActive")
    public Site setSiteActive(@QueryParam("id") String id) throws ApplicationException {
        return service.setSiteActive(id);
    }

    @GET
    @Path("/setSiteInactive")
    public Site setSiteInactive(@QueryParam("id") String id) throws ApplicationException {
        return service.setSiteInactive(id);
    }

    @GET
    @Path("/deleteSite")
    public boolean deleteSite(@QueryParam("id") String id) throws ApplicationException {
        return service.deleteSite(id);
    }

    @GET
    @Path("/getInstallationForSite")
    public Installation getInstallationForSite(@QueryParam("id") String id) {
        return service.getInstallationForSite(id);
    }

    @POST
    @Path("/createInstallation")
    public Installation createInstallation(Installation installation) throws ApplicationException {
        return service.createInstallation(installation);
    }

    @POST
    @Path("/updateInstallation")
    public Installation updateInstallation(Installation installation) throws ApplicationException {
        return service.updateInstallation(installation);
    }

    @GET
    @Path("/setInstallationInActive")
    public Installation setInstallationInActive(@QueryParam("installationId") String installationId) throws ApplicationException {
        return service.setInstallationInActive(installationId);
    }

    @GET
    @Path("/setInstallationActive")
    public Installation setInstallationActive(@QueryParam("installationId") String installationId) throws ApplicationException {
        return service.setInstallationActive(installationId);
    }

    @GET
    @Path("/deleteInstallation")
    public boolean deleteInstallation(@QueryParam("id") String id) throws ApplicationException {
        return service.deleteInstallation(id);
    }

    @GET
    @Path("/getInstallationsByOperationalStatus")
    public List<Installation> getInstallationsByOperationalStatus(@QueryParam("installationOperationalStatusId") String installationOperationalStatusId) {
        return service.getInstallationsByOperationalStatus(installationOperationalStatusId);
    }


    @GET
    @Path("/getParentsForSites")
    public List<InstallationSiteOrganizationParent> getParentsForSites() {
        return service.getParentsForSites();
    }


    @POST
    @Path("/uploadFile")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Upload a file")
    @ApiImplicitParams(
            {
                    @ApiImplicitParam(value = "Select a file to upload",
                            dataType = "java.io.File", name = "file",
                            paramType = "formData", required = true)
            })
    public FileManager uploadFile(@ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form) throws ApplicationException {
        return service.uploadFile(form);
    }

    @GET
    @Path("/removeAttachment")
    public boolean removeAttachment(@QueryParam("fileId") String fileId) throws ApplicationException {
        return service.removeAttachment(fileId);
    }

    @GET
    @Path("/getSitesForInstallation")
    public List<Site> getSitesForInstallation(@QueryParam("installationId") String installationId, @QueryParam("filtered") boolean filtered) {
        return service.getSitesForInstallation(installationId, filtered);
    }

    @GET
    @Path("/isInstallationCodeUnique")
    public boolean isInstallationCodeUnique(@QueryParam("code") String code) {
        return service.isInstallationCodeUnique(code);
    }

    @GET
    @Path("/isSiteCodeUnique")
    public boolean isSiteCodeUnique(@QueryParam("code") String code) {
        return service.isSiteCodeUnique(code);
    }

    @GET
    @Path("/isSiteIdUnique")
    public boolean isSiteIdUnique(@QueryParam("id") String id) {
        return service.isSiteIdUnique(id);
    }

  /*  @GET
    @Path("/updateAllInstallationOrganizationRef")
    public List<Installation> updateAllInstallationOrganizationRef() {
        return service.updateAllInstallationOrganizationRef();
    }

    @GET
    @Path("/updateAllSiteOrganizationRef")
    public List<Site> updateAllSiteOrganizationRef() {
        return service.updateAllSiteOrganizationRef();
    }
    */
}
