import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {ManufacturerRef} from '../../classification/manufacturer/models/manufacturer-ref.model';
import {AssetGroupRef} from './asset-group-ref.model';
import {Attachment, Note, OrganizationRef} from '@lc-app-models';
import {AssetRef} from './asset-ref.model';
import {AssetIdentification} from './asset-identification.model';
import {AssetAcquisitionInformation} from './asset-acquisition-information.model';
import {AssetConditionInformation} from './asset-condition-information.model';
import {Features} from './features.model';
import {AssetLocationInformation} from './asset-location-information.model';
import {Specifications} from './specifications.model';
import {RealPropertyAsset} from './real-property-asset.model';
import {MaintenanceInformation} from './maintenance-information.model';
import {AuditInformation} from './audit-information.model';
import {PartsInformation} from './parts-information.model';
import {PipelineInformation} from './pipeline-information.model';
import {EquipmentInformation} from './equipment-information.model';
import {AssetConditionAssessment} from './asset-condition-assessment.model';
import {AssetProduct} from './asset-product.model';
import {ProductInformation} from './product-information.model';
import {TagRef} from '../../../../models/tag-ref.model';
import {AssemblyCategoryRef} from '../../maintenance-procedures/models/assembly-category-ref.model';
import {FacilitySystemRef} from '../../maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../maintenance-procedures/models/facility-subsystem-ref.model';
import {Standards} from '../../../work-orders/models/standards.model';
import {MaintenanceContractInformation} from './maintenance-contract-information.model';
import {CustomFieldValue} from '../../../../models/custom-field-value.model';
import {ReferenceDocument} from './reference-document.model';
import {SpaceRef} from '../../../real-property/space/models/space-ref.model';
import {ZoneRef} from '../../../real-property/space/models/zone-ref.model';
import {AdditionalInformation} from './additional-information.model';
import {SectionRef} from '../../../real-property/section/models/section-ref.model';
import {MedicalEquipmentAsset} from '../../medical-equipment/models/medical-equipment-asset.model';
import {ItemRef} from '@lc-abi-models';


export class Asset {
  public id: string = '';
  public identifier: string = '';
  public assetType: string = '';
  public assetGroupRef: AssetGroupRef;
  public managedByNodeRef: OrganizationRef = new OrganizationRef();
  public parentAssetRef: AssetRef = new AssetRef();
  public nomenclatureRef: NomenclatureRef = new NomenclatureRef();
  public manufacturerRef: ManufacturerRef = new ManufacturerRef();
  public identification: AssetIdentification = new AssetIdentification();
  public locationInformation: AssetLocationInformation = new AssetLocationInformation();
  public acquisitionInformation: AssetAcquisitionInformation = new AssetAcquisitionInformation();
  public conditionAssessmentInformation: AssetConditionAssessment = new AssetConditionAssessment();
  public conditionInformation: AssetConditionInformation = new AssetConditionInformation();
  public features: Features = new Features();
  public specifications: Specifications = new Specifications();
  public medicalEquipmentAsset: MedicalEquipmentAsset = new MedicalEquipmentAsset();
  public realPropertyAsset: RealPropertyAsset = new RealPropertyAsset();
  public maintenanceInformation: MaintenanceInformation = new MaintenanceInformation();
  public additionalInformation: AdditionalInformation = new AdditionalInformation();
  public auditInformation: AuditInformation = new AuditInformation();
  public partsInformation: PartsInformation = new PartsInformation();
  public pipelineInformation: PipelineInformation = new PipelineInformation();
  public productInformation: ProductInformation = new ProductInformation();
  public equipmentInformation: EquipmentInformation = new EquipmentInformation();
  public assetProduct: AssetProduct = new AssetProduct();
  public itemRef: ItemRef = new ItemRef();
  public customFieldValues: CustomFieldValue[] = [];
  public isActive: boolean = false;
  public notes: Note[] = [];
  public tagRefList: TagRef[] = [];
  public attachments: Attachment[] = [];
  public facilitySystemRef: FacilitySystemRef = new FacilitySystemRef();
  public facilitySubsystemRef: FacilitySubsystemRef = new FacilitySubsystemRef();
  public assemblyCategoryRef: AssemblyCategoryRef = new AssemblyCategoryRef();
  public standards: Array<Standards> = [];
  public maintenanceContractInformation: MaintenanceContractInformation = new MaintenanceContractInformation();
  public sectionRef: SectionRef = new SectionRef();
  public realPropertyEquipmentSpare: string = '';
  public referenceDocuments: ReferenceDocument[] = [];
  public spaceRefList: SpaceRef[] = [];
  public zoneRefList: ZoneRef[] = [];

  // PT ONLY
  public selected: boolean = false;

  // Temp for ME display until models, data online
  public lifeExpectancyYearsQty: number = 0;

}
