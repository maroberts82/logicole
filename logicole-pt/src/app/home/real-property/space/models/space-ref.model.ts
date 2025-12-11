export class SpaceRef {
  public id: string;
  public identifier: string;
  public localName: string;
  public hashValue: number;

  // PT only
  public roomNameNumber: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.identifier = obj && obj.identifier || null;
    this.localName = obj && obj.localName || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
