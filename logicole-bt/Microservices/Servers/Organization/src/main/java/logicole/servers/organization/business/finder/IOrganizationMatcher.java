package logicole.servers.organization.business.finder;

import logicole.common.datamodels.organization.Organization;

public interface IOrganizationMatcher<T> {

    T matches(Organization node);
    ESearchDirection getSearchDirection();
    boolean checkStartOrgMatch();
}
