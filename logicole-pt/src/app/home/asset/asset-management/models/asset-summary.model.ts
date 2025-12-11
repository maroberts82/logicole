import {FacilitySystemRef} from '../../maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../maintenance-procedures/models/facility-subsystem-ref.model';
import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {AssetRef} from './asset-ref.model';
import {AssemblyCategoryRef} from '../../maintenance-procedures/models/assembly-category-ref.model';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {AssetGroupRef} from './asset-group-ref.model';

export class AssetSummary {
  public id: string = '';
  public identifier: string = '';
  public assetType: string = '';
  public isActive: boolean = false;
  public facilitySystemRef: FacilitySystemRef;
  public facilitySubsystemRef: FacilitySubsystemRef;
  public assemblyCategoryRef: AssemblyCategoryRef;
  public nomenclatureRef: NomenclatureRef;
  public facilityRef: FacilityRef;
  public roomNumber: string = '';
  public roomName: string = '';
  public otherLocation: string = '';
  public assetRef: AssetRef;
  public assetGroupRef: AssetGroupRef;
  public installDate: Date;
  public isLinkedToSMS: boolean = false;

  // PT only
  public installDateFormatted: string = '';
  public isAssetActiveFormatted: string = '';
  public isLinkedToSMSFormatted: string = '';
  public roomNumberName: string = '';
  public selected: boolean = false;
  public sortBySelected: boolean = false;

  constructor(obj?: AssetSummary) {
    this.id = obj && obj.id || '';
    this.identifier = obj && obj.identifier || '';
    this.assetType = obj && obj.assetType || '';
    this.isActive = obj && obj.isActive || false;
    this.facilityRef = (obj && obj.facilityRef) ? new FacilityRef(obj.facilityRef) : new FacilityRef();
    this.facilitySystemRef = (obj && obj.facilitySystemRef) ? new FacilitySystemRef(obj.facilitySystemRef) : new FacilitySystemRef();
    this.facilitySubsystemRef = (obj && obj.facilitySubsystemRef) ? new FacilitySubsystemRef(obj.facilitySubsystemRef) : new FacilitySubsystemRef();
    this.assemblyCategoryRef = (obj && obj.assemblyCategoryRef) ? new AssemblyCategoryRef(obj.assemblyCategoryRef) : new AssemblyCategoryRef();
    this.nomenclatureRef = (obj && obj.nomenclatureRef) ? new NomenclatureRef(obj.nomenclatureRef) : new NomenclatureRef();
    this.roomNumber = obj && obj.roomNumber || '';
    this.roomName = obj && obj.roomName || '';
    this.otherLocation = obj && obj.otherLocation || '';
    this.assetRef = (obj && obj.assetRef) ? new AssetRef(obj.assetRef) : new AssetRef();
    this.installDate = obj && obj.installDate || new Date();
    this.assetGroupRef = (obj && obj.assetRef) ? new AssetGroupRef(obj.assetGroupRef) : new AssetGroupRef();

    this.installDateFormatted = obj && obj.installDateFormatted || '';
    this.isAssetActiveFormatted = obj && obj.isAssetActiveFormatted || '';
    this.isLinkedToSMSFormatted = obj && obj.isLinkedToSMSFormatted || '';
    this.roomNumberName = obj && obj.roomNumberName || '';
    this.selected = obj && obj.selected || false;
    this.sortBySelected = obj && obj.sortBySelected || false;
  }
}

