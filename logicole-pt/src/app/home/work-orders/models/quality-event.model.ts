import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {Personnel} from '../../utilities/business-contacts/models/personnel.model';

export class QualityEvent {
  public id: string;
  public businessContactRef: BusinessContactRef;
  public personnel: Personnel;
  public evaluationDate: Date;
  public evaluationHours: number;
  public stepName: string;
  public stepAction: string;
  public stepIndex: number;

}
