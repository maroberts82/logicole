import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {Service} from '../../../utilities/business-contacts/models/service.model';
import {Personnel} from '../../../utilities/business-contacts/models/personnel.model';

export class ScheduleBusinessContact {
  public businessContactRef: BusinessContactRef;
  public contactName: string;
  public service: Service = new Service();
  public personnel: Personnel;

  constructor(obj?: any) {
    this.businessContactRef = obj && obj.businessContactRef || null;
    this.contactName = obj && obj.contactName;
    this.service = obj && obj.services || new Service();
    this.personnel = obj && obj.personnel || null;
  }
}
