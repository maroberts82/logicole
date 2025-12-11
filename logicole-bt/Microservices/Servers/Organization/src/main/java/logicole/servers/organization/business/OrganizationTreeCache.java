package logicole.servers.organization.business;

import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationType;
import logicole.servers.organization.dao.OrganizationDao;

import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class OrganizationTreeCache {

    private static final int MAX_LEVEL = 10000; // an arbitrarily large level value

    @Inject
    private OrganizationDao organizationDao;

    private Map<String, Organization> organizationTreeMap = new HashMap<>();

    List<Organization> findOrganizationsInScope(String organizationTypeId, List<String> scopeList) {
        Map<String, Organization> organizationsFoundMap = new HashMap<>();
        this.getCachedOrganizationTreeMap(false);

        for (String organizationScope : scopeList) {
            Organization scopedRoot = organizationDao.findById(organizationScope);
            traverseTreeCollectOrganizationsByType(organizationsFoundMap, scopedRoot, organizationTypeId,
                    OrganizationConstants.SITE_ORG_TYPE_ID);
        }

        return new ArrayList<>(organizationsFoundMap.values());
    }

    void refreshOrganizationCache() {
        this.getCachedOrganizationTreeMap(true);
    }

    private Map<String, Organization> getCachedOrganizationTreeMap(boolean refresh) {
        if (refresh || null == organizationTreeMap || organizationTreeMap.size() == 0) {
            organizationTreeMap = organizationDao.getScopedTreeMap();
        }
        return organizationTreeMap;
    }

    List<Organization> findOrganizationsInTree(String startingOrganizationId) {
        List<Organization> organizationsFound = new ArrayList<>();
        this.getCachedOrganizationTreeMap(false);

        Organization startingOrganizationDo = organizationDao.findById(startingOrganizationId);
        traverseTreeOrganizationCollection(organizationsFound, startingOrganizationDo, MAX_LEVEL);

        return organizationsFound;
    }

    List<Organization> findOrganizationsInTreeAtOrBelowTypeLevel(String startingOrganizationId, OrganizationType orgType) {
        List<Organization> organizationsFound = new ArrayList<>();
        this.getCachedOrganizationTreeMap(false);

        Organization startingOrganizationDo = organizationDao.findById(startingOrganizationId);
        traverseTreeOrganizationCollection(organizationsFound, startingOrganizationDo, orgType.level);

        return organizationsFound;
    }

    private void traverseTreeCollectOrganizationsByType(Map<String, Organization> organizationsFoundMap,
                                                        Organization organization, String organizationTypeId,
                                                        String stopOrganizationTypeRefId) {
        String id = organization.getId();
        if (organizationTypeId.equals(organization.nodeTypeRef.getId())) {
            organizationsFoundMap.put(id, organization);
        }

        if (!organization.nodeTypeRef.getId().equals(stopOrganizationTypeRefId)) {
            for (String childId : organization.getChildIds()) {
                Organization childOrganization = organizationTreeMap.get(childId);
                if (null != childOrganization) {
                    traverseTreeCollectOrganizationsByType(organizationsFoundMap, childOrganization, organizationTypeId,
                            stopOrganizationTypeRefId);
                }
            }
        }
    }

    private void traverseTreeOrganizationCollection(List<Organization> organizationsFoundList,
                                                    Organization organization, int level) {
        if (organization.nodeTypeRef.level <= level) {
            organizationsFoundList.add(organization);
        }
        if (organization.getChildIds() != null) {
            for (String childId : organization.getChildIds()) {
                Organization childOrganization = organizationTreeMap.get(childId);
                if (null != childOrganization) {
                    traverseTreeOrganizationCollection(organizationsFoundList, childOrganization, level);
                }
            }
        }
    }

}
