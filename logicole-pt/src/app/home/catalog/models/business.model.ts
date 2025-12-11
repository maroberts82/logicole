
export class Business {
  public id: string;
  public businessName: string;
  public prefix: string;
  public isVerified: boolean;
  public isActive: boolean;
  public isEconomicallyDisadvantagedWomanOwnedSmallBusiness: boolean;
  public isHubzoneSmallBusiness: boolean;
  public isManufacturer: boolean;
  public isServiceDisabledVeteranOwnedSmallBusiness: boolean;
  public isSmallBusiness: boolean;
  public isSmallDisadvantagedBusiness: boolean;
  public isVeteranOwnedSmallBusiness: boolean;
  public isWomanOwnedSmallBusiness: boolean;
  public associatedBusinessNames: Array<string>;

  // PT ONLY
  public selected: boolean;
  public businessRef: {id: string, businessName: string, prefix: string;};


  constructor(obj?: Business) {
    this.id = obj && obj.id;
    this.businessName = obj && obj.businessName;
    this.prefix = obj && obj.prefix;
    this.isVerified = obj && obj.isVerified;
    this.isActive = obj && obj.isActive;
    this.isEconomicallyDisadvantagedWomanOwnedSmallBusiness = obj && obj.isEconomicallyDisadvantagedWomanOwnedSmallBusiness;
    this.isHubzoneSmallBusiness = obj && obj. isHubzoneSmallBusiness;
    this.isManufacturer = obj && obj.isManufacturer;
    this.isServiceDisabledVeteranOwnedSmallBusiness = obj && obj.isServiceDisabledVeteranOwnedSmallBusiness;
    this.isSmallBusiness = obj && obj.isSmallBusiness;
    this.isSmallDisadvantagedBusiness = obj && obj.isSmallDisadvantagedBusiness;
    this.isVeteranOwnedSmallBusiness = obj && obj.isVeteranOwnedSmallBusiness;
    this.isWomanOwnedSmallBusiness = obj && obj.isWomanOwnedSmallBusiness;
    this.associatedBusinessNames = obj && obj.associatedBusinessNames || [];


  }
}
