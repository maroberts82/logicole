import {ManufacturerRef} from '../../classification/manufacturer/models/manufacturer-ref.model';
import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';

export class ProductInformation {
  public catalogNumber: string = '';
  public manufacturerName: string = '';
  public modelNumber: string = '';
  public serialNumber: number = 0;
}
