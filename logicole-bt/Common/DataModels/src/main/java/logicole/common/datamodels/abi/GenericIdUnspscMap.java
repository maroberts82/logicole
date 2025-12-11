package logicole.common.datamodels.abi;

import logicole.common.datamodels.PersistedEntity;

public class GenericIdUnspscMap extends PersistedEntity {
    // @FieldOrder(fieldNumber = 1)
    public String id;
    //  @FieldOrder(fieldNumber = 2)
    public Integer genericId;
    // @FieldOrder(fieldNumber = 3)
    public UnspscRef unspscRef;
}
