import {InvItemStorage} from './inv-item-storage.model';
import {InvPlanning} from './inv-planning.model';
import {InventoryStorageLocationRef} from './inventory-storage-location-ref.model';
import {InventoryTransferDirection} from './inventory-transfer-direction.model';
import {InvPackageUnit} from './inv-package-unit.model';
import {ItemQuantity} from './item.quantity.model';
import {InvRecord} from './inv-record.model';
import {InvAccountabilityLog} from './inv-accountability-log.model';
import {InvGainType} from './inv-gain-type.model';
import {InvLossType} from './inv-loss-type.model';
import {InvAccountabilityRecord} from './inv-accountability-record.model';
import {InvDestructionMethod} from './inv-destruction-method.model';

export class InvItemLocation extends InvItemStorage {
  public itemLocationIdentifier: string;
  public locationRef: InventoryStorageLocationRef;
  public isResaleLocation: boolean;
  public isLocked: boolean;
  public isActive: boolean;
  public inventoryTransferDirection: InventoryTransferDirection;
  public itemStorage: InvItemStorage[];
  public locationTotalOnHandBalance: ItemQuantity;
  public inventoryPlanning: InvPlanning;
  public maximumQty: number;
  public unitOfInventory: InvPackageUnit;

  // PT Only
  public isPrimaryLocation: boolean;
  public selected: boolean;
  public assemblageItemStorageDisplay: InvItemStorage;
  public assemblageInventoryRecord: InvRecord;
  public destinationLocationRef: InventoryStorageLocationRef;
  public inventoryAccountabilityLog: InvAccountabilityLog;
  public inventoryAccountabilityRecord: InvAccountabilityRecord;
  public inventoryGainType: InvGainType;
  public inventoryLossType: InvLossType;
  public inventoryDestructionMethod: InvDestructionMethod;

  constructor(obj?: any);
  constructor(obj: InvItemLocation) {
    super();
    this.itemLocationIdentifier =  obj && obj.itemLocationIdentifier || '';
    this.locationRef = obj && obj.locationRef || null;
    this.isResaleLocation = obj && obj.isResaleLocation || false;
    this.isLocked = obj && obj.isLocked || false;
    this.isActive = obj && obj.isActive || false;
    this.inventoryTransferDirection = obj && obj.inventoryTransferDirection;
    if (obj && obj.itemStorage) {
      this.itemStorage = [];
      for (let i = 0; i < obj.itemStorage.length; i++) {
        this.itemStorage.push(obj.itemStorage[i]);
      }
    } else {
      this.itemStorage = [];
    }

    this.locationTotalOnHandBalance = obj && obj.locationTotalOnHandBalance ? new ItemQuantity(obj.locationTotalOnHandBalance) : new ItemQuantity();
    this.inventoryPlanning = (obj && obj.inventoryPlanning) ? new InvPlanning(obj.inventoryPlanning) : new InvPlanning();
    this.maximumQty = obj && obj.maximumQty || 0;
    this.unitOfInventory = obj && obj.unitOfInventory || new InvPackageUnit('', 0, '');
    this.isPrimaryLocation = obj && obj.isPrimaryLocation || false;
    this.inventoryAccountabilityLog = (obj && obj.inventoryAccountabilityLog) ? new InvAccountabilityLog(obj.inventoryAccountabilityLog) : new InvAccountabilityLog();
    this.inventoryAccountabilityRecord = (obj && obj.inventoryAccountabilityRecord) ? new InvAccountabilityRecord(obj.inventoryAccountabilityRecord) : new InvAccountabilityRecord();
    this.inventoryGainType = (obj && obj.inventoryGainType) ? new InvGainType(obj.inventoryGainType) : new InvGainType();
    this.inventoryLossType = (obj && obj.inventoryLossType) ? new InvLossType(obj.inventoryLossType) : new InvLossType();
    this.inventoryDestructionMethod = (obj && obj.inventoryDestructionMethod) ? new InvDestructionMethod(obj.inventoryDestructionMethod) : new InvDestructionMethod();
   
  }
}
