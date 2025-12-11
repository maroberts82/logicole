import {Facility} from './facility.model';
import {RpaSustainabilityRef} from './rpa-sustainability-ref.model';
import {RecordTypeRef} from './record-type-ref.model';
import {CommandClaimantRef} from './command-claimant-ref.model';
import {FunctionalCapabilityRef} from './functional-capability-ref.model';

export class FacilityAdditional {
  public facilityId: string = '';
  public rpaSustainabilityRef: RpaSustainabilityRef;
  public propertyRecord: string = '';
  public recordTypeRef: RecordTypeRef;
  public rpaCommandClaimantRef: CommandClaimantRef;
  public rpaCurrentUseFunctionRef: FunctionalCapabilityRef;
  public rpaUtilizationRate: number = 0.0;
  public isIncludedInMajorRangeTest: boolean = false;
  public rpaNeigborhoodName: string = '';
  public rpaDescription: string = '';

  constructor(obj?: Facility) {
    this.facilityId = obj && obj.id || '';
    this.rpaSustainabilityRef = obj && obj.rpaSustainabilityRef || new RpaSustainabilityRef();
    this.propertyRecord = obj && obj.propertyRecord || '';
    this.recordTypeRef = obj && obj.recordTypeRef || new RecordTypeRef();
    this.rpaCommandClaimantRef = obj && obj.rpaCommandClaimantRef || new CommandClaimantRef();
    this.rpaCurrentUseFunctionRef = obj && obj.rpaCurrentUseFunctionRef || new FunctionalCapabilityRef();
    this.rpaUtilizationRate = obj && obj.rpaUtilizationRate || 0;
    this.isIncludedInMajorRangeTest = obj && obj.isIncludedInMajorRangeTest || false;
    this.rpaNeigborhoodName = obj && obj.rpaNeigborhoodName || '';
    this.rpaDescription = obj && obj.rpaDescription || '';
  }
}
