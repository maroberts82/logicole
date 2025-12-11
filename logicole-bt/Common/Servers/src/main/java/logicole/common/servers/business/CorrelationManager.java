package logicole.common.servers.business;

import logicole.common.general.util.Stack;

import java.util.UUID;
import javax.enterprise.context.RequestScoped;

@RequestScoped
public class CorrelationManager {
    private Stack<String> stack = new Stack<>();

    public String start(String startingCorrelationId) {
        if (startingCorrelationId != null){
            stack.push(startingCorrelationId);
        }
        UUID uuid = UUID.randomUUID();
        String newCorrelationId = uuid.toString();
        String currentCorrelationId = getCurrentCorrelationId();
        stack.push(String.format("%s%s.", currentCorrelationId, newCorrelationId));
        return newCorrelationId;
    }

    private String getCorrelationId(int level) {
        return stack.peek(level);
    }

    public String getCurrentCorrelationId() {
        if (stack.size() == 0) {
            return ".";
        }

        return getCorrelationId(0);
    }

    public String getParentCorrelationId() {
        return getCorrelationId(1);
    }

    public String end() {
        return stack.pop();
    }

    public int getLevel(){
        return stack.size();
    }
}