import {FacilityOrgFunctionRef} from './facility-org-function-ref.model';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';


export class FacilityBusinessContact {
  public businessContactRef: BusinessContactRef;
  public contactId: string = '';
  public facilityOrgFunctionRef: FacilityOrgFunctionRef;
}
