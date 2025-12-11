import {Facility} from './facility.model';
import {ConstructionMaterialRef} from './construction-material-ref.model';
import {ConstructionTypeRef} from './construction-type-ref.model';
import {HistoricStatusRef} from './historic-status-ref.model';
import {AdaComplianceRef} from './ada-compliance-ref.model';

export class FacilityStructural {
  public facilityId: string = '';
  public rpaConstructMaterialRef: ConstructionMaterialRef;
  public constructionTypeRef: ConstructionTypeRef;
  public floorsAboveGroundQty: number = 0;
  public floorsBelowGroundQty: number = 0;
  public rpaHistoricStatusDate: Date;
  public rpaHistoricStatusRef: HistoricStatusRef;
  public adaComplianceRef: AdaComplianceRef;
  public isHandicappedAccessible: boolean = false;

  constructor(obj?: Facility) {
    this.facilityId = obj && obj.id || '';
    this.rpaConstructMaterialRef = obj && obj.rpaConstructMaterialRef || new ConstructionMaterialRef();
    this.constructionTypeRef = obj && obj.constructionTypeRef || new ConstructionTypeRef();
    this.floorsAboveGroundQty = obj && obj.floorsAboveGroundQty || 0;
    this.floorsBelowGroundQty = obj && obj.floorsBelowGroundQty || 0;
    this.rpaHistoricStatusDate = obj && obj.rpaHistoricStatusDate || null;
    this.rpaHistoricStatusRef = obj && obj.rpaHistoricStatusRef || new HistoricStatusRef();
    this.adaComplianceRef = obj && obj.adaComplianceRef || new AdaComplianceRef();
    this.isHandicappedAccessible = obj && obj.isHandicappedAccessible || false;
  }
}
