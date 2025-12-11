import {OrganizationRef} from '@lc-app-models';
import {ModalityDocumentation} from './modality-documentation.model';

export class Modality {
  public id: string;
  public name: string;
  public managedByNodeRef: OrganizationRef;
  public documentationRequirements: ModalityDocumentation[];
  public isActive: boolean;
  public revisedBy: string;
  public revisedByDate: Date;

  constructor(obj?: Partial<Modality>) {
    this.id = obj?.id ?? '';
    this.name = obj?.name ?? '';
    this.managedByNodeRef = (obj?.managedByNodeRef)
      ? new OrganizationRef(obj.managedByNodeRef)
      : new OrganizationRef();
    this.documentationRequirements = (obj && obj.hasOwnProperty('documentationRequirements'))
      ? obj.documentationRequirements.map(d => new ModalityDocumentation(d))
      : [];
    this.isActive = obj?.isActive ?? true;
    this.revisedBy = obj?.revisedBy ?? '';
    this.revisedByDate = (obj?.revisedByDate)
      ? new Date(obj.revisedByDate)
      : null;
  }

}
