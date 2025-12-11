import {Contact, Note, OrganizationRef} from '@lc-app-models';
import {Service} from './service.model';
import {Address} from '../../../asset/classification/manufacturer/models/address.model';
import {observableToBeFn} from "rxjs/internal/testing/TestScheduler";

export class BusinessContact {
  public id: string = '';
  public name: string = '';
  public types: Array<string>;
  public isActive: boolean = true;
  public contacts: Array<Contact>;
  public address: Address;
  public managedByNodeRef: OrganizationRef;
  public scopeNodeRefs: Array<OrganizationRef>;
  public services: Array<Service>;
  public notes: Note[] = [];
  public isGovernmentAgency: boolean;     // TODO: Drop it after migration code fixed..
  public isQualityAssuranceOrganization: boolean;
  public qualityControlPercent: number;
  public qualityAssurancePercent: number;

  // UI only
  public searchString: string = '';
  public isSelected: boolean = false;
  public isMarkedForDelete: Array<boolean> = [];
  public isNewRecord: Array<boolean> = [];

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.types = obj && obj.types || [];
    this.isActive = (obj && obj.hasOwnProperty('isActive')) ? obj.isActive : true;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
    this.contacts = (obj && obj.contacts) ? obj.contacts.map(contact => new Contact(contact)) : [];
    this.address = (obj && obj.address) ? new Address(obj.address) : new Address();
    this.scopeNodeRefs = (obj && obj.scopeNodeRefs) ? obj.scopeNodeRefs.map(nodeRef => new OrganizationRef(nodeRef)) : [];
    this.services = (obj && obj.services) ? obj.services.map(service => new Service(service)) : [];
    this.notes = obj && obj.notes || [];
    this.isGovernmentAgency = obj && obj.isGovernmentAgency || false;
    this.isQualityAssuranceOrganization = obj && obj.isQualityAssuranceOrganization || false;
    this.qualityControlPercent = obj && obj.qualityControlPercent;
    this.qualityAssurancePercent = obj && obj.qualityAssurancePercent;
  }

}
