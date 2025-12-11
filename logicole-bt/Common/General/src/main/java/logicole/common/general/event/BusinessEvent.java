package logicole.common.general.event;

import java.io.Serializable;
import java.util.Objects;

public class BusinessEvent implements Serializable{
    public String name;
    public String parameterJson;

    //TODO: From Tom - Get rid of this and make the parameters private when we know it isn't used (even from NiFi)
    public BusinessEvent(){}

    public BusinessEvent(String name, String parameterJson) {
        this.name = Objects.requireNonNullElse(name, "Unknown");
        this.parameterJson = parameterJson;
    }

    @Override
    public String toString() {
        return "BusinessEvent{" +
                "name='" + name + '\'' +
                ", parameterJson='" + parameterJson + '\'' +
                '}';
    }
}
