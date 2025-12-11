package logicole.gateway.services.realproperty;

import logicole.apis.realproperty.IInstallationMicroserviceApi;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyType;
import logicole.common.datamodels.communications.realpropertywrapper.InstallationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.SiteWrapper;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.InstallationEmailWrapper;
import logicole.common.datamodels.realproperty.InstallationSiteOrganizationParent;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.SiteEmailWrapper;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.communications.CommunicationsSubmitRequestService;
import logicole.gateway.services.filemanager.FileManagerAdminService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.system.NotificationService;
import logicole.gateway.services.user.RoleService;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class InstallationService extends BaseGatewayService<IInstallationMicroserviceApi> {

    private static final String REAL_PROPERTY_ASSET_PROGRAM_MANAGER_ROLE_ID = "5c927d9e66355b3a64dd12aa";
    private static final List<String> REAL_PROPERTY_ROLES_TO_NOTIFY =
            Collections.unmodifiableList(Arrays.asList(
                    REAL_PROPERTY_ASSET_PROGRAM_MANAGER_ROLE_ID));

    private static final String ACTIVE_SITES_ERR = "This installation is associated to %d active site(s). " +
            "This installation cannot be set to Inactive until all associated site records are set to Inactive.";

    private static final String OPERATIONAL_STATUS_CLOSED_CODE = "CLSD";

    @Inject
    CommunicationsSubmitRequestService communicationsSubmitRequestService;

    @Inject
    FileManagerAdminService fileManagerAdminService;

    @Inject
    NotificationService notificationService;

    @Inject
    OrganizationService organizationService;

    @Inject
    RoleService roleService;

    @Inject
    FacilityService facilityService;

    public InstallationService() {
        super("RealProperty");
    }

    public Installation getInstallationById(@QueryParam("id") String id) {
        return microservice.getInstallationById(id);
    }

    public List<Installation> getAllInstallations(boolean filtered ) {
    	List<Installation> installations = microservice.getAllInstallations();
    	if ( filtered ) {
    		return filterInstallations(installations);
    	}
    	else {
    		return installations;
    	}
    }

    private List<Installation> filterInstallations(List<Installation> installations) {
    	if (ListUtil.isEmpty(installations)) {
    		return installations;
    	}
    	
    	List<Installation> filteredInstallations = new ArrayList<>();
    	for(Installation installation : installations ) {
    		if ( organizationService.hasRPFuncEnabled(installation.managedByNodeRef)) {
    			filteredInstallations.add(installation);
    		}
    	}
    	
    	return filteredInstallations;
    }

	public List<Installation> getInstallationsByIds(List<String> installIds) {
        return microservice.getInstallationsByIds(installIds);
    }

    public List<Site> getAllSites() {
    	return getAllSites(true);
    }
    
    public List<Site> getAllSites(boolean useFilter) {
        String userOrgId = currentUserBT.getCurrentUser().profile.currentNodeRef.id;

        List<Site> sites;

        if (OrganizationConstants.isRootOrDevUser(userOrgId)) {
            sites = microservice.getAllSites();
        } else {
            sites = this.getSitesByOrganizationId(userOrgId);
        }
        
        if ( useFilter ) {
        	return filterSites(sites);
        }
        else {
        	return sites;
        }
    }

    private List<Site> filterSites(List<Site> sites) {
    	if (ListUtil.isEmpty(sites)) {
    		return sites;
    	}
    	
    	List<Site> filteredSites = new ArrayList<>();
    	for(Site site : sites ) {
    		if ( organizationService.hasRPFuncEnabled(site.managedByNodeRef)) {
    			filteredSites.add(site);
    		}
    	}
    	
    	return filteredSites;
    }
    
    public List<Site> getSitesByEpaRegion(String epaRegionId) {
        return microservice.getSitesByEpaRegion(epaRegionId);
    }

    public List<Site> getSitesByOrganizationId(String organizationId) {
    	return microservice.getAllSitesByUserOrgId(organizationId);
    }

    public Site getSiteById(@QueryParam("id") String id) {
        return microservice.getSiteById(id);
    }

    public List<Site> getSitesByIds(List<String> siteIds) {
        return microservice.getSitesByIds(siteIds);
    }

    public Site getSiteByUid(@QueryParam("rpsuid") String rpsuid) {
        return microservice.getSiteByUid(rpsuid);
    }

   
    public Site createSite(@QueryParam("organizationParentId") String organizationParentId, Site site) throws ApplicationException {
    	Installation i = microservice.getInstallationById(organizationParentId);
        if (site.closedDate == null && i.closedDate != null) {
            throw new ApplicationException("The related Installation (" + i.name + ") has been closed. This Site's Operational Status must also be set to Closed.");
        }

        boolean isSiteCodeUnique = microservice.isSiteCodeUnique(site.code);
        boolean isSiteIdUnique = microservice.isSiteIdUnique(site.rpsuid);
        if (isSiteCodeUnique && isSiteIdUnique) {
        	site.installationRef = i.getRef();
        	site.managedByNodeRef = i.managedByNodeRef;
            Site createdSite = microservice.createSite(site);

            sendEmail(ENotificationType.SITE_CREATE, createdSite);
            return createdSite;
        } else {
            throw new ApplicationException(buildSiteUniqueError(isSiteCodeUnique, isSiteIdUnique));
        }
    }

    public Site updateSite(@QueryParam("organizationParentId") String organizationParentId, Site site) throws ApplicationException {
        Site original = microservice.getSiteById(site.getId());
        Installation i = microservice.getInstallationById(organizationParentId);

        if (site.closedDate == null && i.closedDate != null) {
            throw new ApplicationException("The related Installation (" + i.name + ") has been closed. This Site's Operational Status must also be set to Closed.");
        }
        boolean isSiteCodeUnique = microservice.isSiteCodeUnique(site.code);
        boolean isSiteIdUnique = microservice.isSiteIdUnique(site.rpsuid);
        if ((original.code.equals(site.code) || isSiteCodeUnique) && (original.rpsuid.equals(site.rpsuid) || isSiteIdUnique)) {
        	site.installationRef = i.getRef();

            Site savedSite = microservice.updateSite(site);

            syncSiteData(organizationParentId, savedSite, ERealPropertyAction.UPDATE, "updateSite");

            return savedSite;
        } else {
            throw new ApplicationException(buildSiteUniqueError((original.code.equals(site.code) || isSiteCodeUnique), (original.rpsuid.equals(site.rpsuid) || isSiteIdUnique)));
        }
    }

    private String buildSiteUniqueError(boolean isSiteCodeUnique, boolean isSiteIdUnique) {
        String codeError = "";
        String idError = "";
        if (!isSiteCodeUnique) {
            codeError = "The Site Code must be unique.  The Code provided is already assigned to another Site.  ";
        }
        if (!isSiteIdUnique) {
            idError = "The Site ID must be unique.  The ID provided is already assigned to another Site.  ";
        }
        return codeError + idError;
    }

    public Installation getInstallationForSite(@QueryParam("id") String id) {
        Site site = microservice.getSiteById(id);

        if (site.installationRef == null || StringUtil.isEmptyOrNull(site.installationRef.getId())) {
            throw new ApplicationException("The site doesn't belong to any installation");
        }

        return microservice.getInstallationById(site.installationRef.getId());
    }

    public List<Installation> getInstallationsBySiteIds(List<String> siteIds) {
        if (siteIds == null || siteIds.isEmpty()) {
            return null;
        }

        List<Site> sites = microservice.getSitesByIds(siteIds);

        if (sites.isEmpty() || sites.stream().noneMatch(site -> site.installationRef != null)) {
            return null;
        }

        return microservice.getInstallationsByIds(sites.stream()
                .filter(site -> site.installationRef != null)
                .map(site -> site.installationRef.getId())
                .collect(Collectors.toList()));
    }

    public Site setSiteActive(@QueryParam("id") String id) throws ApplicationException {
        Installation parentInstallation = getInstallationForSite(id);

        // make sure the parent installation is active, before attempting to set the site active
        if (parentInstallation.isRecordActive) {
            Site site = microservice.setSiteActive(id);
            sendEmail(ENotificationType.SITE_SET_ACTIVE, site);
            return site;
        } else {
            throw new ApplicationException("A site cannot be set active when the parent installation is inactive.");
        }
    }

    public Site setSiteInactive(@QueryParam("id") String id) throws ApplicationException {
        Site site = microservice.setSiteInactive(id);
        sendEmail(ENotificationType.SITE_SET_INACTIVE, site);
        return site;
    }

    public boolean deleteSite(@QueryParam("id") String id) throws ApplicationException {
        Site deletedSite = microservice.getSiteById(id);
        boolean result = microservice.deleteSite(id);

        sendEmail(ENotificationType.SITE_DELETED, deletedSite);
        return result;
    }

    public Installation createInstallation(Installation installation) throws ApplicationException {
        if ((installation.operationalStatusRef != null)
                && (installation.operationalStatusRef.code.equals(OPERATIONAL_STATUS_CLOSED_CODE) && installation.closedDate == null)) {
            throw new ApplicationException("When Operational Status is Closed, Installation Closed Date is required.");
        }
        if (installation.managedByNodeRef == null) {
            throw new ApplicationException("Missing Responsible Organization !");
        }
        boolean isUniqueCode = true;
        boolean installCodeRequired = microservice.isInstallationCodeCheckRequired(installation.managedByNodeRef.get(0).ancestry);
        if (installCodeRequired) {
            isUniqueCode = microservice.isInstallationCodeUnique(installation.code);
        }
        if (isUniqueCode) {
            Installation createdInstallation = microservice.createInstallation(installation);

            sendEmail(ENotificationType.INSTALLATION_CREATE, createdInstallation);

            return createdInstallation;
        } else {
            throw new ApplicationException("The Installation Code must be unique.  The Code provided is already assigned to another Installation.");
        }
    }

//    private Organization createOrganization(Organization org, Organization parentOrg, String orgTypeId) throws ApplicationException {
//        Organization newOrg = new Organization();
//        newOrg.nodeIdentifier = org.nodeIdentifier;
//        newOrg.setParentId(parentOrg.getId());
//        OrganizationType orgType = organizationService.getOrganizationTypeById(orgTypeId);
//        newOrg.nodeTypeRef = orgType.getRef();
//        newOrg.serviceProviderRefs = parentOrg.serviceProviderRefs;
//        newOrg.milServiceId = parentOrg.milServiceId;
//        newOrg.setName(org.getName());
//        return organizationService.createOrganization(newOrg);
//    }

    public Installation updateInstallation(Installation installation) throws ApplicationException {
        if ((installation.operationalStatusRef != null)
                && (installation.operationalStatusRef.code.equals(OPERATIONAL_STATUS_CLOSED_CODE) && installation.closedDate == null)) {
            throw new ApplicationException("When Operational Status is Closed, Installation Closed Date is required.");
        }

        Installation original = microservice.getInstallationById(installation.getId());
        boolean isUniqueCode = true;
        boolean installCodeDuplicate = microservice.isInstallationCodeCheckRequired(installation.managedByNodeRef.get(0).ancestry);
        if (installCodeDuplicate) {
            isUniqueCode = microservice.isInstallationCodeUnique(installation.code);
        }
        if (original.code.equals(installation.code) || isUniqueCode) {
            // When Installation gets updated, send the request to update to Legacy system (DMLSS)
            Installation updateInstallation = microservice.updateInstallation(installation);

            // Check whether the document is connected to Legacy system and needs to be updated.
            syncInstallationData(installation, ERealPropertyAction.UPDATE, "updateInstallation");

            return updateInstallation;
        } else {
            throw new ApplicationException("The Installation Code must be unique.  The Code provided is already assigned to another Installation.");
        }
    }

    public Installation setInstallationInActive(@QueryParam("installationId") String installationId) throws ApplicationException {
        Installation installation = microservice.getInstallationById(installationId);

        List<Site> activeSites = microservice.getSitesByInstallationId(installation.getId(), Boolean.TRUE);
        if (activeSites.isEmpty()) {
            installation = microservice.setInstallationInActive(installationId);
        } else {
            String err = String.format(ACTIVE_SITES_ERR, activeSites.size());
            throw new ApplicationException(err);
        }

        sendEmail(ENotificationType.INSTALLATION_SET_INACTIVE, installation);

        return installation;
    }

    public Installation setInstallationActive(@QueryParam("installationId") String installationId) throws ApplicationException {
        Installation updatedInstallation = microservice.setInstallationActive(installationId);
        sendEmail(ENotificationType.INSTALLATION_SET_ACTIVE, updatedInstallation);
        return updatedInstallation;
    }

    void sendEmail(ENotificationType type, Installation installation) throws ApplicationException {
        InstallationEmailWrapper installationEmailWrapper = new InstallationEmailWrapper();
        installationEmailWrapper.notificationType = type;
        installationEmailWrapper.installation = installation;

        for (String role : REAL_PROPERTY_ROLES_TO_NOTIFY) {
            installationEmailWrapper.name = roleService.getRoleById(role).name;

            List<String> emails = new ArrayList<>();
            emails.add(currentUserBT.getCurrentUser().profile.email);
            installationEmailWrapper.emails = emails;

            EmailMessage emailMessage = microservice.getInstallationEmailNotification(installationEmailWrapper);
            notificationService.sendEmail(emailMessage);
        }
    }

    void sendEmail(ENotificationType type, Site site) throws ApplicationException {
        SiteEmailWrapper siteEmailWrapper = new SiteEmailWrapper();
        siteEmailWrapper.notificationType = type;
        siteEmailWrapper.site = site;

        for (String role : REAL_PROPERTY_ROLES_TO_NOTIFY) {
            siteEmailWrapper.name = roleService.getRoleById(role).name;

            List<String> emails = new ArrayList<>();
            emails.add(currentUserBT.getCurrentUser().profile.email);
            siteEmailWrapper.emails = emails;

            EmailMessage emailMessage = microservice.getSiteEmailNotification(siteEmailWrapper);
            notificationService.sendEmail(emailMessage);
        }
    }

    public boolean deleteInstallation(@QueryParam("id") String id) throws ApplicationException {
        boolean status = microservice.deleteInstallation(id);
        Installation deletedInstallation = microservice.getInstallationById(id);
        sendEmail(ENotificationType.INSTALLATION_DELETE, deletedInstallation);

        return status;
    }

    public List<Installation> getInstallationsByOperationalStatus(String installationOperationalStatusId) {
        return microservice.getInstallationsByOperationalStatus(installationOperationalStatusId);
    }

    public List<InstallationSiteOrganizationParent> getParentsForSites() {
        //  return getParentsForInstallationsAndSites(RP_INSTALLATION_ORG_TYPE_ID);

        List<InstallationSiteOrganizationParent> parents = new ArrayList<>();
        List<Installation> installations = getAllInstallations(false);
        if ( !ListUtil.isEmpty(installations)) {
        	 for (Installation ins : installations) {
                     InstallationSiteOrganizationParent parent = new InstallationSiteOrganizationParent();
                     parent.id = ins.getId();
                     parent.name = ins.name;
                     parent.label = ins.code;
                     parents.add(parent);
             }
        }
        
        return parents;

    	 
    }

    public FileManager uploadFile(MultipartFormDataInput form) throws ApplicationException {
        FileManager uploadedFile;
        //TODO we need to specify a max file size and send that to the fileManagerAdminService.
        Integer maxuploadSize = null;
        try {
            uploadedFile = fileManagerAdminService.uploadManaged(form, maxuploadSize);
        } catch (FatalProcessingException | ApplicationException e) {
            throw new ApplicationException("Was not able to upload the file");
        }

        return uploadedFile;
    }

    public boolean removeAttachment(String fileId) throws ApplicationException {
        //This removes the file
        try {
            fileManagerAdminService.removeFile(fileId);
        } catch (ApplicationException | IOException e) {
            throw new ApplicationException("Was not able to upload the file");
        }

        //TODO call the MicroService to remove the attachment from your data

        return true;
    }


   
    public List<Site> getSitesForInstallation( String installationId) {
    	return getSitesForInstallation(installationId, true);
    }
    
    public List<Site> getSitesForInstallation( String installationId, boolean filtered) {
        List<Site> sites = microservice.getSitesByInstallationId(installationId, null);
        if ( filtered ) {
        	return filterSites(sites);
        }
        else {
        	return sites;
        }
    }

    public boolean isInstallationCodeUnique(@QueryParam("code") String code) {
        return microservice.isInstallationCodeUnique(code);
    }

    public boolean isSiteCodeUnique(@QueryParam("code") String code) {
        return microservice.isSiteCodeUnique(code);
    }

    public boolean isSiteIdUnique(@QueryParam("id") String id) {
        return microservice.isSiteIdUnique(id);
    }

    private void syncInstallationData(Installation installation, ERealPropertyAction action, String caller) throws ApplicationException {
        // Notify the Legacy system that the action was performed.
        if (installation != null) {
            InstallationWrapper installationWrapper = new InstallationWrapper();

            installationWrapper.requestId = installation.getId();
            installationWrapper.type = ERealPropertyType.INSTALLATION;
            installationWrapper.action = action;
            installationWrapper.installation = installation;

            for (String siteDodaac : installation.siteDodaac) {
                installationWrapper.dodaac = siteDodaac;
                communicationsSubmitRequestService.submitInstallationDataSyncRequest(installationWrapper);
            }
        }
    }

    private void syncSiteData(String organizationParentId, Site modifiedSite, ERealPropertyAction action, String caller) throws ApplicationException {
        // Check whether the document is connected to Legacy system and need to be created.
        if (modifiedSite != null) {
            SiteWrapper siteWrapper = new SiteWrapper();

            siteWrapper.requestId = modifiedSite.getId();
            siteWrapper.type = ERealPropertyType.SITE;
            siteWrapper.action = action;
            siteWrapper.site = modifiedSite;
            siteWrapper.installationCode = modifiedSite.installationRef.name;
            siteWrapper.installationName = modifiedSite.installationRef.name;

            for (String siteDodaac : modifiedSite.siteDodaac) {
                siteWrapper.dodaac = siteDodaac;
                communicationsSubmitRequestService.submitSiteDataSyncRequest(siteWrapper);
            }
        }
    }

    // method not used
//    private String getOrganizationIdFromReportingComponent(ReportingComponentRef reportingComponentRef) {
//        String idFound;
//        switch (reportingComponentRef.code) {
//            case "MCRES":
//            case "MCACT":
//                idFound = RP_MARINE_CORPS_ORG_ID;
//                break;
//            case "AFACT":
//            case "AFGUARD":
//            case "AFRES":
//                idFound = RP_AIR_FORCE_ORG_ID;
//                break;
//            case "NAVACT":
//            case "NAVRES":
//                idFound = RP_NAVY_ORG_ID;
//                break;
//            case "USACE":
//            case "ARACT":
//            case "ARGUARD":
//            case "ARRES":
//                idFound = RP_ARMY_ORG_ID;
//                break;
//            case "WHS":
//                idFound = RP_WHS_ORG_ID;
//                break;
//            default:
//                throw new ApplicationException("Installation organization must have a parent");
//
//        }
//        return idFound;
//    }

}
