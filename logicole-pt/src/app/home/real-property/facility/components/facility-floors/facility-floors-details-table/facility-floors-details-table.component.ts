import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Floor} from 'app/home/real-property/space/models/floor.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from 'app/services/permission.service';
import {FloorService} from 'app/home/real-property/services/floor.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SpaceApiService} from '../../../../services/space-api.service';
import {finalize, switchMap, takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {BsModalRef, BsModalService} from 'ngx-bootstrap/modal';
import {UtilService} from '../../../../../../services/util.service';
import {FacilityFloorsViewMode} from '../../../../models/facility-floors-view-mode.model';
import {NotificationService} from '@lc-services/*';
import {FacilityService} from '../../../../services/facility.service';
import {Facility} from '../../../../models/facility.model';

@Component({
  selector: 'lc-facility-floors-details-table',
  templateUrl: './facility-floors-details-table.component.html'
})
export class FacilityFloorsDetailsTableComponent implements OnInit, OnDestroy, OnChanges {

  @Input() public facility: Facility;
  @Input() public isFacilityActive: boolean;
  @Output() public viewModeChanged: EventEmitter<FacilityFloorsViewMode> = new EventEmitter<FacilityFloorsViewMode>();

  @ViewChild('floorDetailsWrapper', { static: true })
  public floorDetailsWrapperComponent: LcDataWrapperComponent;
  public floorDetailsWrapperSettings: LcDataWrapperSettings = {
    id: 'floorDetailsWrapper',
    isInnerObject: false,
    title: 'Floors',
    dataFields: [
      { name: 'identifier', label: 'Floor Number', sortable: true, filterable: true, exportable: true },
      { name: 'name', label: 'Floor Name', sortable: true, filterable: true, exportable: true },
      { name: 'description', label: 'Floor Description', sortable: true, filterable: true, exportable: true },
      { name: 'height', label: 'Floor Height', sortable: true, filterable: true, exportable: true },
      { name: 'elevation', label: 'Floor Elevation', sortable: true, filterable: true, exportable: true },
      { name: 'isVacantStr', label: 'Floor Vacant', sortable: true, filterable: true, exportable: true }
    ],
    exportSettings: {
      columns: [
        { header: 'Floor Number', fieldName: 'identifier' },
        { header: 'Floor Name', fieldName: 'name' },
        { header: 'Floor Description', fieldName: 'description' },
        { header: 'Floor Height', fieldName: 'height' },
        { header: 'Floor Elevation', fieldName: 'elevation' },
        { header: 'Floor Vacant', fieldName: 'isVacantStr' }
      ],
      generateHeaders: true,
      fileName: 'floors',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: true,
    sortSettings: { customSort: this.sortFloors }
  };

  public loadingData: boolean = false;
  public editingFloors: boolean = false;
  public editFloors: Array<Floor>;
  public editRow: Floor = null;
  public deleteRow: Floor = null;
  public floor: Floor = null;

  public displayedFloors: Floor[] = [];

  public canView: boolean = false;
  public canCreate: boolean = false;
  public canUpdate: boolean = false;

  public deleteModalRef: BsModalRef;

  private facilityUpdated$: Subject<string> = new Subject<string>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public facilityService: FacilityService,
    private floorService: FloorService,
    private modalService: BsModalService,
    private notificationService: NotificationService,
    private permissionService: PermissionService,
    private spaceApiService: SpaceApiService,
    private utilService: UtilService) {
  }

  public ngOnInit() {
    this.canCreate = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_FLOOR_CREATE);
    this.canUpdate = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_FLOOR_UPDATE);
    this.canView = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_FLOOR_VIEW_FLOORPLAN);
    this.loadFloors();
    this.facilityUpdated$.next(this.facility.id);
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.facility && !changes.facility.firstChange) {
      if (!this.utilService.compareObjectsById(changes.facility.currentValue, changes.facility.previousValue)) {
        this.facilityUpdated$.next(changes.facility.currentValue.id);
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadFloors(): void {
    this.facilityUpdated$
      .pipe(
        switchMap(facilityId => {
          this.loadingData = true;
          return this.spaceApiService.getFloorsByFacilityId(facilityId).pipe(
            finalize(() => this.loadingData = false)
          );
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(response => {
        this.displayedFloors = [];
        for (let i = 0; i < response.length; i++) {
          const summary: Floor = response[i];

          if (!this.floorService.selectedFloorId || this.floorService.selectedFloorId === summary.id) {
            summary.isVacantStr = summary.isVacant ? 'Yes' : 'No';
            this.displayedFloors.push(new Floor(summary));
          }
        }

        this.floorService.selectedFloorId = '';
        this.floorDetailsWrapperComponent.populateDataList(this.displayedFloors);
      });
  }

  public createFloor(floor: Floor): void {
    this.loadingData = true;
    this.spaceApiService.addFloorToFacility(this.facility.id, floor)
      .pipe(
        tap(() => this.loadingData = false),
        takeUntil(this.destroy$))
      .subscribe((floor) => {
        this.notificationService.successMsg('Floor ' + floor.identifier + ' has been created.');
        this.floor = null;
        this.facilityUpdated$.next(this.facility.id);
        this.setEditing(false);
      });
  }

  public deleteFloor(floor: Floor): void {
    this.loadingData = true;
    this.spaceApiService.deleteFloorById(floor.id)
      .pipe(
        tap(() => this.loadingData = false),
        takeUntil(this.destroy$))
      .subscribe((floor) => {
        this.notificationService.successMsg('Floor ' + floor.identifier + ' has been deleted.');
        this.deleteRow = null;
        this.facilityUpdated$.next(this.facility.id);
      });
  }

  public updateFloor(floor: Floor): void {
    this.loadingData = true;
    this.spaceApiService.updateFloor(floor)
      .pipe(
        tap(() => this.loadingData = false),
        takeUntil(this.destroy$))
      .subscribe((floor) => {
        this.notificationService.successMsg('Floor ' + floor.identifier + ' has been updated.');
        this.setEditing(false);
        this.editRow = null;
        this.editFloors = null;
        this.facilityUpdated$.next(this.facility.id);
      });
  }

  public isViewFloorPlanDisabled(floor: Floor): boolean {
    let isDisabled: boolean = !this.canView;
    if (!isDisabled) {
      isDisabled = !this.floorHasFloorplan(floor);
    }
    return isDisabled;
  }

  public onViewFloorPlanButtonClicked(floor: Floor): void {
    const showFloorplan = this.floorHasFloorplan(floor);
    this.floorService.selectedFloor = floor;
    if (showFloorplan) {
      this.changeViewMode(FacilityFloorsViewMode.ViewFloorplanMode);
    }
  }

  public changeViewMode(newMode: FacilityFloorsViewMode): void {
    if (this.viewModeChanged) {
      this.viewModeChanged.emit(newMode);
    }
  }

  public allDataUpdated(data: any): void {
    this.displayedFloors = data || [];
  }

  public dataDisplayUpdated(data: any): void {
    this.displayedFloors = data || [];
  }

  public addFloor() {
    this.setEditing(true);
    this.floor = new Floor();
  }

  public addingFloor(): boolean {
    return this.floor === null;
  }

  public cancelSaveNewFloor() {
    this.setEditing(false);
    this.floor = null;
  }

  public isEditingThisRow(record: Floor): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public editClicked(record: Floor): void {
    this.setEditing(true);
    this.editRow = record;
    this.editFloors = this.displayedFloors.map(obj => new Floor(obj));
  }

  public deleteClicked(floor: Floor, template): void {
    this.deleteRow = floor;
    this.deleteModalRef = this.modalService.show(template);
  }

  public saveClicked(floor: Floor): void {
    this.updateFloor(floor);
  }

  public cancelClicked(): void {
    this.setEditing(false);
    this.displayedFloors = this.editFloors;
    this.editRow = null;
  }

  public confirmDeletion() {
    this.deleteModalRef.hide();
    this.deleteFloor(this.deleteRow);
  }

  private floorHasFloorplan(floor: Floor): boolean {
    let floorHasFloorplan: boolean = true;
    if (this.utilService.isNullOrUndefined(floor)) {
      floorHasFloorplan = false;
    } else if (this.utilService.isNullOrUndefined(floor.drawing)) {
      floorHasFloorplan = false;
    } else if (this.utilService.isNullOrUndefined(floor.drawing.fileRef)) {
      floorHasFloorplan = false;
    }
    return floorHasFloorplan;
  }

  private setEditing(isEditing: boolean): void {
    this.editingFloors = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }

  public sortFloors(data: Floor[], sortField: string): Floor[] {
    // NOTE: This is a custom implementation of the transform method found in
    // class StringArrayCaseInsensitiveSortPipe.
    /*
     If you want the sort order to be revers add a '-' to the beginning of the field
     ie. "-name"
     */
    let backward = false;
    if (sortField.charAt(0).match('-')) {
      backward = true;
      sortField = sortField.slice(1, sortField.length);
    }


    if (data) {
      data.sort((a: any, b: any) => {
        // Note: this varies slightly from StringArrayCaseInsensitiveSortPipe transform()
        // method, since nested fields are not accounted for.
        let propertyA: number | string | boolean = a[sortField];
        let propertyB: number | string | boolean = b[sortField];

        if (propertyA === null || (typeof propertyA === 'undefined')) {
          propertyA = '';
        }

        if (propertyB === null || (typeof propertyB === 'undefined')) {
          propertyB = '';
        }

        if (typeof propertyA === 'string') {
          propertyA = propertyA.toLowerCase();
        }

        if (typeof propertyB === 'string') {
          propertyB = propertyB.toLowerCase();
        }

        // Custom logic not in StringArrayCaseInsensitiveSortPipe transform method
        // to convert both strings to numbers if they are numeric, so numeric fields
        // always sort properly
        if ((typeof propertyA === 'string') && (typeof propertyB === 'string')) {
          // '+' prefix will convert to number if string is numeric
          if ((!isNaN(+propertyA)) && (!isNaN(+propertyB))) {
            // convert values to numbers
            propertyA = parseFloat(propertyA);
            propertyB = parseFloat(propertyB);
          }
        }
        if (!backward) {
          if (propertyA < propertyB) {
            return -1;
          } else if (propertyA > propertyB) {
            return 1;
          } else {
            return 0;
          }
        } else {
          if (propertyA > propertyB) {
            return -1;
          } else if (propertyA < propertyB) {
            return 1;
          } else {
            return 0;
          }
        }
      });
    }
    return data;
  }
}
