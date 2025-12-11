package logicole.gateway.services.abi.stagingrequest;

import logicole.common.datamodels.abi.staging.ProcessingMessage;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.RequestScoped;

@RequestScoped
public class LogAccumulator {

    List<ProcessingMessage> messages = new ArrayList<>();

    public void addMessage(String category, String requestId, String msg) {
        ProcessingMessage message = new ProcessingMessage(category, requestId, msg);
        messages.add(message);
    }

    public List<ProcessingMessage> getAll() {
        return messages;
    }

    public void clear() {
        messages.clear();
    }
}
