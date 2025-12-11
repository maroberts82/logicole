package logicole.servers.realproperty.business;

import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.InstallationEmailWrapper;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.SiteEmailWrapper;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.realproperty.dao.ConfigurationDao;
import logicole.servers.realproperty.dao.InstallationDao;
import logicole.servers.realproperty.dao.SiteDao;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class InstallationManager extends BaseManager {

    private static final String INACTIVE_SITE_ERROR =
            "This site is referenced in %s active facility records. This site cannot be set to Inactive until all associated facility records are set to Inactive.";
    @Inject
    private InstallationDao installationDao;
    @Inject
    private SiteDao siteDao;
    @Inject
    private FacilityManager facilityManager;
    @Inject
    private FileUtil fileUtil;
    @Inject
    private ConfigurationDao configurationDao;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  installationDao;
    }

    public Installation getInstallationById(String id) {
        return installationDao.findById(id);
    }

    public List<Installation> getAllInstallations() {
    	String userCurrentOrgId = getCurrentUser().currentOrgId;
    	if ( OrganizationConstants.isRootOrDevUser(userCurrentOrgId)) {
            return installationDao.findAll();
    	} else {
    		return installationDao.getInstallationByUserOrgId(userCurrentOrgId);
    	}
    }

    public List<Installation> getAllInstallationsByCodes(List<String> installationCodes) {
        return installationDao.getInstallationsByCodes(installationCodes);
    }

    public List<Installation> getActiveInstallations() {
        return installationDao.getActiveInstallations();
    }

    public List<Installation> getInstallationsByUserOrg() {
        return installationDao.getInstallationsByUserOrg(getCurrentUser().currentOrgId);
    }
    public List<Installation> getInstallationsByIds(List<String> installIds){
        return installationDao.findByIds(installIds);
    }
    public List<Site> getSitesByUserOrg() {
        return siteDao.getSitesByUserOrg(getCurrentUser().currentOrgId);
    }

    public Site getSiteById(String id) {
        return siteDao.findById(id);
    }

    public List<Site> getSitesByIds(List<String> siteIds) {
        return siteDao.findByIds(siteIds);
    }

    public Site getSiteByUid(String rpsuid) {
        return siteDao.getSiteByUID(rpsuid);
    }

    public List<Site> getAllSites() { return siteDao.findAll(); }

    public List<Site> getAllSitesByUids(List<String> siteUids) {
        return siteDao.getSitesByUids(siteUids);
    }

    public List<Site> getActiveSitesByUids(List<String> siteUids) {
        return siteDao.getActiveSitesByUids(siteUids);
    }

    public Site createSite(Site site) {
        return siteDao.insert(site);
    }

    public Site updateSite(Site site) {
        Site dbSite = siteDao.findById(site.getId());
        site._metadata = dbSite._metadata; // doing this mainly to get refHash and prevent unnecessary SiteRef sync
        return siteDao.update(site);
    }

    public Site setSiteActive(String id) {
        Site site = siteDao.findById(id);
        site.isRecordActive = true;
        return siteDao.update(site);
    }

    public Site setSiteInactive(String id) throws ApplicationException {
        Site site = siteDao.findById(id);
        Integer count = facilityManager.activeFacilityCountBySiteId(site.rpsuid);
        if (count > 0) {
            throw new ApplicationException(String.format(INACTIVE_SITE_ERROR, count));
        }

        site.isRecordActive = false;
        return siteDao.update(site);
    }

    public boolean deleteSite(String id) {
        siteDao.deleteById(id);
        return true;
    }

    public List<Site> getSitesByEpaRegion(String epaRegionId) {
        return siteDao.getSitesByEpaRegion(epaRegionId);
    }

    public List<Installation> getInstallationsByOperationalStatus(String installationOperationalStatusId) {
        return installationDao.getInstallationsByOperationalStatus(installationOperationalStatusId);
    }

    public Installation updateInstallationOperationalStatusRef(Installation installation) {
        Installation i = installationDao.findById(installation.getId());
        i.operationalStatusRef = installation.operationalStatusRef;
        return installationDao.update(i);
    }

    public Site updateSiteEpaRegionRef(Site site) {
        Site s = siteDao.findById(site.getId());
        s.epaRegionRef = site.epaRegionRef;
        return siteDao.update(s);
    }

    public Installation createInstallation(Installation installation) {
        return installationDao.insert(installation);
    }

    public Installation updateInstallation(Installation installation) {
        Installation dbInstallation = installationDao.findById(installation.getId());
        installation._metadata = dbInstallation._metadata; // doing this mainly to get refHash and prevent unnecessary InstallationRef sync
        return installationDao.update(installation);
    }

    public Installation setInstallationInActive(String installationId) {
        Installation installation = installationDao.findById(installationId);
        installation.isRecordActive = false;
        return installationDao.update(installation);
    }

    public Installation setInstallationActive(String installationId) {
        Installation installation = installationDao.findById(installationId);
        installation.isRecordActive = true;
        return installationDao.update(installation);
    }

    public boolean deleteInstallation(String id) {
        Installation installation = installationDao.findById(id);
        installation.closedDate = new Date();
        installationDao.update(installation);
        installationDao.deleteById(id);
        return true;
    }

    public EmailMessage getEmailNotification(InstallationEmailWrapper installationEmailWrapper) throws ApplicationException {
        EmailMessage emailMessage = new EmailMessage();
        String emailBodyString;
        EDateFormat dateFormat = EDateFormat.FRIENDLY;

        try {
            switch (installationEmailWrapper.notificationType){
                case INSTALLATION_CREATE:
                    emailBodyString = fileUtil.getClasspathFileString(installationEmailWrapper.notificationType.fileName);
                    emailBodyString = emailBodyString.replaceAll("@CREATED_DATE", dateFormat.format(installationEmailWrapper.installation.createdDate));
                    break;
                case INSTALLATION_SET_ACTIVE:
                    emailBodyString = fileUtil.getClasspathFileString(installationEmailWrapper.notificationType.fileName);
                    emailBodyString = emailBodyString.replaceAll("@UPDATED_DATE", dateFormat.format(new Date()));
                    break;
                case INSTALLATION_SET_INACTIVE:
                    emailBodyString = fileUtil.getClasspathFileString(installationEmailWrapper.notificationType.fileName);
                    emailBodyString = emailBodyString.replaceAll("@UPDATED_DATE", dateFormat.format(new Date()));
                    break;
                default:
                    emailBodyString = fileUtil.getClasspathFileString(installationEmailWrapper.notificationType.fileName);
                    emailBodyString = emailBodyString.replaceAll("@CLOSED_DATE", dateFormat.format(new Date()));
                    break;
            }

            emailMessage.bcc.addAll(installationEmailWrapper.emails);
            emailMessage.subject = installationEmailWrapper.notificationType.subject;

            emailBodyString = emailBodyString.replaceAll("@NAME", installationEmailWrapper.name);
            emailBodyString = emailBodyString.replaceAll("@INSTALLATION_NAME", installationEmailWrapper.installation.name);
            emailMessage.body = updateEmailBody(emailBodyString);
        } catch (Exception e) {
            if (installationEmailWrapper.notificationType != null) {
                throw new ApplicationException("Could not load " + installationEmailWrapper.notificationType.fileName + " from class path", e);
            } else {
                throw new ApplicationException("Could not load an installationEmailWrapper notificationType from class path, notificationType is null", e);
            }
        }

        return emailMessage;
    }

    private String updateEmailBody(String emailBodyString) {
        String val;
        if (getCurrentUser() == null) {
            val = emailBodyString.replaceAll("@USER_NAME", "Logicole User");
        } else {
            String[] names = getCurrentUser().fullName.split(",");
            val = emailBodyString.replaceAll("@USER_NAME", names[1] + " " + names[0]);
        }
        return val;
    }

    public EmailMessage getSiteEmailNotification(SiteEmailWrapper siteEmailWrapper) throws ApplicationException {
        EmailMessage emailMessage = new EmailMessage();
        String emailBodyString;
        EDateFormat dateFormat = EDateFormat.FRIENDLY;

        if ( siteEmailWrapper.notificationType == null ) {
            throw new ApplicationException("Could not load an siteEmailWrapper notificationType from class path, notificationType is null");
        }
        
        try {
            switch (siteEmailWrapper.notificationType){
                case SITE_CREATE:
                    emailBodyString = fileUtil.getClasspathFileString(siteEmailWrapper.notificationType.fileName);
                    emailBodyString = emailBodyString.replaceAll("@CREATED_DATE", dateFormat.format(siteEmailWrapper.site.createdDate));
                    break;
                case SITE_SET_ACTIVE:
                    emailBodyString = fileUtil.getClasspathFileString(siteEmailWrapper.notificationType.fileName);
                    emailBodyString = emailBodyString.replaceAll("@UPDATED_DATE", dateFormat.format(new Date()));
                    break;
                case SITE_SET_INACTIVE:
                    emailBodyString = fileUtil.getClasspathFileString(siteEmailWrapper.notificationType.fileName);
                    emailBodyString = emailBodyString.replaceAll("@UPDATED_DATE", dateFormat.format(new Date()));
                    break;
                default:
                    emailBodyString = fileUtil.getClasspathFileString(siteEmailWrapper.notificationType.fileName);
                    emailBodyString = emailBodyString.replaceAll("@CLOSED_DATE", dateFormat.format(new Date()));
                    break;
            }

            emailMessage.bcc.addAll(siteEmailWrapper.emails);
            emailMessage.subject = siteEmailWrapper.notificationType.subject;

            emailBodyString = emailBodyString.replaceAll("@NAME", siteEmailWrapper.name);
            emailBodyString = emailBodyString.replaceAll("@SITE_NAME", siteEmailWrapper.site.name);
            emailMessage.body = updateEmailBody(emailBodyString);

        } catch (Exception e) {
        	throw new ApplicationException("Could not load " + siteEmailWrapper.notificationType.fileName + " from class path", e);
        }

        return emailMessage;
    }

    public boolean isInstallationCodeUnique(String code) {
        boolean isUnique = true;
        List<String> codes = installationDao.getDistinct("code");
        for (String eachCode : codes) {
            if (eachCode.equalsIgnoreCase(code)) {
                isUnique = false;
                break;
            }
        }
        return isUnique;
    }

    public boolean isInstallationCodeCheckRequired(String organizationAncestry){
        boolean checkRequired = false;
        String checkConfigValue = getConfigValue("installationCodeCheck");
        checkRequired = organizationAncestry.contains(checkConfigValue);
        return checkRequired;
    }

    public boolean isSiteCodeUnique(String code) {
        return isSiteFieldUnique(code, "code");
    }

    public boolean isSiteIdUnique(String id) {
        return isSiteFieldUnique(id, "rpsuid");
    }

    private boolean isSiteFieldUnique(String fieldValue, String fieldName) {
        boolean isUnique = true;
        List<String> values = siteDao.getDistinct(fieldName);
        for (String value : values) {
            if (value.equalsIgnoreCase(fieldValue)) {
                isUnique = false;
                break;
            }
        }
        return isUnique;
    }

    public Installation getInstallationByOrganizationRefId(String organizationId) {
        return installationDao.getInstallationByOrganizationRefId(organizationId);
    }

    public List<String> getSiteIdsByOrganization(String organizationId, Boolean isActive) {
        List<ObjectId> siteIds = siteDao.getSiteIdsByOrganization(organizationId, isActive);
        return siteIds.stream().map(ObjectId::toHexString).collect(Collectors.toList());
    }

    public List<String> getSiteIdsByActiveStatus(Boolean isActive) {
        List<ObjectId> siteIds = siteDao.getSiteIdsByActiveStatus(isActive);
        return siteIds.stream().map(ObjectId::toHexString).collect(Collectors.toList());
    }

    public List<Site> getSitesForInstallation(@NotNull String installationId){
        return siteDao.getSitesForInstallation(installationId);
    }

    
    public List<Site> getSitesByInstallationId(String installationId, Boolean isActive) {
    	String userCurrentOrgId = getCurrentUser().currentOrgId;
    	if ( OrganizationConstants.isRootOrDevUser(userCurrentOrgId)) {
    		userCurrentOrgId = null;
    	}
        return siteDao.getSitesByInstallationId(installationId, isActive, userCurrentOrgId);
    }
    
	public List<Site> getAllSitesByUserOrgId(String organizationId) {
        return siteDao.getAllSitesByUserOrgId(organizationId);
	}

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        String refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;
        String siteUpdateMessage = "Updated {} {} in {} Site(s)";

        switch (refObjectName) {
            case "InstallationRef":
                var installationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), InstallationRef.class);
                id = installationRef.getId();

                count = siteDao.updateInstallationRefs(installationRef);
                logger.info(siteUpdateMessage, refObjectName, id, count);

                break;
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = installationDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} Installation(s)", refObjectName, id, count);

                count = siteDao.updateOrgRefs(organizationRef);
                logger.info(siteUpdateMessage, refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update Facility data reference", refObjectName);
                break;
        }
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        return config != null ? config.value : null;
    }
}
