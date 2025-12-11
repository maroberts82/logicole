import {UserRequestParticipant} from '../user-request-management/models/user-request-participant.model';
import {Attachment} from '@lc-app-models';
import {UserRequestComment} from '../user-request-management/models/user-request-comment.model';
import {Metadata} from '../../../models/metadata.model';

export class UserRequirement {
  public id: string = '';
  public name: string = '';
  public requirementType: string = '';
  public acceptanceText: string = '';
  public acceptanceUrl: string = '';
  public attachment: Attachment;
  public completionTemplateAttachment: Attachment;
  public status: string = '';
  public instructions: string = '';
  public comments: UserRequestComment[] = [];
  public completedDate: Date;
  public verifiedDate: Date;
  public _metadata: Metadata = new Metadata();
  public requiringParty: UserRequestParticipant = new UserRequestParticipant();
  public supplyingParty: UserRequestParticipant = new UserRequestParticipant();
  public isAcknowledged: boolean = false;
  public acknowledgementContentType: string = 'Text';
  public isExpiringRequirement: boolean = false;
  public expirationDate: Date;
}
