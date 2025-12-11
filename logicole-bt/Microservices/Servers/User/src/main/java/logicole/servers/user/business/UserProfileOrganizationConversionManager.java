package logicole.servers.user.business;


import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.user.FMUserOrganizationConversionResponse;
import logicole.common.datamodels.user.FMUserOrganizationWrapper;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.servers.business.BaseManager;
import logicole.servers.user.dao.FMUserOrganizationConversionResponseDao;
import logicole.servers.user.dao.UserBackupDao;
import logicole.servers.user.dao.UserDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class UserProfileOrganizationConversionManager extends BaseManager {

    @Inject
    private UserManager userManager;
    @Inject
    private UserBackupDao userBackupDao;
    @Inject
    private UserDao userDao;
    @Inject
    private FMUserOrganizationConversionResponseDao fmUserOrganizationConversionResponseDao;

    private int conversionStatus;

    public void updateFMInstallationUserOrganizations(FMUserOrganizationWrapper organizationWrapper) {
        updateFmInstallationUsers(organizationWrapper);
    }


    public void updateFMServiceUserOrganizations(boolean makeBackup, FMUserOrganizationWrapper organizationWrapper) {
        if (makeBackup) {
            userBackupDao.backupAppUserProfileCollection();
        }

        updateFmServiceUsers(organizationWrapper);
    }

    public void updateFMSiteUserOrganizations(boolean makeBackUp, FMUserOrganizationWrapper organizationWrapper) {

        if (makeBackUp) {
            userBackupDao.backupAppUserProfileCollection();
        }
        updateFmSiteUsers(organizationWrapper);
    }

    public List<FMUserOrganizationConversionResponse> getFMUserOrganizationConversions() {
        return fmUserOrganizationConversionResponseDao.findAll();
    }

    private void updateFmServiceUsers(FMUserOrganizationWrapper organizationWrapper) {

        List<UserProfile> fmServiceUsers = userManager.getUsersByNodeTypeId(organizationWrapper.fmServiceType.getId());
        String fmNavy = organizationWrapper.mappedFMOrgIds.get(OrganizationConstants.FM_NAVY);
        OrganizationRef navy = organizationWrapper.mappedOrgRefs.get(OrganizationConstants.NAVY);
        String fmArmy = organizationWrapper.mappedFMOrgIds.get(OrganizationConstants.FM_ARMY);
        OrganizationRef army = organizationWrapper.mappedOrgRefs.get(OrganizationConstants.ARMY);
        String fmAirForce = organizationWrapper.mappedFMOrgIds.get(OrganizationConstants.FM_AIR_FORCE);
        OrganizationRef airForce = organizationWrapper.mappedOrgRefs.get(OrganizationConstants.AIR_FORCE);
        String fmMarineCorp = organizationWrapper.mappedFMOrgIds.get(OrganizationConstants.FM_MARINES);
        OrganizationRef marineCorp = organizationWrapper.mappedOrgRefs.get(OrganizationConstants.MARINES);

        fmServiceUsers.forEach(fmUser -> {
            if (this.userResponseExists(fmUser.getId())) {
                return;
            }
            boolean updateUser = true;
            FMUserOrganizationConversionResponse response = new FMUserOrganizationConversionResponse();

            response.oldNodeTypeRef = fmUser.nodeTypeRef;
            response.oldOrganizationRef = fmUser.currentNodeRef;
            fmUser.nodeTypeRef = organizationWrapper.serviceType.getRef();
            response.messages.add(String.format("Old Current Node ref %s %s %s", fmUser.currentNodeRef.name, fmUser.firstName,
                    fmUser.lastName));

            if (fmUser.currentNodeRef.id.equalsIgnoreCase(fmAirForce)) {
                fmUser.currentNodeRef = airForce;
            } else if (fmUser.currentNodeRef.id.equalsIgnoreCase(fmArmy)) {
                fmUser.currentNodeRef = army;
            } else if (fmUser.currentNodeRef.id.equalsIgnoreCase(fmNavy)) {
                fmUser.currentNodeRef = navy;
            } else if (fmUser.currentNodeRef.id.equalsIgnoreCase(fmMarineCorp)) {
                fmUser.currentNodeRef = marineCorp;
            } else {
                response.messages.add(String.format("Could not assign current node ref for user %s %s %s", fmUser.firstName,
                        fmUser.lastName, fmUser.profileName));
                updateUser = false;
                this.conversionStatus = 0;
            }
            if (updateUser) {
                this.conversionStatus += 1;
                response.messages.add(String.format("New Current Node ref %s %s %s", fmUser.currentNodeRef.name, fmUser.firstName,
                        fmUser.lastName));
            }

            setResponse(organizationWrapper, fmUser, updateUser, response);

        });

    }


    private void updateFmInstallationUsers(FMUserOrganizationWrapper organizationWrapper) {
        List<UserProfile> fmInstallationUsers = userManager.getUsersByNodeTypeId(OrganizationConstants.RP_INSTALLATION_ORG_TYPE_ID);

        fmInstallationUsers.forEach(fmUser -> {
            if (this.userResponseExists(fmUser.getId())) {
                return;
            }
            boolean updateUser = true;
            FMUserOrganizationConversionResponse response = new FMUserOrganizationConversionResponse();
            response.oldNodeTypeRef = fmUser.nodeTypeRef;
            response.oldOrganizationRef = fmUser.currentNodeRef;

            response.messages.add(String.format("Looking for an Installation Logistics current node ref for RP node %s %s",
                    response.oldOrganizationRef.name, response.oldOrganizationRef.nodeIdentifier));

            fmUser.nodeTypeRef = organizationWrapper.siteType.getRef();
            Organization fmOrg = this.getFMOrganizationFromRef(fmUser.currentNodeRef, organizationWrapper);
            if (Objects.nonNull(fmOrg)) {
                OrganizationRef currentNodeRef = findInstallationLogisticsOrganizationRef(fmOrg, organizationWrapper.logisticsNodeRefs);
                if (Objects.nonNull(currentNodeRef)) {
                    fmUser.currentNodeRef = currentNodeRef;
                    response.messages.add(String.format("Found a Logistics current node ref equivalent: %s %s",
                            fmUser.currentNodeRef.name, fmUser.currentNodeRef.nodeIdentifier));
                    this.conversionStatus += 1;
                } else {
                    updateUser = false;
                    response.messages.add(String.format("Unable to find an Installation Logistics current node ref for RP node %s %s",
                            fmUser.currentNodeRef.name, fmUser.currentNodeRef.nodeIdentifier));

                }
            } else {
                updateUser = false;
                this.conversionStatus = 0;
            }

            setResponse(organizationWrapper, fmUser, updateUser, response);

        });

    }

    private void updateFmSiteUsers(FMUserOrganizationWrapper organizationWrapper) {
        List<UserProfile> fmSiteUsers = new ArrayList<>(userManager.getUsersByNodeTypeId(OrganizationConstants.RP_INSTALLATION_SITE_ORG_TYPE_ID)); // .limit(150)

        fmSiteUsers.forEach(fmUser -> {
            if (this.userResponseExists(fmUser.getId())) {
                return;
            }
            boolean updateUser = true;
            FMUserOrganizationConversionResponse response = new FMUserOrganizationConversionResponse();
            response.oldNodeTypeRef = fmUser.nodeTypeRef;
            response.oldOrganizationRef = fmUser.currentNodeRef;

            response.messages.add(String.format("Looking for an Site Logistics current node ref for RP node %s %s",
                    response.oldOrganizationRef.name, response.oldOrganizationRef.nodeIdentifier));

            fmUser.nodeTypeRef = organizationWrapper.siteType.getRef();
            Organization fmOrg = this.getFMOrganizationFromRef(fmUser.currentNodeRef, organizationWrapper);
            if (Objects.nonNull(fmOrg)) {
                OrganizationRef currentNodeRef = findSiteLogisticsOrganizationRef(fmOrg, organizationWrapper.logisticsNodeRefs,
                        organizationWrapper.sites, response);
                if (Objects.nonNull(currentNodeRef)) {
                    fmUser.currentNodeRef = currentNodeRef;
                    response.messages.add(String.format("Found a Logistics current node ref equivalent: %s %s",
                            fmUser.currentNodeRef.name, fmUser.currentNodeRef.nodeIdentifier));
                    this.conversionStatus += 1;
                } else {
                    updateUser = false;
                }
            } else {
                updateUser = false;
                this.conversionStatus = 0;
            }

            setResponse(organizationWrapper, fmUser, updateUser, response);

        });

    }

    private void setResponse(FMUserOrganizationWrapper organizationWrapper,
                             UserProfile fmUser, boolean updateUser, FMUserOrganizationConversionResponse response) {
            if (updateUser) {
                int beforeScopedCount = fmUser.scopeNodeRefs.size();
                this.updateScopedNodeRefs(fmUser, organizationWrapper.fmNodeRefs, response, organizationWrapper);

                this.removeInvalidNodeRefs(fmUser, organizationWrapper, response);

                int afterScopedCount = fmUser.scopeNodeRefs.size();
                if (this.conversionStatus > 0 && (beforeScopedCount == afterScopedCount)) {
                    this.conversionStatus += 1;
                }



                UserProfile savedProfile = userDao.save(fmUser);

                response.newNodeTypeRef = savedProfile.nodeTypeRef;
                response.newOrganizationRef = savedProfile.currentNodeRef;
                response.messages.add(String.format("Updated %s %s organization refs and node type", fmUser.firstName, fmUser.lastName));
                this.setResponseConversionStatus(response, this.conversionStatus);
                this.conversionStatus = 0;


            } else {
                response.messages.add(String.format("Could not update fm user %s  %s", fmUser.firstName, fmUser.lastName));
                response.conversionStatus = "unable to convert";
            }

            this.setUserDetailResponse(fmUser, response);
            fmUserOrganizationConversionResponseDao.insert(response);
            organizationWrapper.validScopedNodeRefs.clear();

    }

    private Organization getFMOrganizationFromRef(OrganizationRef organizationRef,
                                                  FMUserOrganizationWrapper organizationWrapper) {
        return organizationWrapper.fmOrganizations.stream().filter(t -> t.getId().equalsIgnoreCase(organizationRef.id))
                .findFirst().orElse(null);
    }

    private void updateScopedNodeRefs(UserProfile userProfile, List<OrganizationRef> fmNodeRefs,
                                      FMUserOrganizationConversionResponse response, FMUserOrganizationWrapper organizationWrapper) {

            userProfile.scopeNodeRefs.forEach(nodeRef -> {
                if (this.scopedNodeRefIsRpNode(nodeRef, fmNodeRefs)) {
                    response.messages.add(String.format("Found RP node %s %s in Scoped Node Refs", nodeRef.name, nodeRef.id));
                    response.oldScopedOrganizationRefs.add(nodeRef);
                    Organization org = this.getFMOrganizationFromRef(nodeRef, organizationWrapper);
                    setScopedNodeRefs(response, organizationWrapper, org);
                } else if (this.scopedNodeRefIsLogisticsNode(nodeRef, organizationWrapper.logisticsNodeRefs)) {
                    response.messages.add(String.format("Found existing valid node %s %s in Scoped Node Refs", nodeRef.name, nodeRef.id));
                    response.oldScopedOrganizationRefs.add(nodeRef);
                    if (!this.hasValidScopedNodeRef(nodeRef, organizationWrapper)) {
                        organizationWrapper.validScopedNodeRefs.add(nodeRef);
                    }

                } else {
                    response.messages.add(String.format("Scoped Node Ref %s is not an RP or valid current node", nodeRef.name));
                    response.oldScopedOrganizationRefs.add(nodeRef);
                }

            });
    }


    private void setScopedNodeRefs(FMUserOrganizationConversionResponse response, FMUserOrganizationWrapper organizationWrapper, Organization org) {
        if (Objects.nonNull(org)) {
            OrganizationRef logisticsRef = this.getOrganizationRefFromDmlssKey(org, organizationWrapper.logisticsNodeRefs);
            if (Objects.isNull(logisticsRef)) {
                logisticsRef = this.getServiceNodeRef(org.getRef(), organizationWrapper);
            }
            if (Objects.nonNull(logisticsRef) && !this.hasValidScopedNodeRef(logisticsRef, organizationWrapper)) {
                organizationWrapper.validScopedNodeRefs.add(logisticsRef);
                response.messages.add(String.format("Adding valid equivalent node %s %s to Scoped Node Refs", logisticsRef.name, logisticsRef.id));
            }
        }
    }

    private OrganizationRef getServiceNodeRef(OrganizationRef nodeRef, FMUserOrganizationWrapper organizationWrapper) {
        OrganizationRef ref;
        if (nodeRef.id.equalsIgnoreCase(organizationWrapper.mappedFMOrgIds.get(OrganizationConstants.FM_ARMY))) {
            ref = organizationWrapper.mappedOrgRefs.get(OrganizationConstants.ARMY);
        } else if (nodeRef.id.equalsIgnoreCase(organizationWrapper.mappedFMOrgIds.get(OrganizationConstants.FM_AIR_FORCE))) {
            ref = organizationWrapper.mappedOrgRefs.get(OrganizationConstants.AIR_FORCE);
        } else if (nodeRef.id.equalsIgnoreCase(organizationWrapper.mappedFMOrgIds.get(OrganizationConstants.FM_NAVY))) {
            ref = organizationWrapper.mappedOrgRefs.get(OrganizationConstants.NAVY);
        } else if (nodeRef.id.equalsIgnoreCase(organizationWrapper.mappedFMOrgIds.get(OrganizationConstants.FM_MARINES))) {
            ref = organizationWrapper.mappedOrgRefs.get(OrganizationConstants.MARINES);
        } else {
            ref = null;
        }
        return ref;
    }


    private void removeInvalidNodeRefs(UserProfile fmUser, FMUserOrganizationWrapper organizationWrapper, FMUserOrganizationConversionResponse response) {
        fmUser.scopeNodeRefs.clear();
        if (!organizationWrapper.validScopedNodeRefs.isEmpty()) {
            fmUser.scopeNodeRefs.addAll(organizationWrapper.validScopedNodeRefs);
            response.newScopedOrganizationRefs.addAll(organizationWrapper.validScopedNodeRefs);
        } else {
           fmUser.scopeNodeRefs.add(fmUser.currentNodeRef);
           response.newScopedOrganizationRefs.add(fmUser.currentNodeRef);
           response.messages.add(String.format("No valid scoped node refs found, adding current node ref %s %s", fmUser.currentNodeRef.name, fmUser.currentNodeRef.id));

        }

    }

    private boolean hasValidScopedNodeRef(OrganizationRef logisticsRef,  FMUserOrganizationWrapper organizationWrapper) {
        return organizationWrapper.validScopedNodeRefs.stream().anyMatch(t -> t.id.equalsIgnoreCase(logisticsRef.id));

    }

    private void setUserDetailResponse(UserProfile userProfile, FMUserOrganizationConversionResponse response) {
        response.email = userProfile.email;
        response.userId = userProfile.getId();
        response.firstName = userProfile.firstName;
        response.lastName = userProfile.lastName;
        response.expirationDate = userProfile.profileExpirationDate;
        response.profileName = userProfile.profileName;
        response.pkiDn = userProfile.pkiDn;
        response.phoneNumbers = userProfile.phoneNumbers;
    }

    private boolean scopedNodeRefIsRpNode(OrganizationRef scopedNodeRef, List<OrganizationRef> fmNodeRefs) {
        return fmNodeRefs.stream().anyMatch(t -> t.id.equalsIgnoreCase(scopedNodeRef.id));
    }

    private boolean scopedNodeRefIsLogisticsNode(OrganizationRef scopedNodeRef, List<OrganizationRef> logisticsNodeRefs) {
        return logisticsNodeRefs.stream().anyMatch(t -> t.id.equalsIgnoreCase(scopedNodeRef.id));
    }


    private OrganizationRef findInstallationLogisticsOrganizationRef(Organization fmOrganization,
                                                                     List<OrganizationRef> logisticsNodeRefs) {
        OrganizationRef orgRef;
        if (Objects.nonNull(fmOrganization) && Objects.nonNull(fmOrganization.dmlssKey)) {
            orgRef = getOrganizationRefFromDmlssKey(fmOrganization, logisticsNodeRefs);
        } else {
            orgRef = null;
        }

        return orgRef;

    }

    private OrganizationRef getOrganizationRefFromDmlssKey(Organization fmOrganization, List<OrganizationRef> logisticsNodeRefs) {
        OrganizationRef orgRef = null;
        if (Objects.nonNull(fmOrganization) && Objects.nonNull(fmOrganization.dmlssKey)) {
            String dmlssKey = fmOrganization.dmlssKey;
            int indexOf = dmlssKey.indexOf('.');
            if (indexOf > 0) {
                dmlssKey = dmlssKey.substring(0, indexOf);
            }
            String finalDmlssKey = dmlssKey;
            orgRef = logisticsNodeRefs.stream().filter(t -> t.nodeIdentifier.equalsIgnoreCase(finalDmlssKey)).findFirst().orElse(null);
        }
        return orgRef;
    }

    private OrganizationRef findSiteLogisticsOrganizationRef(Organization fmOrganization, List<OrganizationRef> logisticsNodeRefs,
                                                             List<Site> sites, FMUserOrganizationConversionResponse response) {
        OrganizationRef orgRef;
        if (fmOrganization.nodeTypeRef.id.equalsIgnoreCase(OrganizationConstants.RP_INSTALLATION_SITE_ORG_TYPE_ID)) {
            String nodeIdentifier = fmOrganization.nodeIdentifier;
            Site site = sites.stream().filter(t -> t.rpsuid.equalsIgnoreCase(nodeIdentifier)).findFirst().orElse(null);
            if (Objects.nonNull(site) && Objects.nonNull(site.siteDodaac) && !site.siteDodaac.isEmpty()) {
                String firstDodaac = site.siteDodaac.get(0);
                orgRef = logisticsNodeRefs.stream().filter(t -> t.nodeIdentifier.equalsIgnoreCase(firstDodaac)).findFirst().orElse(null);
                response.messages.add(String.format("Found Site %s %s using the rpsuid %s", site.name, site.getId(), site.rpsuid));
                if (Objects.nonNull(orgRef)) {
                    if (site.siteDodaac.size() > 1) {
                        response.messages.add(String.format("Site %s has %d DODAACs using %s to assign current node ref", site.name,
                                site.siteDodaac.size(), site.siteDodaac.get(0)));
                        String formatMessage = getDodaacListFormat(site.siteDodaac);
                        response.messages.add(formatMessage);

                    } else {
                        response.messages.add(String.format("Site %s has 1 DODAAC using %s to assign current node ref", site.name,
                                site.siteDodaac.get(0)));
                    }

                } else {
                    response.messages.add(String.format("Unable to find a Site Logistics node for RP node %s %s", fmOrganization.getName(),
                            fmOrganization.nodeIdentifier));

                }

            } else {
                orgRef = null;
                response.messages.add(String.format("Unable to find a Site Logistics node for RP node %s %s", fmOrganization.getName(),
                        fmOrganization.nodeIdentifier));

            }

        } else {
            orgRef = null;
            // Should not get here unless query is incorrect
            response.messages.add(String.format("Not an FM Site Node Type %s, %s", fmOrganization.getName(), fmOrganization.getId()));
        }

        return orgRef;

    }

    private String getDodaacListFormat(List<String> dodaacs) {
        StringBuilder sb = new StringBuilder();
        sb.append("DODAACs: ");
        for (String dodaac : dodaacs) {
            sb.append(dodaac);
            sb.append(" ");
        }
        return sb.toString();
    }

    private boolean userResponseExists(String userId) {
        return fmUserOrganizationConversionResponseDao.userResponseExists(userId);
    }


    public Boolean clearConversionResults() {
        fmUserOrganizationConversionResponseDao.deleteAll();
        return true;
    }

    public void setResponseConversionStatus(FMUserOrganizationConversionResponse response, int value) {
            response.conversionStatus = (value < 2 ? "partially converted" : "converted");
    }


}
