export class InvGeoCoordinates {
  public latitude: string;
  public longitude: string;

  constructor(obj?: InvGeoCoordinates) {
    this.latitude = obj && obj.latitude || '';
    this.longitude = obj && obj.longitude || '';
  }
}
