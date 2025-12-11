import {Injectable} from '@angular/core';
import {SearchInput} from '../../../../models/search-input.model';
import {ManufacturerSearch} from '../manufacturer/models/manufacturer-search.model';
import {NomenclatureSearch} from '../nomenclature/models/nomenclature-search.model';

@Injectable()
export class AssetClassificationServiceMock {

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
  public editManufacturerElement: string = '';
  public canEditManufacturer: boolean = false;
  public manufacturerSearchInput: SearchInput = new SearchInput();

  constructor() {
  }

  public checkManufacturerEditPermission(): void {
    this.canEditManufacturer = false;
  }

}
