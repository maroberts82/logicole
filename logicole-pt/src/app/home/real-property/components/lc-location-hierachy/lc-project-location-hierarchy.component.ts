import {
  Component,
  EventEmitter,
  forwardRef,
  Injector,
  Input, OnDestroy,
  OnInit,
  Output
} from '@angular/core';
import {FormBuilder, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR} from '@angular/forms';
import {LocationHierarchyService} from '../../services/location-hierarchy.service';
import {UtilService} from '../../../../services/util.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {LcLocationHierachyComponent} from './lc-location-hierachy.component';
import {
  InstallationContainer,
  LocationHierarchyContainer,
  ResponsibleOrganizationContainer, SiteContainer
} from '../../models/location-hierarchy.container';
import {filter, finalize, map, takeUntil} from 'rxjs/operators';
import {Site} from '../../models/site.model';
import {mapOrgRefIdAndName} from '../../common/real-property-utils';
import {FacilitySummary} from '../../models/facility-summary.model';

@Component({
  selector: 'lc-project-location-hierarchy',
  templateUrl: './lc-project-location-hierarchy.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcProjectLocationHierarchyComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcProjectLocationHierarchyComponent),
      multi: true
    }
  ],
  styleUrls: ['./lc-location-hierachy.component.scss']
})
export class LcProjectLocationHierarchyComponent extends LcLocationHierachyComponent implements OnInit, OnDestroy {
  @Input() public responsibleOrganizationId: string;
  @Input() public readOnlyResponsibleOrganization: boolean;
  @Input() public disableResponsibleOrganization: boolean;
  @Output() public responsibleOrganizationEvent = new EventEmitter<any>();

  public responsibleOrganizationList: Array<ResponsibleOrganizationContainer> = [];
  private responsibleOrganizationControl: FormControl;
  constructor(public locationHierarchyService: LocationHierarchyService,
              public formBuilder: FormBuilder,
              public utilService: UtilService,
              public injector: Injector,
              public navigationService: StateNavigationService) {
    super(locationHierarchyService, formBuilder, utilService, injector, navigationService);
  }

  public ngOnInit() {
    super.ngOnInit();

    this.responsibleOrganizationControl = new FormControl({value: [], disabled: this.disableResponsibleOrganization});
    this.locationHierarchyForm.addControl('responsibleOrganization', this.responsibleOrganizationControl);
    this.locationHierarchyForm.updateValueAndValidity();

    this.responsibleOrganizationControl.valueChanges
      .pipe(
        takeUntil(this.destroy$)
      )
      .subscribe(organization => {
        this.facilityOptions = [];
        this.clearControl(this.facilityControl);
        if (organization && organization.name) {
          // This change is by the User.
          if (this.responsibleOrganizationControl.dirty) {
            this.responsibleOrganizationChange(organization.organizationRef.id);
          }
        }
      });
  }

  private responsibleOrganizationChange(responsibleOrganizationId: string): void {
    let siteId = (this.siteControl.value.site && this.siteControl.value.site.id ) ? this.siteControl.value.site.id : undefined;
    // If siteId still null or undefined, check locationHierarchy.  This occurs when editing the header
    if (!siteId && this.locationHierarchyContainer && this.locationHierarchyContainer.site) {
      siteId = this.locationHierarchyContainer.site.site.id;
    }

    if (siteId && responsibleOrganizationId) {
      this.loadingFacilities = true;
      this.locationHierarchyService.facilityService.getFacilitiesBySiteAndOrg(siteId, responsibleOrganizationId, 'ALL', this.destroy$)
        .pipe(
          filter(facilities => facilities && facilities.length > 0),
          map(facilities => facilities.map(facility => this.locationHierarchyService.convertFacilityToFacilitySummary(facility))),
          finalize(() => {this.loadingFacilities = false; }),
        )
        .subscribe((facilities) => {
          let selectedIds: string[] = this.locationHierarchyForm.controls.facility.value.map(facility => facility.facilityRef.id);
          this.facilityOptions = this.mapFacilitySummaries(facilities.filter(facility => facility.isFacilityActive || selectedIds.includes(facility.id)));
          // this.facilityOptions = this.mapFacilitySummaries(facilities);
          this.facilityControl.enable();
        });
    }
  }

  public writeValue(locationHierarchyContainer: LocationHierarchyContainer): void {
    if (locationHierarchyContainer) {
      this.locationHierarchyContainer = locationHierarchyContainer;
      const responsibleOrganization: ResponsibleOrganizationContainer = locationHierarchyContainer.responsibleOrganization;

      // If locationHierarchy.responsibleOrganization exists, which means a patchValue or setValue was issued form a Parent component, populate organizations
      if (responsibleOrganization && responsibleOrganization.name && !this.disabled) {
        this.responsibleOrganizationChange(responsibleOrganization.organizationRef.id);
      }

      super.writeValue(locationHierarchyContainer);
    }
  }
  // Override base class method
  public onInstallationValueChange(installationContainer: InstallationContainer) {
    this.responsibleOrganizationList = [];
    this.clearControl(this.responsibleOrganizationControl);
    super.onInstallationValueChange(installationContainer);
  }

  public onSiteValueChange(siteContainer: SiteContainer) {
    // User selected "x" to clear values
    if (!siteContainer) {
      this.responsibleOrganizationList = [];
      this.clearControl(this.responsibleOrganizationControl);
      super.onSiteValueChange(siteContainer);
    } else {
         this.siteChange(siteContainer.site);
    }

    this.siteChangeEvent.emit({siteContainer: siteContainer, locationHierarchyForm: this.locationHierarchyForm});
  }

  public onResponsibleOrganizationValueChange(responsibleOrganizationContainer: ResponsibleOrganizationContainer) {
    this.responsibleOrganizationEvent.emit({responsibleOrganizationContainer: responsibleOrganizationContainer, locationHierarchyForm: this.locationHierarchyForm});
  }

  // Override base class method
  public siteChange(site: Site): void {
      this.responsibleOrganizationControl.enable();
      this.responsibleOrganizationControl.patchValue([]);
      this.responsibleOrganizationList = [...site.managedByNodeRef.map(org => ({
        name: mapOrgRefIdAndName(org),
        value: org.id,
        organizationRef: org
      }))];
  }

  public ngOnDestroy() {
    super.ngOnDestroy();
  }
}
