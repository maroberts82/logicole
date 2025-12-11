import {OrganizationRef} from '@lc-app-models';
import {SiteRef} from '../../home/real-property/models/site-ref.model';

export class DepartmentFill {
  public siteRef: SiteRef = new SiteRef();
  public departmentId: string = '';
  public departmentName: string = '';
  public spaceFillColor: string = '';
  public spaceFillPattern: string = '';
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: DepartmentFill) {
    this.siteRef = obj && obj.siteRef || new SiteRef();
    this.departmentId = obj && obj.departmentId || '';
    this.departmentName = obj && obj.departmentName || '';
    this.spaceFillColor = obj && obj.spaceFillColor || '';
    this.spaceFillPattern = obj && obj.spaceFillPattern || '';
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
  }
}
