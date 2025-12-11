package logicole.servers.maintenance.business.validator;


import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BaseMaintenanceValidator {
    protected static final String IS_REFERENCED_IN_ACTIVE_PROCEDURE = "%s is referenced in an active Maintenance Procedure. Cannot delete.";
    private static final String UNABLE_TO_UPDATE_IF_NOT_AT_SITE = "This record may not be updated for different site.";
    private static final String UNABLE_TO_UPDATE_IF_ORG_IS_DIFFERENT = "This record may not be updated except by the owning organization.";
    private static final String USER_NODE_ID_CANNOT_BE_NULL = "User Org Node Id cannot be null";

    protected void throwExceptionIfHoursAreInvalid(float hours, String message) {
        throwExceptionIfTrue(hours < 0.0f || hours > 999.9f, message);
    }

    protected void throwExceptionIfNull(Object object, String message) {
        throwExceptionIfTrue(object == null, message);
    }

    protected void throwExceptionIfTrue(boolean value, String message) {
        if (value) {
            throw new ValidationException(message);
        }
    }

    protected void throwExceptionIfFalse(boolean value, String message) {
        if (!value) {
            throw new ValidationException(message);
        }
    }

    protected void throwExceptionIfBlankOrNull(String value, String message) {
        throwExceptionIfTrue(StringUtil.isBlankOrNull(value), message);
    }

    protected void throwExceptionIfNotAtSite(String userSiteOrgNodeId, String recordSiteOrgNodeId) {
        throwExceptionIfTrue(!userSiteOrgNodeId.equals(recordSiteOrgNodeId), UNABLE_TO_UPDATE_IF_NOT_AT_SITE);
    }

    protected void throwExceptionIfUserOrgNodeIsNull(String userOrgNodeId) {
        throwExceptionIfBlankOrNull(userOrgNodeId, USER_NODE_ID_CANNOT_BE_NULL);
    }

    protected void throwExceptionIfOrgNodeIsDifferent(String userNodeId, String recordNodeId) {
        throwExceptionIfTrue(!userNodeId.equals(recordNodeId), UNABLE_TO_UPDATE_IF_ORG_IS_DIFFERENT);
    }
}
