import {OrganizationRef} from '@lc-app-models';
import {ItemRef} from '../../../catalog/models/item-ref.model';
import {FinanceBusinessEvent} from './finance-models/finance-business-event.model';
import {EquipmentBusinessEvent} from './equipment-models/equipment-business-event.model';
import {WorkOrderBusinessEvent} from './real-property-models/work-order-business-event.model';
import {RPProjectBusinessEvent} from './real-property-models/rp-project-business-event.model';
import {RPRequirementBusinessEvent} from './real-property-models/rp-requirement-business-event.model';
import {OrderBusinessEvent} from './order-models/order-business-event.model';
export class BusinessEventHistory {
  public id: string;
  public eventDate: Date;
  public referenceObjectId: string;
  public businessEventType: string;
  public documentId: string;
  public customerItemIdentifier: string;
  public ancestry: string;
  public fiscalYear: number;
  public profileId: string;
  public userName: string;
  public reversalOfBusinessEventId: string;
  public itemRef: ItemRef;
  public managedByNodeRef: OrganizationRef;
  public financeBusinessEvent: FinanceBusinessEvent;
  public equipmentBusinessEvent: EquipmentBusinessEvent;
  public rpProjectBusinessEvent: RPProjectBusinessEvent;
  public rpRequirementBusinessEvent: RPRequirementBusinessEvent;
  public workOrderBusinessEvent: WorkOrderBusinessEvent;
  public orderBusinessEvent: OrderBusinessEvent;

  // UI Only
  public isReversal: string;

  constructor(obj?: BusinessEventHistory) {
    this.eventDate = obj && obj.eventDate;
    this.businessEventType = obj && obj.businessEventType;
    this.referenceObjectId = obj && obj.referenceObjectId;
    this.documentId = obj && obj.documentId;
    this.customerItemIdentifier = obj && obj.customerItemIdentifier;
    this.ancestry = obj && obj.ancestry;
    this.fiscalYear = obj && obj.fiscalYear;
    this.profileId = obj && obj.profileId;
    this.userName = obj && obj.userName;
    this.reversalOfBusinessEventId = obj && obj.reversalOfBusinessEventId;
    this.itemRef = obj && obj.itemRef;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.financeBusinessEvent = obj && obj.financeBusinessEvent || null;
    this.equipmentBusinessEvent = obj && obj.equipmentBusinessEvent || null;
    this.rpProjectBusinessEvent = obj?.rpProjectBusinessEvent ? new RPProjectBusinessEvent(obj.rpProjectBusinessEvent) : null;
    this.rpRequirementBusinessEvent = obj?.rpRequirementBusinessEvent ? new RPRequirementBusinessEvent(obj.rpRequirementBusinessEvent) : null;
    this.isReversal = obj && obj.isReversal;
    this.orderBusinessEvent = obj && obj.orderBusinessEvent || null;
  }
}
