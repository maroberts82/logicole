package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.workflow.state.StateRule;

import javax.enterprise.context.Dependent;

@Dependent
public class StateRuleValidatorDao extends BaseEquipmentDao<StateRule> {

    private static final String COLLECTION_NAME = "EquipmentRequestWorkflowStateRule";

    public StateRuleValidatorDao() {
        super(StateRule.class, COLLECTION_NAME);
    }
}
