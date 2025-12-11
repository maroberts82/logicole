import {Note, OrganizationRef} from '@lc-app-models';
import {SoftwareCompanyRef} from './software-company-ref.model';
import {OperatingSystemRef} from './operating-system-ref.model';
import {SoftwareLicense} from './software-license.model';
import {SoftwareNomenclatureRef} from './software-nomenclature-ref.model';

export class MedicalEquipmentSoftware {
  public id: string;
  public managedByNodeRef: OrganizationRef = new OrganizationRef();
  public ownedByNodeRef: OrganizationRef = new OrganizationRef();
  public softwareCompanyRef: SoftwareCompanyRef = new SoftwareCompanyRef();
  public softwareNomenclatureRef: SoftwareNomenclatureRef = new SoftwareNomenclatureRef();
  public version: string;
  public softwareType: string; // enum
  public operatingSystemRef: OperatingSystemRef = new OperatingSystemRef();
  public literatureTitle: string;
  public literatureLocation: string;
  public licenses: Array<SoftwareLicense> = [];
  public notes: Array<Note> = [];
  public isActive: boolean;
}
