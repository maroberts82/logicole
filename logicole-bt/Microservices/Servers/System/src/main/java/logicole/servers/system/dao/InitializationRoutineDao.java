
package logicole.servers.system.dao;

import logicole.common.datamodels.history.ApplicationHistory;
import logicole.common.datamodels.system.InitializationRoutine;

import javax.enterprise.context.Dependent;

@Dependent
public class InitializationRoutineDao extends BaseSystemDao<InitializationRoutine> {

    public InitializationRoutineDao() {
        super(InitializationRoutine.class, "InitializationRoutine", false);
    }

}
