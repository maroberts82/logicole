import {AssetManagementBulkUpdateFailedItem} from './asset-management-bulk-update-failed-item.model';
import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';

export class AssetManagementBulkUpdateResult {
  public id: string;
  public identifier: string;
  public nomenclatureRef: NomenclatureRef;
  public facilityRef: FacilityRef;
  public errorMessages: Array<string>;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.identifier = obj && obj.identifier || null;
    this.nomenclatureRef = (obj && obj.hasOwnProperty('nomenclatureRef')) ? new NomenclatureRef(obj.nomenclatureRef) : new NomenclatureRef();
    this.facilityRef = (obj && obj.hasOwnProperty('facilityRef')) ? new FacilityRef(obj.facilityRef) : new FacilityRef();
    this.errorMessages = (obj && obj.hasOwnProperty('errorMessages')) ? obj.errorMessages : [];
  }
}
