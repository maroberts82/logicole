package logicole.common.datamodels.abi;

import logicole.common.datamodels.PersistedEntity;

import java.io.Serializable;

public class HcpcsImplant extends PersistedEntity implements Serializable {
    public String id;
    public String hcpcsCode;

    public HcpcsImplant() {
    }
}
