import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {Contact} from '@lc-app-models';
import {v4 as uuid} from 'uuid';
import {ProjectBusinessContact} from './project-business-contact';
import {Address} from '../../../asset/classification/manufacturer/models/address.model';

export class ProjectAssign {
  public assignmentReason: string;
  public assignmentDate: Date;
  public completionDate: Date;
  public businessContact: ProjectBusinessContact;

  // PT only
  public isMarkedForDelete: boolean = false;
  public isNewRecord: boolean = false;
  public hasDateError: boolean = false;
  public businessContactRef: BusinessContactRef;
  public selectedContact: Contact;
  public businessContactOptions: Contact[];
  public dropdownContact: any;
  public formattedName: string = '';
  public formattedPhoneNumbers: string = '';
  public ptId: string = '';
  public isBusinessContactDeleted: boolean = false;
  public address: Address;
  public isContactDeleted: boolean = false;
  public hasBusinessContactError: boolean = false;
  public hasPocError: boolean = false;


  constructor(obj?: ProjectAssign) {
    this.assignmentReason = obj && obj.assignmentReason || null;
    this.assignmentDate = obj && obj.assignmentDate || null;
    this.completionDate = obj && obj.completionDate || null;
    this.businessContact = obj && obj.businessContact || new ProjectBusinessContact();
    this.businessContactRef = obj && obj.businessContactRef || new BusinessContactRef();
    this.address = obj && obj.address || new Address();
    this.selectedContact = obj && obj.selectedContact || new Contact();
    this.businessContactOptions = obj && obj.businessContactOptions || null;
    this.formattedName = obj && obj.formattedName || '';
    this.formattedPhoneNumbers = obj && obj.formattedPhoneNumbers || '';
    this.ptId = obj && obj.ptId || uuid();

    this.isNewRecord = obj && obj.isNewRecord || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.hasDateError = obj && obj.hasDateError || false;
    this.isBusinessContactDeleted = obj && obj.isBusinessContactDeleted || false;
    this.isContactDeleted = obj && obj.isContactDeleted || false;
    this.hasBusinessContactError = obj && obj.hasBusinessContactError || false;
    this.hasPocError = obj && obj.hasPocError || false;
  }
}
