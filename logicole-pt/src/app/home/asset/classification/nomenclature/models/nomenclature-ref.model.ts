import {OrganizationRef} from '@lc-app-models';

export class NomenclatureRef {
  public id: string = '';
  public nomenclatureCode: string = '';
  public nomenclatureText: string = '';
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.nomenclatureCode = obj && obj.nomenclatureCode || '';
    this.nomenclatureText = obj && obj.nomenclatureText || '';
    this.managedByNodeRef = obj && obj.managedByNodeRef || new OrganizationRef();
  }
}
