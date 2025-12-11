package logicole.servers.organization.business.finder;

import logicole.common.datamodels.organization.*;
import logicole.common.general.util.ListUtil;

public class ServiceProviderRefMatcher implements IOrganizationMatcher<ServiceProviderRef> {

    private String startNodeId;
    private String providerType;
    private ESearchDirection searchDirection;
    private boolean doStartOrgMatch;

    public ServiceProviderRefMatcher(String startNodeId, String providerType, ESearchDirection direction, boolean doStartOrgMatch) {
        this.startNodeId = startNodeId;
        this.providerType = providerType;
        this.searchDirection = direction;
        this.doStartOrgMatch = doStartOrgMatch;
    }

    @Override
    public ServiceProviderRef matches(Organization org) {
        ServiceProviderRef retVal = null;

        if (!ListUtil.isEmpty(org.serviceProviderRefs)) {
            for (ServiceProviderRef provider : org.serviceProviderRefs) {
                if (provider.id.equals(this.providerType)) {
                    retVal = provider;
                }
            }
        }

        return retVal;
    }

    @Override
    public ESearchDirection getSearchDirection() {
        return  searchDirection;
    }
    @Override
    public boolean checkStartOrgMatch() {
        return doStartOrgMatch;
    }

}
