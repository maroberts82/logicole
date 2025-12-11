import {Note, OrganizationRef} from '@lc-app-models';
import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {ECustodianType} from '../enums/custodian-type.enum';

export class Custodian {
  public departureDate: Date;
  public lastInventoryDate: Date;
  public nextInventoryDate: Date;
  public orientationDate: Date;
  public startDate: Date;

  public building: string;
  public email: string;
  public firstName: string;
  public id: string;
  public lastInventoryMethod: string;
  public lastInventoryReason: string;
  public lastName: string;
  public phoneNumber: string;
  public room: string;
  public title: string;

  public custodianType: ECustodianType;
  public customerRef: Partial<OrganizationRef>;
  public managedByNodeRef: Partial<OrganizationRef>;
  public notes: Array<Note> = [];
  public profileRef: UserProfileRef;

  // PT Only:
  public lastInventoryDateFormatForCsv: string = '';
  public nextInventoryDateFormatForCsv: string = '';
  public subcustodianName: string = '';
  public selected: boolean = false;

  constructor(obj?: Partial<Custodian>) {
    this.id = obj?.id ?? '';
    this.title = obj?.title ?? '';
    this.firstName = obj?.firstName ?? '';
    this.lastInventoryMethod = obj?.lastInventoryMethod ?? '';
    this.lastInventoryReason = obj?.lastInventoryReason ?? '';
    this.lastName = obj?.lastName ?? '';
    this.phoneNumber = obj?.phoneNumber ?? '';
    this.email = obj?.email ?? '';
    this.managedByNodeRef = (obj?.managedByNodeRef !== undefined)
      ? new OrganizationRef(obj.managedByNodeRef)
      : new OrganizationRef();
    this.customerRef = (obj?.customerRef !== undefined)
      ? new OrganizationRef(obj.customerRef)
      : new OrganizationRef();
    this.profileRef = (obj?.profileRef !== undefined)
      ? new UserProfileRef(obj.profileRef)
      : new UserProfileRef();
    this.building = obj?.building ?? '';
    this.room = obj?.room ?? '';
    this.startDate = (obj?.startDate !== undefined && obj?.startDate !== null)
      ? obj.nextInventoryDate
      : null;
    this.orientationDate = (obj?.orientationDate !== undefined && obj?.orientationDate !== null)
      ? obj.nextInventoryDate
      : null;
    this.departureDate = (obj?.departureDate !== undefined)
      ? obj.nextInventoryDate
      : null;
    this.lastInventoryDate = (obj?.lastInventoryDate !== undefined && obj?.lastInventoryDate !== null)
      ? obj.lastInventoryDate
      : null;
    this.nextInventoryDate = (obj?.nextInventoryDate !== undefined && obj?.nextInventoryDate !== null)
      ? obj.nextInventoryDate
      : null;
    this.custodianType = obj?.custodianType ?? null;
  }
}
