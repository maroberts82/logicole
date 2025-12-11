package logicole.common.datamodels.realproperty.rpim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpimConfiguration extends PersistedEntity {
    public String realPropertySiteUniqueIdentifier;
    public String realPropertyUniqueIdentifier;
    public String facilityNumber;
    public String assetConfigurationDesignUseCATCode;
    public String assetConfigurationDesignUseFACCode;
    public String assetConfigurationDesignUseFACName;
    public String assetConfigurationDesignUseSizeQuantity;
    public String assetConfigurationDesignUseTotalSizeUnitOfMeasureCode;
    public String assetConfigurationDesignUseTotalSizeUnitOfMeasureName;
}
