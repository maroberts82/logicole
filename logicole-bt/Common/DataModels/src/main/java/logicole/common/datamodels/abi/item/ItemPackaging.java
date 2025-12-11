package logicole.common.datamodels.abi.item;

import logicole.common.datamodels.abi.PackagingDetail;

import java.io.Serializable;


public class ItemPackaging implements Serializable {

    public ItemRef itemRef;
    public PackagingDetail packagingDetail;
    public ItemPackaging() {
    }
}
