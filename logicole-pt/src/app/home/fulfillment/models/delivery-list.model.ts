import {DeliveryListItem} from './delivery-list-item.model';
import {BuyerRef} from '../../order/models/buyer-ref.model';
import {Address} from '../../asset/classification-request/models/address.model';
import {ControlledInventoryItemCode} from '../../catalog/models/controlled-inventory-item-code.model';

export class DeliveryList {
  public id: string;
  public name: string;
  public buyerRef: BuyerRef;
  public updateDate: string;
  public listName: string;
  public sellerName: string;
  public shippingAddress: Address;
  public deliveryListItems: Array<DeliveryListItem> = [];
  public isHazardous: boolean;
  public isControlledItem: boolean;
  public inventorySystemId: string;
  public status: string;
  public dateString: string;
  public sequence: number;
  public hazardCode: string;
  public controlledInventoryItemCodeRef: ControlledInventoryItemCode;
  public selected: boolean = false;

  // PT Only
  public barcodeValue: string;

  // PT Only
  // needed for table wrapper to sort/filter
  public hazardousYesNoString?: string;
  public controlledYesNoString?: string;
  public locationNameForViewFilterSort?: string;

  constructor(obj: DeliveryList){
    this.name = obj && obj.name || null;
    this.buyerRef = obj && obj.buyerRef || null;
    this.updateDate = obj && obj.updateDate || '';
    this.listName = obj && obj.listName || '';
    this.sellerName = obj && obj.sellerName || '';
    this.shippingAddress = obj && obj.shippingAddress || null;
    this.deliveryListItems = obj && obj.deliveryListItems || [];
    this.isHazardous = obj && obj.isHazardous || false;
    this.isControlledItem = obj && obj.isControlledItem || false;
    this.inventorySystemId = obj && obj.inventorySystemId || '';
    this.status = obj && obj.status || '';
    this.dateString = obj && obj.dateString || '';
    this.sequence = obj && obj.sequence || null;
    this.hazardCode = obj && obj.hazardCode || '';
    this.controlledInventoryItemCodeRef = obj && obj.controlledInventoryItemCodeRef || null;

    this.locationNameForViewFilterSort = obj?.locationNameForViewFilterSort ?? '';
  }
}
