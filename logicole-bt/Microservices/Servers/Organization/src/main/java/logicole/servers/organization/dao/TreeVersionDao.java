package logicole.servers.organization.dao;

import logicole.common.datamodels.general.tree.TreeVersion;
import logicole.common.datamodels.general.tree.VersionRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import javax.enterprise.context.Dependent;

@Dependent
public class TreeVersionDao extends BaseOrganizationDao<TreeVersion>{

    public TreeVersionDao() {
        super(TreeVersion.class, "TreeVersion", VersionRef.class);

    }

    public TreeVersion createNewVersion(TreeVersion treeVersion) {
        Query<TreeVersion> query = this.getQuery();
        TreeVersion previousTreeVersion = query.order(Sort.descending("versionNumber")).limit(1).get();
        treeVersion.versionNumber = previousTreeVersion.versionNumber+1;
        return insert(treeVersion);
    }
}
