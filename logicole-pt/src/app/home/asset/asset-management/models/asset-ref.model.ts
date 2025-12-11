import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';

export class AssetRef {
  public id: string;
  public identifier: string;
  public nomenclatureRef: NomenclatureRef;
  public facilityRef: FacilityRef;
  public riskFactor: string;

  constructor(obj?: AssetRef) {
    this.id = obj && obj.id;
    this.identifier = obj && obj.identifier;
    this.nomenclatureRef = obj && obj.nomenclatureRef || new NomenclatureRef();
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.riskFactor = obj && obj.riskFactor;
  }
}
