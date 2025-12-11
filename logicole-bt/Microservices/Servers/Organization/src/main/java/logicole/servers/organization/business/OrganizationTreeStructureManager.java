package logicole.servers.organization.business;


import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTreeStructure;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.organization.dao.OrganizationTreeStructureDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;


@ApplicationScoped
public class OrganizationTreeStructureManager extends BaseManager {

    @Inject
    private OrganizationTreeStructureDao organizationTreeStructureDao;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  organizationTreeStructureDao;
    }

    public List<OrganizationTreeStructure> getOrganizationTreeStructures(String orgId) {
        return organizationTreeStructureDao.getOrganizationTreeStructures(orgId);
    }

    public OrganizationTreeStructure getOrganizationTreeStructure(String orgTreeStructureId) {
        return organizationTreeStructureDao.findById(orgTreeStructureId);
    }

    public OrganizationTreeStructure createOrganizationTreeStructure(OrganizationTreeStructure organizationTreeStructure) {
        return organizationTreeStructureDao.insert(organizationTreeStructure);
    }

    public OrganizationTreeStructure updateOrganizationTreeStructure(OrganizationTreeStructure organizationTreeStructure) {
        return organizationTreeStructureDao.update(organizationTreeStructure);
    }

    public void deleteOrganizationTreeStructure(String organizationTreeStructureId) {
        OrganizationTreeStructure treeStructure = organizationTreeStructureDao.findById(organizationTreeStructureId);
        if (treeStructure != null) {
            organizationTreeStructureDao.delete(treeStructure);
        } else {
            throw new ApplicationException("Organization Tree Structure not found");
        }
    }

    List<OrganizationTreeStructure> getAllowedChildTypes(String agencyOrgId, String orgTypeId)  {
        return organizationTreeStructureDao.getAllowedChildTypes(agencyOrgId, orgTypeId);
    }

    OrganizationRef getOrganizationRefInUserOrganizationAncestry(String ancestry) {
        return organizationTreeStructureDao.getOrganizationRefIncludedInAncestry(ancestry);
    }

    boolean hasNodeStructure(String organizationId) {
        return organizationTreeStructureDao.hasNodeStructure(organizationId);
    }


}

