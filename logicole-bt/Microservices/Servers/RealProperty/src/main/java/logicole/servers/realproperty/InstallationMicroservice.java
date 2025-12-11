package logicole.servers.realproperty;

import logicole.apis.realproperty.IInstallationMicroserviceApi;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.InstallationEmailWrapper;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.SiteEmailWrapper;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.realproperty.business.InstallationManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class InstallationMicroservice extends Microservice<InstallationManager> implements IInstallationMicroserviceApi {

    @Inject
    private InstallationManager installationManager;

    public InstallationMicroservice() {
        super("Real Property Installation");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = installationManager;
    }

    @Override
    public Installation getInstallationById(@QueryParam("id") String id) {
        return installationManager.getInstallationById(id);
    }

    @Override
    public List<Installation> getAllInstallations() {
        return installationManager.getAllInstallations();
    }

    @Override
    public List<Installation> getActiveInstallations() {
        return installationManager.getActiveInstallations();
    }

    @Override
    public List<Installation> getInstallationsByIds(List<String> installIds){
        return installationManager.getInstallationsByIds(installIds);
    }

    @Override
    public List<Installation> getAllInstallationsByCodes(List<String> installationCodes) {
        return installationManager.getAllInstallationsByCodes(installationCodes);
    }
	
    @Override
    public Site getSiteById(@QueryParam("id") String id) {
        return installationManager.getSiteById(id);
    }

    @Override
    public List<Site> getSitesByIds(List<String> siteIds) {
        return installationManager.getSitesByIds(siteIds);
    }

    @Override
    public Site getSiteByUid(@QueryParam("id") String rpsuid) {
        return installationManager.getSiteByUid(rpsuid);
    }

    @Override
    public List<Site> getAllSites() {
        return installationManager.getAllSites();
    }

	/*
	 * @Override public List<Site> getAllSitesByUids(List<String> siteUids) { return
	 * installationManager.getAllSitesByUids(siteUids); }
	 */
    @Override
    public List<Site> getSitesByUserOrg() {
        return installationManager.getSitesByUserOrg();
    }

    @Override
    public List<Site> getSitesByEpaRegion(String epaRegionId) {
        return installationManager.getSitesByEpaRegion(epaRegionId);
    }

    @Override
    public Site createSite(Site site) {
        return installationManager.createSite(site);
    }

    @Override
    public Site updateSite(Site site) {
        return installationManager.updateSite(site);
    }

    @Override
    public Site setSiteActive(@QueryParam("id") String id) {
        return installationManager.setSiteActive(id);
    }

    @Override
    public Site setSiteInactive(@QueryParam("id") String id) throws ApplicationException {
        return installationManager.setSiteInactive(id);
    }

    @Override
    public boolean deleteSite(@QueryParam("id") String id) {
        return installationManager.deleteSite(id);
    }

    @Override
    public Installation createInstallation(Installation installation) {
        return installationManager.createInstallation(installation);
    }

    @Override
    public Installation updateInstallation(Installation installation) {
        return installationManager.updateInstallation(installation);
    }

    @Override
    public Installation setInstallationInActive(String installationId) {
        return installationManager.setInstallationInActive(installationId);
    }

    @Override
    public Installation setInstallationActive(String installationId) {
        return installationManager.setInstallationActive(installationId);
    }

    @Override
    public boolean deleteInstallation(String id) {
        return installationManager.deleteInstallation(id);
    }

    @Override
    public List<Installation> getInstallationsByOperationalStatus(String installationOperationalStatusId) {
        return null;
    }

    @Override
    public Installation updateInstallationOperationalStatusRef(Installation installation) {
        return null;
    }

    @Override
    public Site updateSiteEpaRegionRef(Site site) {
        return null;
    }

    @Override
    public List<Site> getActiveSitesByUids(List<String> siteUids) {
        return installationManager.getActiveSitesByUids(siteUids);
    }

    @Override
    public EmailMessage getInstallationEmailNotification(InstallationEmailWrapper installationEmailWrapper) throws ApplicationException {
        return installationManager.getEmailNotification(installationEmailWrapper);
    }

    @Override
    public EmailMessage getSiteEmailNotification(SiteEmailWrapper siteEmailWrapper) throws ApplicationException {
        return installationManager.getSiteEmailNotification(siteEmailWrapper);
    }

    @Override
    public boolean isInstallationCodeUnique(@QueryParam("code") String code) {
        return installationManager.isInstallationCodeUnique(code);
    }
    @Override
    public boolean isInstallationCodeCheckRequired(@QueryParam("orgAncestry") String orgAncestry) {
        return installationManager.isInstallationCodeCheckRequired(orgAncestry);
    }

    @Override
    public boolean isSiteCodeUnique(@QueryParam("code") String code) {
        return installationManager.isSiteCodeUnique(code);
    }

    @Override
    public boolean isSiteIdUnique(@QueryParam("id") String id) {
        return installationManager.isSiteIdUnique(id);
    }

    @Override
    public Installation getInstallationByOrganizationRefId(@QueryParam("organizationId") String organizationId) {
        return installationManager.getInstallationByOrganizationRefId(organizationId);
    }

    @Override
    public List<Installation> getInstallationsByUserOrg() {
        return installationManager.getInstallationsByUserOrg();
    }

    @Override
	public List<Site> getSitesByInstallationId(@NotNull @QueryParam("installationId")String installationId, @QueryParam("isActive") Boolean isActive) {
		return installationManager.getSitesByInstallationId(installationId, isActive);
	}

    @Override
    public List<Site> getSitesForInstallation(@QueryParam("installationId") String installationId){
        return installationManager.getSitesForInstallation(installationId);
    }


	@Override
	public List<Site> getAllSitesByUserOrgId(String organizationId) {
		return installationManager.getAllSitesByUserOrgId(organizationId);

	}

}
