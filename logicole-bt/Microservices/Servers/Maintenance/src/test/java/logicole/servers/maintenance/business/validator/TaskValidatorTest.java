package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.procedure.Task;
import logicole.common.general.exception.ValidationException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class TaskValidatorTest {

    @Spy
    public TaskValidator taskValidator;

    public Task task;

    @Before
    public void setup() {
        task = new Task();
        task.taskId = "testID";
        task.statement = "test statement";
        task.text = "test text";
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenTaskIsNull() {
        taskValidator.validate(null);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenTaskStatementIsNull() {
        task.statement = null;
        taskValidator.validate(task);
    }

    @Test(expected = ValidationException.class)
    public void shouldThrowExceptionWhenTaskStatementIsBlank() {
        task.statement = " ";
        taskValidator.validate(task);
    }

    @Test
    public void shouldDoNothingWhenTaskIsValid() {
        taskValidator.validate(task);
        assertTrue(true);
    }

}