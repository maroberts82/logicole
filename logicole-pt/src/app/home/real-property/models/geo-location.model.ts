export class GeoLocation {
  public type: string = '';
  public coordinates: string[];

  constructor(obj?: GeoLocation) {
    this.type = obj && obj.type || '';
    this.coordinates = (obj && obj.coordinates ? this.copyCoordinates(obj.coordinates) : ['', '']);
  }
  private copyCoordinates(coordinates: string[]) {
    const newCoordinates = [];
    for (let i: number = 0; i < coordinates.length; i++) {
      newCoordinates.push(coordinates[i]);
    }
    return newCoordinates;
  }
}
