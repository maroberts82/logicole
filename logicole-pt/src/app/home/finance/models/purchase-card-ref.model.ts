import {UserProfileRef} from '../../../models/user-profile-ref.model';

export class PurchaseCardRef {
  public id: string;
  public name: string;
  public isPrimary: boolean;
  public userProfileRef: UserProfileRef;

  constructor(obj?: PurchaseCardRef) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.isPrimary = obj && obj.isPrimary;
    this.userProfileRef = obj && obj.userProfileRef;
  }
}
