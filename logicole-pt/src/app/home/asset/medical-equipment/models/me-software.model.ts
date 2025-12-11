export class MESoftware {
  public company: string = '';
  public controlNumber: string = '';
  public installedBy: string = '';
  public licenseInformation: string = '';
  public networkConnectionType: string = '';
  public nomenclature: string = '';
  public operatingSystem: string = '';
  public title: string = '';
  public version: string = '';
  public wirelessFrequency: string = '';
  public networkCapable: boolean = false;
  public networkConnected: boolean = false;

  public installedDate: Date = null;

  //  PT only:
  public isMarkedForDelete: boolean = false;
}
