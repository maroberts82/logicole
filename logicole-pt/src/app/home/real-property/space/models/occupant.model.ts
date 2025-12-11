import {Contact, OrganizationRef} from '@lc-app-models';
import {RealPropertyAddress} from '../../models/real-property-address.model';
import {SiteRef} from '../../models/site-ref.model';

export class Occupant {
  public id: string = '';
  public customerId: string = '';
  public customerName: string = '';
  public isActive: boolean = false;
  public departmentId: string = '';
  public departmentName: string = '';
  public meprsCode: string = '';
  public siteDodaac: string = '';
  public officeSymbol: string = '';
  public spaceFillColor: string = '';
  public spaceFillPattern: string = '';
  public isActiveFormatted: string = '';

  public siteRef: SiteRef;
  public managedByNodeRef: OrganizationRef;
  public address: RealPropertyAddress;
  public contacts: Contact[] = [];

  // PT Only
  public selected: boolean = false;

  constructor(obj?: Occupant) {
    this.id = obj && obj.id || '';
    this.customerId = obj && obj.customerId || null;
    this.customerName = obj && obj.customerName || null;
    this.isActive = obj && obj.isActive || false;
    this.departmentId = obj && obj.departmentId || null;
    this.departmentName = obj && obj.departmentName || null;
    this.meprsCode = obj && obj.meprsCode || null;
    this.siteDodaac = obj && obj.siteDodaac || null;
    this.officeSymbol = obj && obj.officeSymbol || null;
    this.isActiveFormatted = obj && obj.isActiveFormatted || '';
    this.spaceFillColor = obj && obj.spaceFillColor || '#FFFFFF';
    this.spaceFillPattern = obj && obj.spaceFillPattern || '';

    this.siteRef = obj && obj.siteRef || new SiteRef();
    this.managedByNodeRef = (obj && obj.managedByNodeRef ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef());
    this.address = obj && obj.address || new RealPropertyAddress();

    this.selected = obj && obj.selected || false;

    if (obj && obj.contacts) {
      this.contacts = [];
      for (let i = 0; i < obj.contacts.length; i++) {
        this.contacts.push(obj.contacts[i]);
      }
    } else {
      this.contacts = [];
    }
  }
}
