import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {AssetIdentification} from './asset-identification.model';
import {RealPropertyAsset} from './real-property-asset.model';
import {MaintenanceInformation} from './maintenance-information.model';
import {AssetGroupRef} from './asset-group-ref.model';
import {AssetRef} from './asset-ref.model';
import {FacilitySystemRef} from '../../maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../maintenance-procedures/models/assembly-category-ref.model';
import {SectionRef} from '../../../real-property/section/models/section-ref.model';


export class AssemblyInformation {
  public assetGroupRef: AssetGroupRef;
  public parentAssetRef: AssetRef = new AssetRef();
  public identification: AssetIdentification = new AssetIdentification();
  public maintenanceInformation: MaintenanceInformation = new MaintenanceInformation();
  public nomenclatureRef: NomenclatureRef = new NomenclatureRef();
  public realPropertyAsset: RealPropertyAsset = new RealPropertyAsset();
  public facilitySystemRef: FacilitySystemRef = new FacilitySystemRef();
  public facilitySubsystemRef: FacilitySubsystemRef = new FacilitySubsystemRef();
  public assemblyCategoryRef: AssemblyCategoryRef = new AssemblyCategoryRef();
  public sectionRef: SectionRef = new SectionRef();
  public realPropertyEquipmentSpare: string = '';
}
