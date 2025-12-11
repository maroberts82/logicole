import {FacilityRef} from '../../models/facility-ref.model';
import {SiteRef} from '../../models/site-ref.model';
import {OrganizationRef} from '@lc-app-models';

export class ProjectHeader {
  public id: string;
  public projectNumber: string;
  public dmlssProjectNumber: string = '';
  public title: string;
  public facilityRefList: FacilityRef[];
  public siteRef: SiteRef;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: ProjectHeader) {
    this.id = obj && obj.id || '';
    this.projectNumber = obj && obj.projectNumber || '';
    this.dmlssProjectNumber = obj && obj.dmlssProjectNumber || '';
    this.title = obj && obj.title || '';
    this.facilityRefList = obj && obj.facilityRefList || null;
    this.siteRef = obj && obj.siteRef || null;
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
  }
}
