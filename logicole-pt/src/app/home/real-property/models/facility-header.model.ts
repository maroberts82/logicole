import {RpaOperationalStatusRef} from './rpa-operational-status-ref.model';
import {Facility} from './facility.model';
import {SiteRef} from './site-ref.model';
import {RpaInterestTypeRef} from './rpa-interest-type-ref.model';
import {OrganizationRef} from '@lc-app-models';

export class FacilityHeader {
  public facilityId: string;
  public siteRef: SiteRef;
  public name: string = '';
  public facilityNumber: string = '';
  public isPrimaryFacility: boolean = false;
  public yearBuilt: Date;
  public facilityRpuid: string = '';
  public rpaInterestTypeRef: RpaInterestTypeRef;
  public rpaOperationalStatusRef: RpaOperationalStatusRef;
  public isFacilityActive: boolean = false;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: Facility) {
    this.facilityId = obj && obj.id || '';
    this.siteRef = obj && obj.siteRef || new SiteRef();
    this.name = obj && obj.name || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.isPrimaryFacility = obj && obj.isPrimaryFacility || false;
    this.yearBuilt = obj && obj.yearBuilt || null;
    this.facilityRpuid = obj && obj.facilityRpuid || '';
    this.rpaInterestTypeRef = obj && obj.rpaInterestTypeRef || new RpaInterestTypeRef();
    this.rpaOperationalStatusRef = obj && obj.rpaOperationalStatusRef || new RpaOperationalStatusRef();
    this.isFacilityActive = obj && obj.isFacilityActive || false;
    this.managedByNodeRef = (obj && obj.managedByNodeRef ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef());
  }
}
