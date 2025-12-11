package logicole.common.datamodels.general;

import logicole.common.general.immutability.ImmutableArrayList;

import java.io.Serializable;

public interface ITreeData<K> extends Serializable {
    K getId();
    K getParentId();
    ImmutableArrayList<K> getChildIds();
    String getName();
    String getAncestry();

    }
