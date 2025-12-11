import {NomenclatureRef} from '@lc-asset-classification-models';
import {FacilityRef} from '@lc-real-property-facility-models';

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
