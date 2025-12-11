import {Contact} from '../../../../models/contact.model';
import {InvAuditStatusRef} from './inv-audit-status-ref.model';
import {InvAuditTypeRef} from './inv-audit-type-ref.model';
import {InvNote} from '../../models/inv-note.model';
import {InventorySystemRef} from '../../models/inv-system-ref.model';
import {InventoryStorageLocationRef} from '../../models/inventory-storage-location-ref.model';

export class InvAudit {
  public id: string = '';
  public inventoryOwnerRef: InventorySystemRef = new InventorySystemRef();
  public controlNumber: string = '';
  public createdFromIssueException: boolean;
  public isOfficial: boolean;
  public auditTypeRef: InvAuditTypeRef = new InvAuditTypeRef();
  public samplePercentage: number;
  public scheduledStartDate: Date;
  public startDate: Date;
  public countMethod: string = '';
  public supervisorPoc: Contact = new Contact();
  public researchSupervisorPoc: Contact = new Contact();
  public scheduledEndDate: Date;
  public endDate: Date;
  public accuracyPercentage: number;
  public valueGained: number;
  public valueLost: number;
  public auditPassed: boolean;
  public isCanceled: boolean;
  public cancelledReason: string = '';
  public cancelledBy: string = '';
  public auditStatusRef: InvAuditStatusRef = new InvAuditStatusRef();
  public notificationContacts: Contact[] = [];
  // TODO consolidate these
  public storageArea: InventoryStorageLocationRef[] = [];
  public location: InventoryStorageLocationRef[] = [];
  public createdBy: string = '';
  public createdDate: Date;
  public isActive: boolean;
  public cancelledDate: Date;
  public notes: InvNote[] = [];
  public netValueChanged: number;
}
