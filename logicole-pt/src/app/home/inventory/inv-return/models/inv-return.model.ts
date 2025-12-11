import {InvReturnHistoryEvent} from './inv-return-history-event.model';
import {InvReturnPrimeVendorCreditInfo} from './inv-return-prime-vendor-credit-info.model';
import {InvReturnCheckInfo} from './inv-return-check-info.model';
import {InvReturnVendorCreditInfo} from './inv-return-vendor-credit-info.model';
import {InvReturnDestructionInfo} from './inv-return-destruction-info.model';
import {InvReturnPickupInfo} from './inv-return-pickup-info.model';
import {InventorySystemRef} from '../../models/inv-system-ref.model';
import {InvCurrentNodeRef} from '../../models/inv-current-node-ref.model';
import {InvReturnTypeRef} from './inv-return-type-ref.model';
import {InvReturnStatusRef} from './inv-return-status-ref.model';

export class InvReturn {
  public id: string;
  public inventoryOwnerRef: InventorySystemRef;
  public inventoryRecordRefId: string;
  public itemId: string;
  public longItemDescription: string;
  public itemManufacturer: string;
  public enterpriseProductIdentifier: string;
  public itemLocationId: string;
  public itemLocationName: string;
  public storageRecordId: string;
  public returnCustomerNodeRef: InvCurrentNodeRef;
  public returnQuantity: number;
  public unitOfInventoryPrice: number;
  public unitOfInventoryQty: number;
  // TODO change to PackageUnit
  public unitOfInventory: string;
  public returnTypeRef: InvReturnTypeRef;
  public returnReason: string;
  public returnStatusRef: InvReturnStatusRef;
  public callNumber: string;
  public returnPickup: InvReturnPickupInfo;
  public returnHistory: InvReturnHistoryEvent[];
  public returnPrimeVendor: InvReturnPrimeVendorCreditInfo;
  public returnVendor: InvReturnVendorCreditInfo;
  public returnCheck: InvReturnCheckInfo;
  public returnDestruction: InvReturnDestructionInfo;
  public createdBy: string;
  public createdDate: string;
  public isActive: boolean;

  constructor(obj?: InvReturn) {
    this.id = obj && obj.id || '';
    if (obj && obj.inventoryOwnerRef) {
      this.inventoryOwnerRef = new InventorySystemRef(obj.inventoryOwnerRef);
    } else {
      this.inventoryOwnerRef = new InventorySystemRef();
    }
    this.inventoryRecordRefId = obj && obj.inventoryRecordRefId || '';
    this.itemManufacturer = obj && obj.itemManufacturer || '';
    this.itemId = obj && obj.itemId || '';
    this.longItemDescription = obj && obj.longItemDescription || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.itemLocationId = obj && obj.itemLocationId || '';
    this.itemLocationName = obj && obj.itemLocationName || '';
    this.storageRecordId = obj && obj.storageRecordId || '';
    if (obj && obj.returnCustomerNodeRef) {
      this.returnCustomerNodeRef = new InvCurrentNodeRef(obj.returnCustomerNodeRef);
    } else {
      this.returnCustomerNodeRef = new InvCurrentNodeRef();
    }
    this.returnQuantity = obj && obj.returnQuantity || 0;
    this.unitOfInventoryPrice = obj && obj.unitOfInventoryPrice || 0;
    this.unitOfInventoryQty = obj && obj.unitOfInventoryQty || 0;
    this.unitOfInventory = obj && obj.unitOfInventory || '';
    if (obj && obj.returnTypeRef) {
      this.returnTypeRef = new InvReturnTypeRef(obj.returnTypeRef);
    } else {
      this.returnTypeRef = new InvReturnTypeRef();
    }
    this.returnReason = obj && obj.returnReason || '';
    if (obj && obj.returnStatusRef) {
      this.returnStatusRef = new InvReturnStatusRef(obj.returnStatusRef);
    } else {
      this.returnStatusRef = new InvReturnStatusRef();
    }
    this.callNumber = obj && obj.callNumber || '';
    if (obj && obj.returnPickup) {
      this.returnPickup = new InvReturnPickupInfo(obj.returnPickup);
    } else {
      this.returnPickup = new InvReturnPickupInfo();
    }

    if (obj && obj.returnHistory) {
      this.returnHistory = [];
      for (let i = 0; i < obj.returnHistory.length; i++) {
        const newReturnHistory = new InvReturnHistoryEvent();
        newReturnHistory.updatedBy = obj.returnHistory[i].updatedBy;
        newReturnHistory.updatedDate = obj.returnHistory[i].updatedDate;
        newReturnHistory.updatedStatusRef.name = obj.returnHistory[i].updatedStatusRef.name;
        newReturnHistory.updatedStatusRef.id = obj.returnHistory[i].updatedStatusRef.id;
        newReturnHistory.updatedStatusRef.hashValue = obj.returnHistory[i].updatedStatusRef.hashValue;
      }
    } else {
      this.returnHistory = [];
    }

    if (obj && obj.returnPrimeVendor) {
      this.returnPrimeVendor = new InvReturnPrimeVendorCreditInfo(obj.returnPrimeVendor);
    } else {
      this.returnPrimeVendor = new InvReturnPrimeVendorCreditInfo();
    }
    if (obj && obj.returnVendor) {
      this.returnVendor = new InvReturnVendorCreditInfo(obj.returnVendor);
    } else {
      this.returnVendor = new InvReturnVendorCreditInfo();
    }
    if (obj && obj.returnCheck) {
      this.returnCheck = new InvReturnCheckInfo(obj.returnCheck);
    } else {
      this.returnCheck = new InvReturnCheckInfo();
    }
    if (obj && obj.returnDestruction) {
      this.returnDestruction = new InvReturnDestructionInfo(obj.returnDestruction);
    } else {
      this.returnDestruction = new InvReturnDestructionInfo();
    }
    this.createdBy = obj && obj.createdBy || '';
    this.createdDate = obj && obj.createdDate || '';
    this.isActive = obj && obj.isActive || false;
  }
}
