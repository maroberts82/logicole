package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class TextMessageEdi864LineItem {
    public Record200 record200;
    public List<Record210> record210s;

    public TextMessageEdi864LineItem() {record210s = new ArrayList<>();}
}
