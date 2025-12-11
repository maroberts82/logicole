import {Contact, OrganizationRef} from '@lc-app-models';
import {InventorySystemRef} from './inv-system-ref.model';
import {InventoryStorageLocationRef} from './inventory-storage-location-ref.model';
import {ELevelingMethod} from './e-leveling-method';
import {EStockOwnership} from './e-stock-ownership';
import {EValuationMethod} from './e-valuation-method';
import {ELevelingType} from './e-leveling-type';
import {PickListLayout} from './pick-list-layout';
import {EInventoryMethod} from './e-inventory-method';

export class InventorySystem {
  public id: string;
  public name: string;
  public description: string;
  public nodeRef: OrganizationRef;
  public materialOwnershipType: EStockOwnership;
  public valuationMethod: EValuationMethod;
  public defaultLevelingMethod: ELevelingMethod;
  public defaultLevelingType: ELevelingType;
  public inventoryMethod: EInventoryMethod;
  public defaultInventoryDays: number;
  public pointOfContact: Contact;
  public defaultLocationRef: InventoryStorageLocationRef;
  public isActive: boolean;
  public operatingLevelDays: number;
  public safetyLevelDays: number;
  public autoReceipts: boolean;
  public inventoryPlanningConfiguration: string;

  // PT only
  public isRecordActiveFormatted: string = '';
  public allContactInfo: string;
  public isCollapsed: boolean;
  public pickListLayout: PickListLayout = new PickListLayout();

  constructor(obj?: InventorySystem) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.description = obj && obj.description || '';
    this.nodeRef = obj && obj.nodeRef || new OrganizationRef();
    this.materialOwnershipType = obj && obj.materialOwnershipType;
    this.valuationMethod = obj && obj.valuationMethod || EValuationMethod.MAC;
    this.defaultLevelingMethod = obj && obj.defaultLevelingMethod || ELevelingMethod.DAYS_OF_STOCK;
    this.defaultLevelingType = obj && obj.defaultLevelingType || ELevelingType.SYSTEM;
    this.inventoryMethod = obj && obj.inventoryMethod;
    this.defaultInventoryDays = obj && obj.defaultInventoryDays || 0;
    this.pointOfContact = obj && new Contact(obj.pointOfContact) || new Contact();
    this.isActive = obj && obj.isActive || false;
    this.autoReceipts = obj && obj.autoReceipts || true;
    this.defaultLocationRef = obj && obj.defaultLocationRef || new InventoryStorageLocationRef();
    this.pickListLayout = obj && obj.pickListLayout || new PickListLayout();
    this.inventoryPlanningConfiguration = obj && obj.inventoryPlanningConfiguration || '';

    // PT only
    this.isRecordActiveFormatted = obj && obj.isRecordActiveFormatted || '';
    this.allContactInfo = obj && obj.allContactInfo || '';
    this.isCollapsed = obj && obj.isCollapsed || false;

  }

  public static getRef(id: string, name: string, orgId: string) {
    const invOwnerRef = new InventorySystemRef();
    invOwnerRef.id = id;
    invOwnerRef.name = name;
    invOwnerRef.organizationId = orgId;
    return invOwnerRef;
  }


}
