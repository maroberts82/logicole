import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {PermissionService} from '../../../../services/permission.service';
import {UtilService} from '../../../../services/util.service';
import {RouteInfo} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {ZoneRef} from '../../space/models/zone-ref.model';
import {LcZoneSelection} from '../../models/lc-zone-selection.model';
import {FacilityRef} from '../../models/facility-ref.model';
import {SpaceService} from '../../services/space.service';

@Component({
  selector: 'lc-zone-selection-control',
  templateUrl: './lc-zone-selection-control.component.html'
})
export class LcZoneSelectionControlComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public newRecord: boolean = false;
  @Input() public parentRecordId: string;
  @Input() public panelCollapsed: boolean = false;
  @Input() public facilityRefs: FacilityRef[] = [];
  @Input() public zoneRefs: ZoneRef[] = [];
  @Input() public isParentRecordBeingEdited: boolean = true;
  @Input() private navigateToOnMissingParentRecord: RouteInfo;
  @Input() private editPermission: string;

  /*
    The following output properties are for sending back information about the state of the control:

      isEditingZonesChangedEvent: sends back a boolean indicating whether or not the the control is
                                  in edit mode so that the other panels can be enabled/disabled.
      saveZonesEvent:             sends back the zoneRefs that are being selected. Because the save
                                  method may be different for each type of parent record (e.g.,
                                  project or requirement, etc.), the parent record does the saving.
                                  For example, in the declaration for the control in the parent HTML
                                  component, you would have a parameter like this:

                                    (saveZonesEvent)="saveZones($event)"

                                  And then in the .ts file for the parent component, you would have
                                  a method to do the save:

                                    public saveZones(zoneRefs) {
                                      this.requirementsService.saveRequirementZones(zoneRefs);
                                    }
  */

  @Output() private isEditingZonesChangedEvent = new EventEmitter<boolean>();
  @Output() private saveZonesEvent = new EventEmitter<ZoneRef[]>();

  public isEditingZones: boolean = false;
  public loadingZones: boolean = false;
  public isAllSelected: boolean = false;
  public hasEditZonesPermission = false;
  public zones: LcZoneSelection[] = [];
  public currentlyAvailableZones: LcZoneSelection[] = [];
  public allAvailableZones: LcZoneSelection[] = [];
  public selectedZones: LcZoneSelection[] = [];

  @ViewChild('availableZonesTableWrapper')
  public availableZonesTableWrapperComponent: LcDataWrapperComponent;
  public availableZonesTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableZonesTableWrapper',
    title: 'All Zones',
    dataFields: [
      {name: 'name', label: 'Zone Name', sortable: true, filterable: true, exportable: true},
      {name: 'zoneTypeRef.name', label: 'Zone Type', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Zone Description', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };
  public availableZonesPagingSelections: number[] = [10, 25, 50, 75, 100];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private spaceService: SpaceService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
    this.setIsEditingZones(false);
  }

  public ngOnInit() {
    if (this.utilService.isNullOrEmpty(this.parentRecordId)) {
      this.navigationService.navigateTo(this.navigateToOnMissingParentRecord);
    }
    this.hasEditZonesPermission = this.permissionService.checkElements(this.editPermission);
    this.populateZoneList();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private setIsEditingZones(isEditingZones) {
    this.isEditingZones = isEditingZones;
    this.isEditingZonesChangedEvent.emit(isEditingZones);
  }

  public cancelEditZones(): void {
    this.setIsEditingZones(false);
  }

  public editZones() {
    this.setIsEditingZones(true);
    this.panelCollapsed = false;
    this.selectedZones = [];
    this.loadZones();
  }

  public populateZoneList() {
    if (this.zoneRefs) {
      if (this.zoneRefs.length > 0) {
        this.loadingZones = true;
        const zoneIds: string[] = [];
        this.zoneRefs.forEach(zoneRef => {
          zoneIds.push(zoneRef.id);
        });
        if (zoneIds.length > 0) {
          this.spaceService.getZonesByIds(zoneIds)
            .pipe(takeUntil(this.destroy$))
            .subscribe(zones => {
              zones.forEach(value => value.name = this.utilService.isNullOrEmpty(value.name) ? '' : value.name);
              this.zones = this.utilService.sortByName(zones, 'name');
              this.loadingZones = false;
            }, error => {
              this.loadingZones = false;
            });
        } else {
          this.zones = [];
          this.loadingZones = false;
        }
      } else {
        this.zones = [];
      }
    } else {
      this.zones = [];
    }
  }

  public loadZones(): void {
    const facilityIds: string[] = [];
    this.allAvailableZones = [];

    if (this.facilityRefs.length > 0) {
      this.facilityRefs.forEach(facilityRef => {
        if (!this.utilService.isNullOrEmpty(facilityRef)) {
          facilityIds.push(facilityRef.id);
        }
      });

      if (facilityIds.length > 0) {
        this.loadingZones = true;
        this.spaceService.getZonesByFacilityIds(facilityIds)
          .pipe(takeUntil(this.destroy$))
          .subscribe(zones => {
              zones.forEach(value => value.name = this.utilService.isNullOrEmpty(value.name) ? '' : value.name);
              this.allAvailableZones = this.utilService.sortByName(zones, 'name');
              this.setSelectedZones();

              this.allAvailableZones
                .filter(availableZone => this.selectedZones
                  .find(selectedZone => selectedZone.id === availableZone.id)
                )
                .forEach(foundZone => {
                  foundZone.selected = true;
                });

              this.availableZonesTableWrapperComponent.populateDataList(this.allAvailableZones);
              this.isAllSelected = false;
              this.loadingZones = false;
            },
            (error) => {
              this.loadingZones = false;
            });
      }
    }
  }

  public setSelectedZones(): void {
    if (this.utilService.isArrayNullOrEmpty(this.zones)) {
      return;
    }
    for (let i = 0; i < this.zones.length; i++) {
      const index: number = this.selectedZones.findIndex(x => x.id === this.zones[i].id);
      if (index === -1) {
        const zone: LcZoneSelection = new LcZoneSelection(this.zones[i]);
        this.selectedZones.push(zone);
      }
    }
  }

  public saveZones(): void {
    const zonesToSave: ZoneRef[] = [];
    if (this.selectedZones.length > 0) {
      for (let i = 0; i < this.selectedZones.length; i++) {
        const ref: ZoneRef = new ZoneRef();
        ref.id = this.selectedZones[i].id;
        ref.name = this.selectedZones[i].name;
        ref.description = this.selectedZones[i].description;
        ref.zoneTypeRef = this.selectedZones[i].zoneTypeRef;
        zonesToSave.push(ref);
      }
    }
    this.saveZonesEvent.emit(zonesToSave);
    this.availableZonesTableWrapperComponent.populateDataList([]);
    this.setIsEditingZones(false);
  }

  public trackById(index, zone: LcZoneSelection): string {
    return zone.id;
  }

  public availableZonesAllDataUpdated(data: any): void {
    this.allAvailableZones = data.length ? data : [];
  }

  public availableZonesDataUpdated(data: any): void {
    this.currentlyAvailableZones = data.length ? data : [];
  }

  public onCheckboxChange(selected: boolean, zone: LcZoneSelection): void {
    // Put the zone in the list to display at the top
    if (selected) {
      this.selectedZones.push(zone);
    } else {
      // Uncheck the zone in the table when dismissed from the top
      const selection = this.allAvailableZones.filter(selection => selection.id === zone.id);
      if (selection.length > 0) {
        selection[0].selected = false;
      }
      const index: number = this.selectedZones.findIndex(x => x.id === zone.id);
      if (index !== -1) {
        this.selectedZones.splice(index, 1);
      }
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    if (!selected) {
      this.selectedZones = [];
    }
    for (let i = 0; i < this.allAvailableZones.length; i++) {
      this.allAvailableZones[i].selected = selected;
      // This checks to make sure zone hasn't already been added
      if (selected) {
        const index: number = this.selectedZones.findIndex(x => x.id === this.allAvailableZones[i].id);
        if (index === -1) {
          this.selectedZones.push(this.allAvailableZones[i]);
        }
      }
    }
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (!this.utilService.isNullOrEmpty(changes.zoneRefs)) {
      if (!changes.zoneRefs.isFirstChange()) {
        if (!this.utilService.compareObjectArraysById(changes.zoneRefs.currentValue, changes.zoneRefs.previousValue)) {
          this.populateZoneList();
        }
      }
    }
  }
}
