import {MinimumEssentialCharacteristicsRef} from '../../../asset/minimum-essential-characteristics/models/minimum-essential-characteristics-ref.model';
import {CatalogItem} from './catalog-item.model';
import {DeviceCodeNomenclatureOption} from './device-code-nomenclature-option.model';

export class RequestedEquipment {
  public catalogId: string;
  public description: string;
  public isFoundInCatalog: boolean;
  public manufacturer: string;
  public model: string;
  public deviceCode: string;
  public nomenclature: string;
  public otherSystemRequired: string;
  public unitCost: number;
  public mecRef: MinimumEssentialCharacteristicsRef;
  public characteristics: string;
  public isDeviceCodeLinkedToMec: boolean;
  public isPrimaryProduct: boolean = true;
  // Only used for items in the products array
  public catalogShortItemDesc: string;

  // PT only
  public searchText: string;
  public searchingCatalog: boolean = false;
  public searchResults: CatalogItem[] = [];
  public catalogSearchResultsDisplayList: CatalogItem[] = [];
  public nomenclatureOpt: string;
  public manufacturerOpt: string;
  public deviceList: DeviceCodeNomenclatureOption[] = [];

  constructor(obj?: any) {
    this.catalogId = obj && obj.catalogId || '';
    this.description = obj && obj.description || '';
    this.isFoundInCatalog = obj && obj.isFoundInCatalog || false;
    this.manufacturer = obj && obj.manufacturer || '';
    this.model = obj && obj.model || '';
    this.deviceCode = obj && obj.deviceCode || '';
    this.nomenclature = obj && obj.nomenclature || '';
    this.otherSystemRequired = obj && obj.otherSystemRequired || '';
    this.unitCost = obj && obj.unitCost || null;
    this.mecRef = obj && obj.mecRef || null;
    this.characteristics = obj && obj.characteristics || '';
    this.isDeviceCodeLinkedToMec = obj && obj.isDeviceCodeLinkedToMec || true;
  }
}
