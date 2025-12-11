export class InvReturnCustomerNodeRef {
  public id: string;
  public name: string;
  public label: string;
  public hashValue: number;

  constructor(obj?: InvReturnCustomerNodeRef) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.label = obj && obj.label || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
