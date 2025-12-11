package logicole.common.datamodels.abi;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ABiToSiteRecordLinkResult implements Serializable {
    public boolean updateWasSuccessful;
    public List<String> messages;
    private static final long serialVersionUID = 1L;

    public ABiToSiteRecordLinkResult() {
        messages = new ArrayList<>();
    }
}