package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AbiTempData extends PersistedEntity {
    public String tempDataId;
    public String requestId;
    public String category;
    public String title;

    public AbiTempData() {

    }

    public AbiTempData(AbiTempData source) {
        this.tempDataId = source.tempDataId;
        this.requestId = source.requestId;
        this.category = source.category;
        this.title = source.title;
    }
}
