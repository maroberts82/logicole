import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {FloorPlanLayer} from '../../../../../../models/floor-plan/floor-plan-layer.model';
import {DrawingLookupApiService} from '../../../../../../services/drawing-lookup-api.service';
import {ElementConstants} from '../../../../../../constants';

@Component({
  selector: 'lc-floor-plan-layer',
  templateUrl: './floor-plan-layer.component.html'
})
export class FloorPlanLayerComponent implements OnInit, OnDestroy {
  public lookupTypeText = 'Layer Element';
  public loadingData: boolean = false;
  public lookups: Array<FloorPlanLayer>;
  public editLookups: Array<FloorPlanLayer>;
  public editRow: FloorPlanLayer = null;
  public lookup: FloorPlanLayer = null;
  public lookupForDeletion: FloorPlanLayer = new FloorPlanLayer();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public floorPlanPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_DRAWING_MANAGEMENT_UPDATE;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('floorPlanLayerLookupWrapper', {static: true})
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Layer Elements',
    dataFields: [
      {name: 'category', label: 'Category', sortable: true, filterable: true, exportable: true},
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Category', fieldName: 'category'},
        {header: 'Name', fieldName: 'name'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'layerElements',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private drawingLookupApiService: DrawingLookupApiService,
              private loginService: LoginService) {

  }

  public ngOnInit() {
    this.getAllLookups();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.drawingLookupApiService.getFloorPlanLayers()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public createLookup(): void {
    this.loadingData = true;
    this.drawingLookupApiService.createFloorPlanLayer(this.lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.lookup = null;
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public updateLookup(lookup: FloorPlanLayer): void {
    this.loadingData = true;
    this.drawingLookupApiService.updateFloorPlanLayer(lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.editRow = null;
        this.editLookups = null;
        this.loadingData = false;
      });
  }

  public deleteLookup(record: FloorPlanLayer): void {
    this.loadingData = true;
    this.drawingLookupApiService.deleteFloorPlanLayer(record.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: FloorPlanLayer[]): void {
    this.lookups = data || [];
  }

  public trackLookups(index: number, record: FloorPlanLayer) {
    return record.id;
  }

  public hasManagePermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }

  public addLookup() {
    this.lookup = new FloorPlanLayer();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public cancelSaveNewLookup() {
    this.lookup = null;
  }

  public isEditingThisRow(record: FloorPlanLayer): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: FloorPlanLayer): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new FloorPlanLayer(obj));
  }

  public saveClicked(lookup: FloorPlanLayer): void {
    this.updateLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public setDeletionLookup(lookup: FloorPlanLayer) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new FloorPlanLayer();
    }
  }

  public getDeletionConfirmationMessage(): string {
    return `Are you sure you want to delete ${this.lookupForDeletion.name}`;
  }
}
