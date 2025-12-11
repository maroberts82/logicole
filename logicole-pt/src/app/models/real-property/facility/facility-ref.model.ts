export class FacilityRef {
  public id: string;
  public name: string;
  public facilityNumber: string;
  public siteDodaac: string;
  public hashValue: number;

  constructor(obj?: FacilityRef) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.facilityNumber = obj && obj.facilityNumber || null;
    this.siteDodaac = obj && obj.siteDodaac || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
