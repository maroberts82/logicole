package logicole.servers.communications.business.translation.datamodel.inbound;

import logicole.servers.communications.business.translation.datamodel.BaseInboundObject;

import java.util.ArrayList;
import java.util.List;

public class ApplicationAdviceEdi824 extends BaseInboundObject {
    public String controlNumber;
    public String statusCode;
    public List<String> notes;

    public ApplicationAdviceEdi824() {
        notes = new ArrayList<>();
    }
}
