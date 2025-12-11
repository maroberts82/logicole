export class DmlssFacility {
  public siteDodaac: string;
  public installationName: string;
  public rpsuid: string;
  public siteName: string;
  public dmlssFacilitySerial: string;
  public facilityNumber: string;
  public facilityName: string;
  public facilityRpuid: string;

  constructor(obj?: DmlssFacility) {
    this.siteDodaac = obj && obj.siteDodaac || '';
    this.installationName = obj && obj.installationName || '';
    this.rpsuid = obj && obj.rpsuid || '';
    this.siteName = obj && obj.siteName || '';
    this.dmlssFacilitySerial = obj && obj.dmlssFacilitySerial || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.facilityName = obj && obj.facilityName || '';
    this.facilityRpuid = obj && obj.facilityRpuid || '';
  }
}
