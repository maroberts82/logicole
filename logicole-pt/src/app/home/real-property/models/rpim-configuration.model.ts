export class RpimConfiguration {
  public realPropertySiteUniqueIdentifier: string;
  public facilityNumber: string;
  public realPropertyUniqueIdentifier: string;
  public assetConfigurationDesignUseCATCode: string;
  public assetConfigurationDesignUseFACCode: string;
  public assetConfigurationDesignUseFACName: string;
  public assetConfigurationDesignUseSizeQuantity: string;
  public assetConfigurationDesignUseTotalSizeUnitOfMeasureCode: string;
  public assetConfigurationDesignUseTotalSizeUnitOfMeasureName: string;
  constructor(obj?: RpimConfiguration) {
    this.realPropertySiteUniqueIdentifier = obj && obj.realPropertySiteUniqueIdentifier || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.realPropertyUniqueIdentifier = obj && obj.realPropertyUniqueIdentifier || '';
    this.assetConfigurationDesignUseCATCode = obj && obj.assetConfigurationDesignUseCATCode || '';
    this.assetConfigurationDesignUseFACCode = obj && obj.assetConfigurationDesignUseFACCode || '';
    this.assetConfigurationDesignUseFACName = obj && obj.assetConfigurationDesignUseFACName || '';
    this.assetConfigurationDesignUseSizeQuantity = obj && obj.assetConfigurationDesignUseSizeQuantity || '';
    this.assetConfigurationDesignUseTotalSizeUnitOfMeasureCode = obj && obj.assetConfigurationDesignUseTotalSizeUnitOfMeasureCode || '';
    this.assetConfigurationDesignUseTotalSizeUnitOfMeasureName = obj && obj.assetConfigurationDesignUseTotalSizeUnitOfMeasureName || '';
  }
}
