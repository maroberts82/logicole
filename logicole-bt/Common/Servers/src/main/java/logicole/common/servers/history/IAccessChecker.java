package logicole.common.servers.history;

import logicole.common.datamodels.history.ApplicationHistory;

public interface IAccessChecker {
    void checkAccess(ApplicationHistory applicationHistory);
}
