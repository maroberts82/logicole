import {FrequencyRef} from './frequency-ref.model';
import {FacilitySystemRef} from './facility-system-ref.model';
import {FacilitySubsystemRef} from './facility-subsystem-ref.model';
import {AssemblyCategoryRef} from './assembly-category-ref.model';
import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {SkillRef} from './skill-ref.model';
import {AuthoritativeSourceRef} from '../../data-management/models/authoritative-source-ref';
import {OrganizationRef} from '@lc-app-models';

export class MaintenanceProcedureSummary {

  public id: string;
  public selected?: boolean;
  public nomenclatureRef: NomenclatureRef = new NomenclatureRef();
  public frequencyRef: FrequencyRef = new FrequencyRef();
  public procedureIdentifier: string;
  public skillRef: SkillRef = new SkillRef();
  public procedureType: string;
  public facilitySystemRef: FacilitySystemRef = new FacilitySystemRef();
  public facilitySubsystemRef: FacilitySubsystemRef = new FacilitySubsystemRef();
  public assemblyCategoryRef: AssemblyCategoryRef = new AssemblyCategoryRef();
  public authoritativeSourceRef = new AuthoritativeSourceRef();
  public owningOrganizationRef: OrganizationRef = new OrganizationRef();
  public isActive: boolean;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.nomenclatureRef = obj && obj.nomenclatureRef || new NomenclatureRef();
    this.frequencyRef = obj && obj.frequencyRef || new FrequencyRef();
    this.procedureIdentifier = obj && obj.procedureIdentifier;
    this.skillRef = obj && obj.skillRef;
    this.procedureType = obj && obj.procedureType;
    this.facilitySystemRef = obj && obj.facilitySystemRef || new FacilitySystemRef();
    this.facilitySubsystemRef = obj && obj.facilitySubsystemRef || new FacilitySubsystemRef();
    this.assemblyCategoryRef = obj && obj.assemblyCategoryRef || new AssemblyCategoryRef();
    this.authoritativeSourceRef = obj && obj.authoritativeSourceRef;
    this.owningOrganizationRef = obj && obj.owningOrganizationRef;
    this.isActive = obj && obj.isActive;
  }
}
