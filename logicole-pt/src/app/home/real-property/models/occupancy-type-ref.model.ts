export class OccupancyTypeRef {
  public id: string;
  public code: string;
  public hashValue: number;

  constructor(obj?: OccupancyTypeRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
