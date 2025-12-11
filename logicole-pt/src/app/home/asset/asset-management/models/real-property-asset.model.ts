import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';

export class RealPropertyAsset {
  public manufacturerBusinessContactRef: BusinessContactRef = new BusinessContactRef();
  public catalogNumber: string = '';
  public modelNumber: string = '';
  public rpssEngineeringId: string = '';
  public rpssSerial: string = '';
  public serialNumber: string = '';
}
