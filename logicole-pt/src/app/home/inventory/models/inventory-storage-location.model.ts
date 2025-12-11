import {InvAddress} from './inv-address.model';
import {Contact, LcTreeData, OrganizationRef} from '@lc-app-models';
import {InvAttachment} from './inv-attachment.model';
import {InvNote} from './inv-note.model';
import {InvLocationTypeRef} from './inv-location-type-ref.model';
import {InventorySystemRef} from './inv-system-ref.model';

export class InventoryStorageLocation extends LcTreeData {

  public id: string;
  public name: string;
  public description: string;
  public building: string;
  public room: string;
  public address: InvAddress;
  public pointOfContact: Contact;
  public locationAttributes: string[];
  public locationTypeRef: InvLocationTypeRef;
  public attachments: InvAttachment[];
  public notes: InvNote[];
  public hasWifiConnectivity: boolean;
  public isActive: boolean;
  public isLocked: boolean;
  public isDefault: boolean;
  public countInProgress: boolean;
  public squareFootage: number;
  public allowItemStorage: boolean;
  public hierarchy: string;
//  public managingInventorySystemRefs: InventorySystemRef[];
  public inventorySystemRef: InventorySystemRef;

  constructor(obj?: InventoryStorageLocation) {
    super();
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.description = obj && obj.description || '';
    this.building = obj && obj.building || '';
    this.room = obj && obj.room || '';
    if (obj && obj.address) {
      this.address = new InvAddress(obj.address);
    } else {
      this.address = new InvAddress();
    }
    if (obj && obj.pointOfContact) {
      this.pointOfContact = new Contact(obj.pointOfContact);
    } else {
      this.pointOfContact = new Contact();
    }
    this.locationAttributes = (obj && obj.locationAttributes) ? obj.locationAttributes : [];
    this.locationTypeRef = (obj && obj.locationTypeRef ? new InvLocationTypeRef(obj.locationTypeRef) : new InvLocationTypeRef());
    this.parentId = obj && obj.parentId || null;
    this.ancestry = obj && obj.ancestry || null;
    this.childIds =  obj && obj.childIds || null;
    this.attachments = (obj && obj.attachments) ? obj.attachments : [];
    this.notes =  (obj && obj.notes) ? obj.notes : [];
    this.hasWifiConnectivity = obj && obj.hasWifiConnectivity || false;
    this.isActive = obj && obj.isActive || false;
    this.isLocked = obj && obj.isLocked || false;
    this.countInProgress = obj && obj.countInProgress || false;
    this.squareFootage = obj && obj.squareFootage || 0;
    this.allowItemStorage = obj && obj.allowItemStorage || false;
    this.hierarchy = obj && obj.hierarchy || this.id;
  //  this.managingInventorySystemRefs = (obj && obj.managingInventorySystemRefs) ? obj.managingInventorySystemRefs : [];
    this.inventorySystemRef =  (obj && obj.inventorySystemRef ? new InventorySystemRef(obj.inventorySystemRef) : null);
  }


}
