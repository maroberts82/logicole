import {AfterViewInit, ChangeDetectorRef, Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Requirement} from '../../models/requirement.model';
import {FacilityContainer, LocationHierarchyContainer, SiteContainer} from '../../../models/location-hierarchy.container';
import {AbstractControl, FormControl, FormGroup, NgForm, Validators} from '@angular/forms';
import {FacilityTypeRef} from '../../../models/facility-type-ref.model';
import {FacilitySummary} from '../../../models/facility-summary.model';
import {Observable, Subject} from 'rxjs';
import {debounceTime, distinctUntilChanged, map, shareReplay, take, takeUntil, tap} from 'rxjs/operators';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {ButtonTypeEnum, LcMessageBox2Component} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {UtilService} from '../../../../../services/util.service';
import {Site} from '../../../models/site.model';
import {mapOrgRefIdAndName} from '../../../common/real-property-utils';

@Component({
  selector: 'lc-requirements-header',
  templateUrl: './requirements-header.component.html'
})
export class RequirementsHeaderComponent implements AfterViewInit, OnInit, OnDestroy {
  private facilityTypeRefs$: Observable<FacilityTypeRef[]>;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('requirementHeaderForm') public requirementHeaderForm: NgForm;
  @ViewChild('messageBox') public messageBox: LcMessageBox2Component;
  public messageConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'medium',
    allowBackdropClickToClose: false,
    allowEscapeToClose: false
  };
  @Input() public requirement: Requirement;
  @Input() public isPackage: boolean = false;
  @Input() public isEditingHeader: boolean = false;
  @Input() public facilitySummary: FacilitySummary;
  @Input() public locationHierarchyContainer?: LocationHierarchyContainer;
  @Input() public allowEdit: boolean = false;
  @Input() public isNew: boolean = false;

  public facilityTypeRefs: Array<FacilityTypeRef> = [];
  public loadingFacilityTypes: boolean = false;
  public isFacilityRequired: boolean = true;
  public isInterimFacilityRequired: boolean = false;
  public isInterimFacilityReadOnly: boolean = true;
  public isFacilityTypeRequired: boolean = false;
  private facilityControl: AbstractControl;
  public changeFacilityMessageBoxShown = false;
  public site: Site;
  private locationHierarchyContainerOriginal: LocationHierarchyContainer;
  private interimFacilityNumberOriginal: string = '';


  constructor(private realPropertyLookupService: RealPropertyLookupService,
              private utilService: UtilService,
              private changeDetectorRef: ChangeDetectorRef) { }

  public ngOnInit() {
    this.getFacilityTypes()
      .subscribe(facilityTypeRefs => {
        this.facilityTypeRefs = facilityTypeRefs;
        this.loadingFacilityTypes = false;
      });

    if (this.locationHierarchyContainer) {
      this.locationHierarchyContainerOriginal = {...this.locationHierarchyContainer};
    }
    this.interimFacilityNumberOriginal = this.requirement.interimFacilityNumber;

    if (this.isNew && this.utilService.isNullOrEmpty(this.requirement.facilityRef) && !this.utilService.isNullOrEmpty(this.requirement.interimFacilityNumber)) {
      this.isInterimFacilityReadOnly = false;
    }

    if (this.requirement.interimFacilityNumber && this.locationHierarchyContainer) {
      this.locationHierarchyContainer = {...this.locationHierarchyContainer, facility: null};
      this.site = this.locationHierarchyContainer.site.site;
      if (this.site.managedByNodeRef) {
        this.site.managedByNodeRef.forEach((managedByNodeRef => managedByNodeRef.orgIdAndName = mapOrgRefIdAndName(managedByNodeRef)));
      }
      this.requirement.managedByNodeRef.orgIdAndName = mapOrgRefIdAndName(this.requirement.managedByNodeRef);
      this.isFacilityRequired = false;
    }
  }

  public ngAfterViewInit(): void {
    // Look for interimFacilityNumber field changes, if null or empty, facility is required else interimFacilityNumber, responsibleOrganization and interimFacilityType is required.
    this.requirementHeaderForm.valueChanges
      .pipe(
        map(value => value.interimFacilityNumber),
        debounceTime(200),  // Wait .2 seconds, before continuing
        distinctUntilChanged(),
        takeUntil(this.destroy$)
      )
      .subscribe(value => {
        if (value) {
          this.isFacilityRequired = false;
          this.isFacilityTypeRequired = true;
          this.isInterimFacilityRequired = true;
          if (this.facilityControl) {
            this.facilityControl.patchValue([]);
            this.facilityControl.clearValidators();
            this.facilityControl.updateValueAndValidity();
          }
        } else {
          this.isFacilityRequired = true;
          this.isFacilityTypeRequired = false;
          this.isInterimFacilityRequired = false;

          if (this.facilityControl) {
            this.facilityControl.setValidators(Validators.required);
            this.facilityControl.updateValueAndValidity();
          }
          // This is needed to prevent ExpressionChangedAfterItHasBeenCheckedError
          this.changeDetectorRef.detectChanges();
        }
      });
  }

  public onSiteChange({siteContainer, locationHierarchyForm}: {siteContainer: SiteContainer, locationHierarchyForm: FormGroup}) {
    this.isInterimFacilityReadOnly = false;
    this.facilityControl = locationHierarchyForm.get('facility');
    if (siteContainer && siteContainer.site) {
      this.site = siteContainer.site;
    } else {
      this.facilitySummary = null;
    }
  }

  public onFacilityChange({facilityContainer, facilityControl}: {facilityContainer: FacilityContainer, facilityControl: FormControl}) {
    if (facilityContainer && facilityContainer.facilitySummary) {
      this.isFacilityRequired = true;
      this.isFacilityTypeRequired = false;
      this.isInterimFacilityRequired = false;
      this.isInterimFacilityReadOnly = true;

      this.interimFacilityNumberOriginal = this.requirement.interimFacilityNumber;
      this.requirementHeaderForm.controls['interimFacilityNumber'].patchValue(null);
      this.facilitySummary = facilityContainer.facilitySummary;
      this.facilitySummary.managedByNodeRef.orgIdAndName = null;
      this.requirement.facilityRef = facilityContainer.facilityRef;

      // Add facilityTypeRef to requirement if it does not exist
      if (!this.requirement.facilityTypeRef) {
        this.getFacilityTypes()
          .subscribe(facilityTypeRefs => {
            this.requirement.facilityTypeRef = facilityTypeRefs.find(facilityTypeRef => facilityTypeRef.name === facilityContainer.facilitySummary.facilityType);
          });
      }
      facilityControl.setValidators(Validators.required);
      facilityControl.updateValueAndValidity();


    } else {
        this.isFacilityRequired = false;
        this.isFacilityTypeRequired = true;
        this.isInterimFacilityReadOnly = false;
        this.isInterimFacilityRequired = true;

        facilityControl.clearValidators();
        facilityControl.updateValueAndValidity();
        this.facilitySummary = null;

        const facilityTypeFormControl = this.requirementHeaderForm.controls['facilityType'];
        if (facilityTypeFormControl) {
          facilityTypeFormControl.setValue(null);
        }

        const responsibleOrganization = this.requirementHeaderForm.controls['responsibleOrganization'];
        if (responsibleOrganization) {
          responsibleOrganization.patchValue(null);
        }
        this.site = this.locationHierarchyContainer.site.site;
        if (this.site.managedByNodeRef) {
          this.site.managedByNodeRef.forEach((managedByNodeRef => managedByNodeRef.orgIdAndName = mapOrgRefIdAndName(managedByNodeRef)));
      }

    }
    // Turn off the confirmation pop-up after user acknowledgement; we don't want to spam the
    // user with the same message over and over again. And then proceed with changes.
    if (!this.isNew && !this.changeFacilityMessageBoxShown) {
      this.messageBox.showDialog();
      this.changeFacilityMessageBoxShown = true;
    }
  }

  public getFacilityTypes(): Observable<FacilityTypeRef[]> {
    if (this.facilityTypeRefs$) {
      return this.facilityTypeRefs$;
    } else {
      this.loadingFacilityTypes = true;
      return this.facilityTypeRefs$ = this.realPropertyLookupService.getFacilityTypeRefs()
        .pipe(
          tap(_ => this.loadingFacilityTypes = false),
          // Only get facilityTypes once
          shareReplay(1),
          take(1),
        );
    }
  }

  public onLocationHierarchyWriteEvent(locationHierarchyForm: FormGroup) {
    if (this.isEditingHeader) {
      if (!this.locationHierarchyContainer.facility) {
        this.isFacilityRequired = false;
        this.isFacilityTypeRequired = true;
        this.isInterimFacilityRequired = true;
        this.isInterimFacilityReadOnly = false;
      } else {  // Disable write access to Interim Facility, since it already has a Facility
        this.isFacilityRequired = true;
        this.isFacilityTypeRequired = false;
        this.isInterimFacilityRequired = false;
        this.isInterimFacilityReadOnly = true;
      }
    }
  }

  public onClearAssetsEvent(clearAssets: boolean) {
    this.requirement.clearAssets = clearAssets;
  }

  public confirmLocationChange($event: ButtonTypeEnum) {
    if ($event === ButtonTypeEnum.No) {
      this.locationHierarchyContainer = {...this.locationHierarchyContainerOriginal};
      this.requirementHeaderForm.controls['interimFacilityNumber'].patchValue(this.interimFacilityNumberOriginal);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
