export class InventorySystemRef {
  public id: string;
  public name: string;
  public organizationId: string;
  public nodeIdentifier: string;
  public hashValue: number;

  constructor(obj?: any);
  constructor(obj: InventorySystemRef) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.organizationId = obj && obj.organizationId || '';
    this.nodeIdentifier = obj && obj.nodeIdentifier || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
