package logicole.common.datamodels.abi;

import logicole.common.datamodels.PersistedEntity;

public class MmcNsnMap extends PersistedEntity {
    //@FieldOrder(fieldNumber = 1)
    public String id;
    // @FieldOrder(fieldNumber = 2)
    public Integer mmcProductIdentifier;
    // @FieldOrder(fieldNumber = 3)
    public Integer packageQuantity;
    // @FieldOrder(fieldNumber = 4)
    public String nsn;
}
