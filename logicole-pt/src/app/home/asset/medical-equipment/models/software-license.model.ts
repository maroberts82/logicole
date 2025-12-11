import {LicenseRegistry} from './license-registry.model';

export class SoftwareLicense {
  public medium: string; // enum
  public controlNumber: string;
  public location: string;
  public licenseNumber: string;
  public acquisitionDate: Date;
  public expirationDate: Date;
  public totalQuantity: number;
  public cost: number;
  public registryList: Array<LicenseRegistry>;
  public quantityAvailable: number; // calculated in BT

  // PT only
  public markedForDelete: boolean = false;
  public newLicense: boolean = false;
}
