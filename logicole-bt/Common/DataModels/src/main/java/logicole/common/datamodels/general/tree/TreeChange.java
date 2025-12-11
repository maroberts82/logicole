package logicole.common.datamodels.general.tree;

import logicole.common.datamodels.organization.OrganizationRef;

public class TreeChange extends Change<OrganizationRef, TreeLocation>{
    public static TreeChange empty = new TreeChange();
}
