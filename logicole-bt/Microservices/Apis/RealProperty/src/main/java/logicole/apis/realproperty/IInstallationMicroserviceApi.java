package logicole.apis.realproperty;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.InstallationEmailWrapper;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.SiteEmailWrapper;
import logicole.common.general.exception.ApplicationException;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/installation")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IInstallationMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getInstallationById")
    Installation getInstallationById(@QueryParam("id") String id);

    @POST
    @Path("/getInstallationsByIds")
    List<Installation> getInstallationsByIds(List<String> installIds);

    @GET
    @Path("/getAllInstallations")
    List<Installation> getAllInstallations();

	@POST
	@Path("/getAllInstallationsByCodes")
	List<Installation> getAllInstallationsByCodes(List<String> installationCodes);

    @GET
    @Path("/getActiveInstallations")
    List<Installation> getActiveInstallations();

    @GET
    @Path("/getSiteById")
    Site getSiteById(@QueryParam("id") String id);

    @POST
    @Path("/getSitesByIds")
    List<Site> getSitesByIds(List<String> siteIds);

    @GET
    @Path("/getSiteByUid")
    Site getSiteByUid(@QueryParam("rpsuid") String rpsuid);

    @GET
    @Path("/getAllSites")
    List<Site> getAllSites();

    @GET
    @Path("/getSitesByUserOrg")
    List<Site> getSitesByUserOrg();

	/*
	 * @POST
	 * 
	 * @Path("/getAllSitesByUids") List<Site> getAllSitesByUids(List<String>
	 * siteUids);
	 */
    @GET
    @Path("/getSitesByEpaRegion")
    List<Site> getSitesByEpaRegion(String epaRegionId);

    @POST
    @Path("/createSite")
    Site createSite(Site site);

    @POST
    @Path("/updateSite")
    Site updateSite(Site site);

    @GET
    @Path("/setSiteActive")
    Site setSiteActive(@QueryParam("id") String id);

    @GET
    @Path("/setSiteInactive")
    Site setSiteInactive(@QueryParam("id") String id) throws ApplicationException;

    @GET
    @Path("/deleteSite")
    boolean deleteSite(@QueryParam("id") String id);

    @POST
    @Path("/createInstallation")
    Installation createInstallation(Installation installation);

    @POST
    @Path("/updateInstallation")
    Installation updateInstallation(Installation installation);

    @GET
    @Path("/setInstallationInActive")
    Installation setInstallationInActive(@QueryParam("installationId") String installationId);

    @GET
    @Path("/setInstallationActive")
    Installation setInstallationActive(@QueryParam("installationId") String installationId);

    @GET
    @Path("/deleteInstallation")
    boolean deleteInstallation(@QueryParam("id") String id);

    @GET
    @Path("/getInstallationsByOperationalStatus")
    List<Installation> getInstallationsByOperationalStatus(@QueryParam("installationOperationalStatusId") String installationOperationalStatusId);

    @POST
    @Path("/updateInstallationOperationalStatusRef")
    Installation updateInstallationOperationalStatusRef(Installation installation);

    @POST
    @Path("/updateSiteEpaRegionRef")
    Site updateSiteEpaRegionRef(Site site);

    @POST
    @Path("/getActiveSitesByUids")
    List<Site> getActiveSitesByUids(List<String> rpsuids);

    @POST
    @Path("/getInstallationEmailNotification")
    EmailMessage getInstallationEmailNotification(InstallationEmailWrapper installationEmailWrapper) throws ApplicationException;

    @POST
    @Path("/getSiteEmailNotification")
    EmailMessage getSiteEmailNotification(SiteEmailWrapper siteEmailWrapper) throws ApplicationException;

    @GET
    @Path("/isInstallationCodeUnique")
    boolean isInstallationCodeUnique(@QueryParam("code") String code);

    @GET
    @Path("/isInstallationCodeCheckRequired")
    boolean isInstallationCodeCheckRequired(@QueryParam("orgAncestry") String orgAncestry);

    @GET
    @Path("/isSiteCodeUnique")
    boolean isSiteCodeUnique(@QueryParam("code") String code);

    @GET
    @Path("/isSiteIdUnique")
    boolean isSiteIdUnique(@QueryParam("id") String id);

    @GET
    @Path("/getInstallationByOrganizationRefId")
    Installation getInstallationByOrganizationRefId(@QueryParam("organizationId") String organizationId);
    
    @GET
    @Path("/getInstallationsByUserOrg")
    List<Installation> getInstallationsByUserOrg();

    @GET
    @Path("/getSitesForInstallation")
    List<Site> getSitesForInstallation(@QueryParam("installationId") String installationId);
    @GET
    @Path("/getSitesByInstallationId")
    List<Site> getSitesByInstallationId(@NotNull @QueryParam("installationId")String installationId, @QueryParam("isActive") Boolean isActive);
    
    @GET
    @Path("/getAllSitesByUserOrgId")
    List<Site> getAllSitesByUserOrgId(@NotNull @QueryParam("organizationId")String organizationId);

}
