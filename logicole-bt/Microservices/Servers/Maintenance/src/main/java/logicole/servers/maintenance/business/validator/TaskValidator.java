package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.procedure.Task;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TaskValidator {

    public void validate(Task task) {
        validateNotNull(task);
        validateTaskStatementValid(task);
    }

    private void validateNotNull(Task task) {
        if (task == null) {
            throw new ValidationException("Task cannot be null");
        }
    }

    private void validateTaskStatementValid(Task task) {
        if (StringUtil.isBlankOrNull(task.statement)) {
            throw new ValidationException("Task Statement is required");
        }
    }
}
