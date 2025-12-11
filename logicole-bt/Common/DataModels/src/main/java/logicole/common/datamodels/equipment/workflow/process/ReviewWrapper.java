package logicole.common.datamodels.equipment.workflow.process;

import logicole.common.datamodels.notification.EmailMessage;

import java.util.ArrayList;
import java.util.List;

public class ReviewWrapper {
    public Review review;
    public List<EmailMessage> messages = new ArrayList<>();
}
