import {Phone} from './phone.model';

export class ContactInformation {
  public phone: Array<Phone>;
  public email: string;

  constructor(obj?: any) {
   this.phone = (obj && obj.hasOwnProperty('phone')) ? obj.phones.map(phone => new Phone(phone)) : [];
    this.email = (obj && obj.hasOwnProperty('email')) ? obj.email : '';
  }

}
