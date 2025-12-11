package logicole.common.datamodels.abi.staging;

import logicole.common.datamodels.PersistedEntity;


public class Device extends PersistedEntity {
    public String deviceCode;
    public String deviceText;
    public String deviceClassCode;
    public String deviceClassText;

    public Device() {
        super();
    }


}
