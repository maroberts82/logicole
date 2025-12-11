import {CleaningRequirementRef} from './cleaning-requirement-ref.model';
import {CleaningRequirementContact} from './cleaning-requirement-contact.model';

export class RoomCleaningRequirement {
  public cleaningReqmtRef: CleaningRequirementRef;
  public cleaningReqmtContact: CleaningRequirementContact;
  public areaCleaned: number = 0;
  public areaCleanedUom: string = '';
  public scheduledTime: string = '';

  constructor(obj?: RoomCleaningRequirement) {
    this.cleaningReqmtRef = obj && obj.cleaningReqmtRef || new CleaningRequirementRef();
    this.cleaningReqmtContact = obj && obj.cleaningReqmtContact || new CleaningRequirementContact();
    this.areaCleaned = obj && obj.areaCleaned || 0;
    this.areaCleanedUom = obj && obj.areaCleanedUom || '';
    this.scheduledTime = obj && obj.scheduledTime || '';
  }
}
