import {Injectable} from '@angular/core';
import {ManufacturerSearch} from '../manufacturer/models/manufacturer-search.model';
import {NotificationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {NomenclatureSearch} from '../nomenclature/models/nomenclature-search.model';
import {SearchInput} from '../../../../models/search-input.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';

@Injectable()
export class AssetClassificationService {
  public filters: any = [];
  public searchWithinResults: any = [];

  public editingAnyComponent: boolean = false;
  public searchButtonClicked: boolean = false;

  public maxRecordCount: number = 500;

  public maxRecordInfoMessage: string;
  public searchInput: string = '';

  public allManufacturerSearchRecords: Array<ManufacturerSearch> = [];
  public allNomenclatureSearchRecords: Array<NomenclatureSearch> = [];
  public displayedManufacturerSearchResults: Array<ManufacturerSearch> = [];
  public displayedNomenclatureSearchResults: Array<NomenclatureSearch> = [];
  public manufacturerSearchRecords: Array<ManufacturerSearch> = [];
  public nomenclatureSearchRecords: Array<NomenclatureSearch> = [];

  public commonModelSearchInput: SearchInput = new SearchInput();
  public nomenclatureSearchInput: SearchInput = new SearchInput();

  public editManufacturerElement: string = ElementConstants.ASSET_MANUFACTURER_EDIT;
  public canEditManufacturer: boolean = false;
  public manufacturerSearchInput: SearchInput = new SearchInput();

  constructor(protected loaderService: LoaderService,
              public notificationService: NotificationService,
              private permissionService: PermissionService) {}

  public checkManufacturerEditPermission(): void {
    this.canEditManufacturer = this.permissionService.checkElements(this.editManufacturerElement);
  }

}
