import {OrganizationRef} from '@lc-app-models';

export class ModalitySearch {
  public isActive: boolean;

  public revisedByDate: Date = new Date();

  public id: string;
  public name: string;
  public revisedBy: string;
  public revisedByDateFormatForCsv: string = '';



  public managedByNodeRef: OrganizationRef;

  // PT Only:
  public activeStatusText: string = '';

  constructor(obj?: Partial<ModalitySearch>) {
    this.isActive = obj?.isActive ?? true;
    this.id = obj?.id ?? '';
    this.name = obj?.name ?? '';
    this.managedByNodeRef = (obj?.managedByNodeRef)
      ? new OrganizationRef(obj.managedByNodeRef)
      : new OrganizationRef();
  }
}
