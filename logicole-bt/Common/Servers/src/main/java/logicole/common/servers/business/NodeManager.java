package logicole.common.servers.business;

import logicole.common.datamodels.general.tree.PersistedNode;

public class NodeManager extends BaseManager {

    // TODO: From Tom - Review this.  I don't like it.  I pulled it from OrgManager
    protected String getOrganizationAncestry(PersistedNode node) {
        String ancestry = "";

        if (node != null) {
            ancestry = node.getAncestry();
            if (ancestry == null || ancestry.isEmpty()) {
                ancestry = node.getId();
            }
        }

        return ancestry;
    }


}
