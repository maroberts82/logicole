import {Contact} from '../../../../models/contact.model';

export class InvShipper {
  public id: string;
  public name: string;
  public shipperCode: string;
  public shipperAccountNumber: string;
  public shipperPointOfContact: Contact;
  public shipperPhone: string;
  public shipperEmail: string;
  public shipperUrl: string;
  public isActive: boolean;

  constructor(obj?: InvShipper) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.shipperCode = obj && obj.shipperCode || '';
    this.shipperAccountNumber = obj && obj.shipperAccountNumber || '';
    this.shipperPointOfContact = obj && obj.shipperPointOfContact || new Contact();
    this.shipperPhone = obj && obj.shipperPhone || '';
    this.shipperUrl = obj && obj.shipperUrl || '';
    this.isActive = obj && obj.isActive || false;
  }
}
