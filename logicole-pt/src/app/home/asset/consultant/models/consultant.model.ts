'use strict';

import {OrganizationRef} from '@lc-app-models';
import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {ModalityRef} from '../../modality/models/modality-ref.model';

export class Consultant {
  public isActive: boolean;

  public email: string;
  public id: string;
  public phoneNumber: string;

  public managedByNodeRef: Partial<OrganizationRef>;
  public modalityRefs: Array<ModalityRef> = [];
  public userProfileRef: UserProfileRef;

  // PT Only:
  public activeStatusText: string = '';
  public fullName: string = '';
  public managedBy: string = '';

  constructor(obj?: Partial<Consultant>) {
    this.id = obj?.id ?? '';
    this.email = obj?.email ?? '';
    this.phoneNumber = obj?.phoneNumber ?? '';
    this.isActive = obj?.isActive ?? true;
    this.managedByNodeRef = (obj?.managedByNodeRef !== undefined)
      ? new OrganizationRef(obj.managedByNodeRef)
      : new OrganizationRef();
    this.modalityRefs = (obj && obj.hasOwnProperty('modalityRefs'))
      ? obj.modalityRefs.map(ref => new ModalityRef(ref))
      : [];
    this.userProfileRef = (obj?.userProfileRef !== undefined)
      ? new UserProfileRef(obj.userProfileRef)
      : new UserProfileRef();
    this.fullName = obj?.userProfileRef?.fullName ?? '';
  }
}
