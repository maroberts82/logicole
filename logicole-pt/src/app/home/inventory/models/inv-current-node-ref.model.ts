export class InvCurrentNodeRef {
  public id: string;
  public name: string;
  public label: string;
  public hashValue: number;

  constructor(obj?: InvCurrentNodeRef) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.label = obj && obj.label || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
