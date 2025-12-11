import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {COBieApiService} from '../../../services/cobie-api.service';
import {COBieFacilityImport} from '../../models/cobie-facility-import.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {COBieFileImport} from '../../models/cobie-file-import.model';

@Component({
  selector: 'lc-cobie-facility',
  templateUrl: './cobie-facility.component.html'
})
export class COBieFacilityComponent implements OnInit, OnDestroy {

  @Input() public cobieFileImport: COBieFileImport;

  public isLoading = false;
  public allCobieFacilityImports: Array<COBieFacilityImport> = [];
  public displayedCobieFacilityImports: Array<COBieFacilityImport> = [];

  @ViewChild('cobieFacilityImportWrapper', {static: true})
  public cobieFacilityImportWrapper: LcDataWrapperComponent;
  public cobieFacilityImportWrapperSettings: LcDataWrapperSettings = {
    id: 'cobieFacilityImportWrapper',
    title: 'Facility',
    isInnerObject: true,
    dataFields: [
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'createUserEmail', label: 'Created User Email', sortable: true, filterable: true, exportable: true},
      {name: 'createdDate', label: 'Create Date', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {name: 'facilityType', label: 'Facility Type', sortable: true, filterable: true, exportable: true},
      {name: 'installationName', label: 'Installation Name', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'linearUnitCode', label: 'Linear Unit Code', sortable: true, filterable: true, exportable: true},
      {name: 'facilityUnitOfMeasure', label: 'Facility UM', sortable: true, filterable: true, exportable: true},
      {name: 'volumeUnitCode', label: 'Volume Unit Code', sortable: true, filterable: true, exportable: true},
      {name: 'currencyUnitCode', label: 'Currency Unit', sortable: true, filterable: true, exportable: true},
      {name: 'grossArea', label: 'Gross Area', sortable: true, filterable: true, exportable: true},
      {name: 'externalSystemName', label: 'External System Name', sortable: true, filterable: true, exportable: true},
      {name: 'externalInstallationObjectTypeCode', label: 'External Installation Object Type Code', sortable: true, filterable: true, exportable: true},
      {name: 'externalInstallationObjectId', label: 'External Installation Object ID', sortable: true, filterable: true, exportable: true},
      {name: 'externalSiteObjectTypeCode', label: 'External Site Object Type Code', sortable: true, filterable: true, exportable: true},
      {name: 'externalSiteObjectId', label: 'External Site Object ID', sortable: true, filterable: true, exportable: true},
      {name: 'externalFacilityObjectTypeCode', label: 'External Facility Object Type Code', sortable: true, filterable: true, exportable: true},
      {name: 'externalFacilityObjectId', label: 'External Facility Object ID', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'installationDescription', label: 'Installation Description', sortable: true, filterable: true, exportable: true},
      {name: 'siteDescription', label: 'Site Description', sortable: true, filterable: true, exportable: true},
      {name: 'phaseCode', label: 'Phase Code', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'cobieFacilityImports',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cobieApiService: COBieApiService) {
  }

  public ngOnInit(): void {
    this.loadCOBieFacilities();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadCOBieFacilities(): void {
    if (this.cobieFileImport) {
      this.isLoading = true;
      this.cobieApiService.getCOBieFacilityImportsByFileImportId(this.cobieFileImport.id)
        .pipe(
          tap(() => {
            this.isLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
            this.allCobieFacilityImports = response;
            this.cobieFacilityImportWrapper.populateDataList(this.allCobieFacilityImports);
          }
        );
    }
  }

  public allDataUpdated(data: COBieFacilityImport[]): void {
    this.allCobieFacilityImports = data || [];
  }

  public dataDisplayUpdated(data: COBieFacilityImport[]): void {
    this.displayedCobieFacilityImports = data || [];
  }
}
