
import {Contact} from '@lc-app-models';
import {Address} from '../../asset/classification/manufacturer/models/address.model';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {FacilityOrgFunctionRef} from './facility-org-function-ref.model';

export class FacilityBusinessContactDetail {
  public contacts: Contact[] = [];
  public address: Address;
  public businessContactRef: BusinessContactRef;
  public facilityOrgFunctionRef: FacilityOrgFunctionRef;
  public isDeleted: boolean;
}
