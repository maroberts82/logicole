import {OrganizationRef} from '@lc-app-models';

export class FloorPlanLayer {
  public id: string = '';
  public category: string = '';
  public name: string = '';
  public managedByNodeRef: OrganizationRef;
  public checked: boolean = false;

  constructor(obj?: FloorPlanLayer) {
    this.id = obj && obj.id || '';
    this.category = obj && obj.category || '';
    this.name = obj && obj.name || '';
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
    this.checked = obj && obj.checked || false;
  }
}
