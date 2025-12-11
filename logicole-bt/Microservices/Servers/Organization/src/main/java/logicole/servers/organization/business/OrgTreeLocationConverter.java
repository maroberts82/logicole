package logicole.servers.organization.business;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.tree.TreeLocation;
import logicole.common.datamodels.general.tree.TreeVersion;
import logicole.common.datamodels.general.tree.VersionRef;
import logicole.common.datamodels.organization.Organization;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.servers.organization.dao.BaseOrganizationDao;
import logicole.servers.organization.dao.OrganizationDao;
import logicole.servers.organization.dao.TreeVersionDao;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class OrgTreeLocationConverter extends BaseManager {
    @Inject
    OrganizationDao organizationDao;

    @Inject
    OldOrgDao oldOrgDao;

    @Inject
    TreeVersionDao treeVersionDao;

    @Override
    protected void onInitialized() {
        super.onInitialized();

        convertAllOrgs();
    }

    private void convertAllOrgs() {
        Long recordCount = treeVersionDao.getRecordCount();
        if (recordCount > 0){
            logger.debug("Node conversion already done");
            return;
        }

        logger.info("Starting to convert organizations");
        TreeVersion treeVersion = new TreeVersion();

        treeVersion = treeVersionDao.save(treeVersion);
        VersionRef versionRef = treeVersion.getRef();

        try {
            List<Organization> allOrganizations = organizationDao.findAll();
            allOrganizations.stream()
                    .filter(org -> org.getCurrentTreeLocation() == null)
                    .forEach(org->convertOrg(versionRef, org));
        }
        // Fortify Note: Keeping the overly broad catch in place to ensure that organization conversion is not broken by
        //               removing the Exception catch.
        catch(Exception e){
            logger.error("Failed to convert all organizations - " + e.getMessage());
        }

        logger.info("Finished converting organizations");
    }

    private void convertOrg(VersionRef versionRef, Organization organization) {
        logger.info("Converting org {} ({})", organization.getName(), organization.getId());
        try {
            OldOrg oldOrg = oldOrgDao.findById(organization.getId());
            organization.setCurrentTreeLocation(versionRef, new TreeLocation(oldOrg.parentId, oldOrg.ancestry, oldOrg.childIds));
            organizationDao.update(organization, BaseMongoDao.ERefUpdateOptions.DO_NOT_SEND_REF_UPDATES);
        }
        // Fortify Note: Keeping the overly broad catch in place to ensure that organization conversion is not broken by
        //               removing the Exception catch.
        catch(Exception e){
            logger.error(String.format("Failed converting  %s (%s)", organization.getName(), organization.getId()), e);
        }
        logger.info("Converted org {} ({})", organization.getName(), organization.getId());

    }

    @Dependent
    public static class OldOrgDao extends BaseOrganizationDao<OldOrg>{

        public OldOrgDao() {
            super(OldOrg.class, "Node");
        }

    }


    public static class OldOrg extends PersistedEntity{
        public String parentId;
        public List<String> childIds;
        public String ancestry;
    }
}
