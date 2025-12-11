package logicole.common.datamodels.abi;

import logicole.common.datamodels.PersistedEntity;

public class BusinessSummary extends PersistedEntity{
    public String businessName;
    public Boolean isManufacturer;
    public Boolean isVerified;
    public Boolean isActive;
    public Long itemRecordReferenceCount;
}

