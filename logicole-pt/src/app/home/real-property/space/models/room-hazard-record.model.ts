export class RoomHazardRecord {
  public id: string;
  public name: string;
  public exists: boolean;
  public comments: string;

  constructor(obj?: RoomHazardRecord) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || '';
    this.exists = obj && obj.exists || false;
    this.comments = obj && obj.comments || '';
  }
}
