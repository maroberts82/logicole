package logicole.common.datamodels.equipment.workflow.state;

import logicole.common.datamodels.PersistedEntity;

import java.util.List;

public class StateRule extends PersistedEntity {

    public String category;
    public String userAction;
    public String apiCall;
    public String businessManager;
    public List<State> states;
}