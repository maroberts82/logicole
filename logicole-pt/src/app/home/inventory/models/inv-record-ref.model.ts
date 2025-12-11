import {InventoryRecordStatus} from './inventory-record-status.model';
import {InventorySystemRef} from './inv-system-ref.model';

export class InvRecordRef {
  public id: string;
  public recordStatus: InventoryRecordStatus;
  public inventorySystemRef: InventorySystemRef;
  public name: string;
  public hashValue: number;

  constructor(obj?: any);
  constructor(obj: InvRecordRef) {
    this.id = obj && obj.id || '';
    this.recordStatus = obj && obj.recordStatus;
    this.inventorySystemRef = obj && obj.inventorySystemRef || new InventorySystemRef();
    this.name = obj && obj.name || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
