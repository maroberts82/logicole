import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {Contact} from '@lc-app-models';
import {Address} from '../../../asset/classification/manufacturer/models/address.model';


export class ProjectBusinessContact {
  public contact: Contact;
  public address: Address;
  public businessContactRef: BusinessContactRef;
  public isBusinessContactDeleted: boolean;

  constructor(obj?: ProjectBusinessContact) {
    this.contact = (obj && obj.contact) ? new Contact(obj.contact) : null;
    this.address = (obj && obj.address) ? new Address(obj.address) : new Address();
    this.businessContactRef = (obj && obj.businessContactRef) ? new BusinessContactRef(obj.businessContactRef) : new BusinessContactRef();
    this.isBusinessContactDeleted = obj && obj.isBusinessContactDeleted || false;
  }
}
