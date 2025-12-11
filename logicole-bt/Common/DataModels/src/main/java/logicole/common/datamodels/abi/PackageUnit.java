package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PackageUnit extends PersistedEntity {
    public String ansiPackUnit;
    public String dodPackUnit;
    public String packText;
    public boolean isPackUnit;
    public boolean isSizeUnit;
    public boolean isWeightUnit;
}
