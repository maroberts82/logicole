import {UserProfileRef} from '../../../../models/user-profile-ref.model';

export class CustodianRef {
  public id: string;
  public title: string;
  public firstName: string;
  public lastName: string;
  public profileRef: UserProfileRef;
  public email: string;
  public phoneNumber: string;
  public building: string;
  public room: string;


  constructor(obj?: Partial<CustodianRef>) {
    this.id = obj?.id ?? '';
    this.title = obj?.title ?? '';
    this.firstName = obj?.firstName ?? '';
    this.lastName = obj?.lastName ?? '';
    this.phoneNumber = obj?.phoneNumber ?? '';
    this.email = obj?.email ?? '';
    this.profileRef = (obj?.profileRef !== undefined)
      ? new UserProfileRef(obj.profileRef)
      : new UserProfileRef();
    this.building = obj?.building ?? '';
    this.room = obj?.room ?? '';
  }
}
