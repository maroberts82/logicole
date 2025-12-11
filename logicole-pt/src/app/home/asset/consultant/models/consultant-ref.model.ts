import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {ModalityRef} from '../../modality/models/modality-ref.model';

export class ConsultantRef {
  public isActive: boolean;

  public email: string;
  public firstName: string;
  public lastName: string;
  public id: string;
  public phoneNumber: string;

  public managedByNodeRef: Partial<OrganizationRef>;
  public modalityRefs: Array<ModalityRef> = [];
  public userProfileRef: UserProfileRef;

  constructor(obj?: Partial<ConsultantRef>) {
    this.id = obj?.id ?? '';
    this.email = obj?.email ?? '';
    this.firstName = obj?.firstName ?? '';
    this.lastName = obj?.lastName ?? '';
    this.phoneNumber = obj?.phoneNumber ?? '';
    this.isActive = obj?.isActive ?? true;
    this.managedByNodeRef = (obj?.managedByNodeRef !== undefined)
      ? new OrganizationRef(obj.managedByNodeRef)
      : new OrganizationRef();
    this.userProfileRef = (obj?.userProfileRef !== undefined)
      ? new UserProfileRef(obj.userProfileRef)
      : new UserProfileRef();
  }
}
