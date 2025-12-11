import {Contact} from '@lc-app-models';
import {Address} from '../../../asset/classification/manufacturer/models/address.model';

export class Personnel {
  public personnelId: string;
  public laborRate: number;
  public contact: Contact;
  public address: Address;

  // UI only
  public isFiltered: boolean = false;
  public isMarkedForDelete: boolean = false;
  public isNewRecord: boolean = false;

  constructor(obj?: Personnel) {
    this.personnelId = obj && obj.personnelId || '';
    this.laborRate = obj && obj.laborRate;
    this.contact = (obj && obj.contact ? new Contact(obj.contact) : new Contact());
    this.address = (obj && obj.address ? new Address(obj.address) : null);
  }
}
