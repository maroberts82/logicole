import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';
import {FundCodeRef} from '../../../finance/models/fund-code-ref.model';
import {ManufacturerRef} from '../../classification/manufacturer/models/manufacturer-ref.model';

export class MedicalEquipmentGeneralInformation {
  public isAccountable: boolean = false;
  public isMaintenanceRequired: boolean = false;

  public accountingStatusDate: Date;
  public returnDate: Date;

  public lifeExpectancyYearsQty: number;

  public accountingStatus: string = null;
  public commonModel: string = ''; // TODO: This is used as a placeholder during the Item to ItemRef refactoring
  public condition: string = '';
  public contractPurchaseOrderNumber: string = '';
  public manufacturerSerial: string = '';
  public nameplateManufacturer: string = '';
  public nameplateModelNumber: string = '';
  public ownershipType: string = '';
  public receivedFromDocumentNumber: string = '';

  public acquisitionFundCodeRef: FundCodeRef = new FundCodeRef();
  public commodityCodeRef: CommodityCodeRef = new CommodityCodeRef();
  public manufacturerRef: ManufacturerRef = new ManufacturerRef();






}
