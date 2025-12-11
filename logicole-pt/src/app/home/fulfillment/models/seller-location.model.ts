import {Contact} from '@lc-app-models';
import {SellerAddress} from './seller-address.model';
import {SellerRef} from './seller-ref.model';

export class SellerLocation {
  public id: string;
  public sellerRef: SellerRef;
  public name: string;
  public address: SellerAddress;
  public contact: Contact;
  public alternateAddress: SellerAddress;
  public remitToAddress: SellerAddress;
  public alternateContact: Contact;

  constructor(obj?: any);
  constructor(obj: SellerLocation){
    this.id = obj && obj.id || '';
    this.sellerRef = obj && obj.sellerRef || new SellerRef();
    this.name = obj && obj.name || '';
    this.address = obj && obj.address || new SellerAddress();
    this.contact = obj && obj.contact || new Contact();
    this.alternateAddress = obj && obj.alternateAddress || new SellerAddress();
    this.remitToAddress = obj && obj.remitToAddress || new SellerAddress();
    this.alternateContact = obj && obj.alternateContact || new Contact();
  }
}
