import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {Contact} from '@lc-app-models';
import {Address} from '../../classification/manufacturer/models/address.model';

export class AssetBusinessContact {
  public contacts: Contact[] = [];
  public address: Address;
  public businessContactRef: BusinessContactRef;
}
