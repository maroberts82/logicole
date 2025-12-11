import {AssemblyCategoryRef} from '../../../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {FacilitySubsystemRef} from '../../../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {FacilitySystemRef} from '../../../../asset/maintenance-procedures/models/facility-system-ref.model';
import {ComponentSubtypeRef} from './component-subtype-ref.model';
import {OrganizationRef} from '@lc-app-models';

export class ComponentSubtypeHierarchy {
  public id: string;
  public assemblyCategoryRef: AssemblyCategoryRef;
  public systemRef: FacilitySystemRef;
  public subsystemRef: FacilitySubsystemRef;
  public componentSubtypeRef: ComponentSubtypeRef;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: ComponentSubtypeHierarchy){
    this.id = obj && obj.id || null;
    this.assemblyCategoryRef = (obj && obj.assemblyCategoryRef) ? new AssemblyCategoryRef(obj.assemblyCategoryRef) : new AssemblyCategoryRef();
    this.systemRef = (obj && obj.systemRef) ? new FacilitySystemRef(obj.systemRef) : new FacilitySystemRef();
    this.subsystemRef = (obj && obj.subsystemRef) ? new FacilitySubsystemRef(obj.subsystemRef) : new FacilitySubsystemRef();
    this.componentSubtypeRef = (obj && obj.componentSubtypeRef) ? new ComponentSubtypeRef(obj.componentSubtypeRef) : new ComponentSubtypeRef();
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
  }
}
