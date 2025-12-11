package logicole.common.datamodels.finance;

import logicole.common.datamodels.organization.OrganizationRef;

public class AuthorizedOrg {
    public Boolean isDefault;
    public OrganizationRef nodeRef;
    public String costCenter;

    public AuthorizedOrg(){}
    public AuthorizedOrg(OrganizationRef ref, String costCenter) {
        this.nodeRef = ref;
        this.costCenter = costCenter;
    }
}