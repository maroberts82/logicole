package logicole.common.datamodels.slep;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(value = JsonInclude.Include.ALWAYS, content = JsonInclude.Include.ALWAYS)
@JsonIgnoreProperties(value = {"recentProjectId", "action", "refHash", "modifiedDate"})
public class SlepLotNumberETL extends SlepLotNumber {

    public SlepLotNumberETL() {
    }

    public SlepLotNumberETL(SlepLotNumber lot) {
        SlepLotNumber.getSlepLotNumber(this, lot);
    }
}
