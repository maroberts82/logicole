import {OrganizationRef} from '../../../../models/organization-ref.model';
import {OrganizationTypeReference} from '../../../../models/organization-type-ref.model';
import {Metadata} from '../../../../models/metadata.model';
import {RoleRef} from '../../../../models/role-ref.model';
import {UserRequestParticipant} from './user-request-participant.model';
import {UserRequestComment} from './user-request-comment.model';
import {UserRequirement} from '../../models/user-requirement.model';
import {UserRequestTransition} from './user-request-transition.model';

export class UserRequest {

  public id: any = null;
  public _isDeleted: boolean;
  public comments: UserRequestComment[] = [];
  public email: string = '';
  public expirationDate: Date;
  public firstName: string = '';
  public lastName: string = '';
  public managedByNodeRef: OrganizationRef;
  public _metadata: Metadata = new Metadata();
  public nodeTypeRef: OrganizationTypeReference;
  public participants: UserRequestParticipant[] = [];
  public pkiDn: string = '';
  public phoneNumbers: Array<any> = [];
  public primaryAccessManager: string = '';
  public profileExpirationDate: Date;
  public profileName: string = '';
  public cancelReason: string = '';
  public rejectReason: string = '';
  public userDeclineReason: string = '';
  public reasonForAccess: string = '';
  public requirements: UserRequirement[] = [];
  public roleRefs: RoleRef[] = [];
  public assignableRoleRefs: RoleRef[] = [];
  public isAllAssignableRoles: boolean = false;
  public scopeNodeRefs: OrganizationRef[] = [];
  public state: string = '';
  public supervisor: string = '';
  public transitions: UserRequestTransition[] = [];

  /*Fields for User Request Management table*/
  public profileExpirationDateFormatted: string = '';
  public profileExpirationDateFormatForSort: string;
  public profileExpirationDateFormatForCsv: string = '';
  public expirationDateFormatted: string = '';
  public expirationDateFormatForSort: string;
  public expirationDateFormatForCsv: string = '';
  public createdDateFormatted: string = '';
  public createdDateFormatForSort: string;
  public createdDateFormatForCsv: string = '';

  public isSystemProfile: boolean;

  constructor() {
  }
}
