package logicole.common.datamodels.abi;

import logicole.common.datamodels.PersistedEntity;

import java.io.Serializable;

public class MmcPackaging extends PersistedEntity implements Serializable {
    private static long serialVersionUID = 1L;

    public Integer mmcProductIdentifier;
    public Integer packQuantity1;
    public Integer packQuantity2;
    public Integer packQuantity3;
    public Integer innerPackMultiple2;
    public Integer innerPackMultiple3;
    public String packDescription1;
    public String packDescription2;
    public String packDescription3;
    public String packCode1;
    public String packCode2;
    public String packCode3;

    public MmcPackaging() {
    }
}
