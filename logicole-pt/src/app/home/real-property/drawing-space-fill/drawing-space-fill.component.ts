import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DepartmentFill} from '../../../models/floor-plan/department-fill.model';
import {DrawingLookupApiService} from '../../../services/drawing-lookup-api.service';
import {SpaceLookupApiService} from '../services/space-lookup-api.service';
import {ElementConstants} from '../../../constants';

@Component({
  selector: 'lc-drawing-space-fill',
  templateUrl: './drawing-space-fill.component.html'
})
export class DrawingSpaceFillComponent implements OnInit, OnDestroy {
  public lookupTypeText = 'Department Fill';
  public loadingData: boolean = false;
  public lookups: Array<DepartmentFill>;
  public editLookups: Array<DepartmentFill>;
  public editRow: DepartmentFill = null;
  public lookup: DepartmentFill = null;
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public fillPatterns: Array<string> = [];
  public editElement: string = ElementConstants.REAL_PROPERTY_DRAWING_SPACE_FILL_VIEW;

  @ViewChild('departmentFillLookupWrapper', {static: true})
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Department Fills',
    dataFields: [
      {name: 'siteRef.name', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'departmentId', label: 'Department Id', sortable: true, filterable: true, exportable: true},
      {name: 'departmentName', label: 'Department Name', sortable: true, filterable: true, exportable: true},
      {name: 'spaceFillColor', label: 'Space Fill Color', sortable: false, filterable: false, exportable: true},
      {name: 'spaceFillPattern', label: 'Space Fill Pattern', sortable: false, filterable: false, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Site Name', fieldName: 'siteRef.name'},
        {header: 'Department Id', fieldName: 'departmentId'},
        {header: 'Department Name', fieldName: 'departmentName'},
        {header: 'Space Fill Color', fieldName: 'spaceFillColor'},
        {header: 'Space Fill Pattern', fieldName: 'spaceFillPattern'}
      ],
      generateHeaders: true,
      fileName: 'departmentFills',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private drawingLookupApiService: DrawingLookupApiService,
              private spaceLookupApiService: SpaceLookupApiService) {

  }

  public ngOnInit() {
    this.getAllLookups();
    this.loadFillPatterns();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.drawingLookupApiService.getDepartmentFills()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public loadFillPatterns(): void {
    this.spaceLookupApiService.getAllSpaceFillPatterns()
      .pipe(takeUntil(this.destroy$))
      .subscribe(fillPatterns => {
        this.fillPatterns = fillPatterns;
      });
  }

  public updateLookup(lookup: DepartmentFill): void {
    this.loadingData = true;
    this.drawingLookupApiService.updateDepartmentFill(lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.editRow = null;
        this.editLookups = null;
        this.loadingData = false;
      });
  }

  public populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: DepartmentFill[]): void {
    if (data && data.length > 0) {
      this.lookups = data || [];
    }
  }

  public trackLookups(index: number, record: DepartmentFill) {
    return record.departmentId;
  }

  public isEditingThisRow(record: DepartmentFill): boolean {
    return this.editRow && this.editRow.departmentId === record.departmentId;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: DepartmentFill): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new DepartmentFill(obj));
  }

  public saveClicked(lookup: DepartmentFill): void {
    this.updateLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }
}
