import {FacilityRef} from './facility-ref.model';
import {PermitTypeRef} from './permit-type-ref.model';

export class FacilityPermit {
  public id: string;
  public facilityRef: FacilityRef;
  public permitNumber: string = '';
  public permitTypeRef: PermitTypeRef;
  public issueDate: string;
  public expirationDate: string;
  public regulatoryRequirement: string = '';
  public holderOrganization: string = '';
  public purpose: string = '';

  // PT only
  public isReadOnly: boolean = false;
  public isMarkedForDelete: boolean = false;

  constructor(obj?: FacilityPermit) {
    this.id = obj && obj.id;
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.permitNumber = obj && obj.permitNumber || '';
    this.permitTypeRef = obj && obj.permitTypeRef || new PermitTypeRef();
    this.issueDate = obj && obj.issueDate || '';
    this.expirationDate = obj && obj.expirationDate || '';
    this.regulatoryRequirement = obj && obj.regulatoryRequirement || '';
    this.holderOrganization = obj && obj.holderOrganization || '';
    this.purpose = obj && obj.purpose || '';

    this.isReadOnly = obj && obj.isReadOnly || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
