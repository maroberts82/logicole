import {
  Component,
  EventEmitter,
  forwardRef,
  Injector,
  Input,
  OnDestroy,
  OnInit,
  Output
} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormBuilder, FormControl, FormGroup, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {FacilitySummary} from '../../models/facility-summary.model';
import {filter, takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LocationHierarchyService} from '../../services/location-hierarchy.service';
import {Facility} from '../../models/facility.model';
import {
  FacilityContainer,
  InstallationContainer,
  LocationHierarchyContainer,
  SiteContainer
} from '../../models/location-hierarchy.container';
import {UtilService} from '../../../../services/util.service';
import {Installation} from '../../models/installation.model';
import {Site} from '../../models/site.model';
import {get as _get} from 'lodash';
import {RouteConstants} from '../../../../constants';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {mapOrgRefIdAndName} from '../../common/real-property-utils';

@Component({
  selector: 'lc-location-hierachy',
  templateUrl: './lc-location-hierachy.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcLocationHierachyComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcLocationHierachyComponent),
      multi: true
    }
  ],
  styleUrls: ['./lc-location-hierachy.component.scss']
})
export class LcLocationHierachyComponent implements OnInit, OnDestroy, ControlValueAccessor {
  @Input() public installationId: string;
  @Input() public siteId: string;
  @Input() public facilityId: string;

  @Input() public disableInstallation: boolean;
  @Input() public disableSite: boolean;
  @Input() public disableFacility: boolean;
  @Input() public readOnlyInstallation: boolean;
  @Input() public readOnlySite: boolean;
  @Input() public readOnlyFacility: boolean;
  @Input() public isFacilityRequired: boolean = true;
  @Input() public multipleSiteSelection: boolean;
  @Input() public multipleFacilitySelection: boolean;
  @Input() public closeOnSelectSite: boolean;
  @Input() public closeOnSelectFacility: boolean;
  @Input() public defaultSingleSiteId: string = null;
  @Input() public defaultFacilityId: string = null;
  @Input() public facilityWidth: string = 'col-4';
  @Input() public showOnlyActiveRecords: boolean = false;
  @Input() public showHierarchyLinks: boolean = false;
  @Output() public installationChangeEvent = new EventEmitter<any>();
  @Output() public siteChangeEvent = new EventEmitter<any>();
  @Output() public facilityChangeEvent = new EventEmitter<any>();
  @Output() public locationHierarchyWriteEvent = new EventEmitter<FormGroup>();
  @Output() public clearAssetsEvent = new EventEmitter<boolean>();
  @Output() public facilityLinkClicked = new EventEmitter<boolean>();

  public destroy$: Subject<boolean> = new Subject<boolean>();

  private installationControl: FormControl;
  public siteControl: FormControl;
  public facilityControl: FormControl;
  public isFacilityAnArray: boolean = false;
  public loadingInstallations: boolean = false;
  public loadingSites: boolean = false;
  public loadingFacilities: boolean = false;

  public locationHierarchyForm: FormGroup;
  public installationList: Array<InstallationContainer> = [];
  public siteList: Array<SiteContainer> = [];
  public facilityOptions: Array<FacilityContainer> = [];
  public locationHierarchyContainer: LocationHierarchyContainer;

  public disabled: boolean = false;
  public onTouched: any = () => {};
  public onChange: any = () => {};

  constructor(public locationHierarchyService: LocationHierarchyService,
              public formBuilder: FormBuilder,
              public utilService: UtilService,
              public injector: Injector,
              public navigationService: StateNavigationService) { }

  public ngOnInit() {
    this.createForm();
    this.loadInstallations();
  }

  private createForm() {
    this.installationControl = new FormControl({value: [], disabled: this.disableInstallation});
    this.siteControl = new FormControl({value: [], disabled: this.disableSite});
    this.facilityControl = new FormControl({value: [], disabled: this.disableFacility});

    this.locationHierarchyForm = this.formBuilder.group({
      installation: this.installationControl,
      site: this.siteControl,
      facility: this.facilityControl,
    }, [Validators.required]);
  }

  private loadInstallations(): void {
    this.loadingInstallations = true;
    this.locationHierarchyService.getInstallations()
      .pipe(
        takeUntil(this.destroy$)
      )
      .subscribe(installations => {
        this.installationList = installations;
        this.loadingInstallations = false;
      });
  }

  private installationChange(installation: Installation): void {
    if (this.defaultSingleSiteId) {
      this.locationHierarchyService.getSite(this.defaultSingleSiteId, this.destroy$)
        .pipe(
          filter(sites => sites && sites.length > 0),
          tap(sites => this.loadingSites = true),
        )
        .subscribe(sites => {
          this.applySites(sites);
        });
    } else {
      this.locationHierarchyService.getSites(installation.id, this.destroy$)
        .pipe(
          filter(sites => sites && sites.length > 0),
          tap(_ => this.loadingSites = true),
        )
        .subscribe(sites => {
          this.applySites(sites);
        });
    }
  }

  private applySites(sites: SiteContainer[]): void {
    this.siteList = sites;
    this.siteControl.enable();
    this.loadingSites = false;
  }

  public siteChange(site: Site): void {
    this.locationHierarchyService.getFacilitySummaries(site.id, this.destroy$)
      .pipe(
        filter(facilities => facilities && facilities.length > 0),
        tap(_ => this.loadingFacilities = true),
      )
      .subscribe((facilities) => {
        this.facilityOptions = this.mapFacilitySummaries(facilities);
        if (this.defaultFacilityId) {
          this.mapDefaultFacility();
        }
        this.facilityControl.enable();
        this.loadingFacilities = false;
      });
  }

  public mapFacilitySummaries(facilities: FacilitySummary[]): FacilityContainer[] {
    return facilities
      // sort name by alphabetical order
      .sort((a, b) => (a.name > b.name) ? 1 : -1)
      .map((facilitySummary => {
        const facilityName = this.getFacilityName(facilitySummary);
        return {
          name: facilityName,
          value: facilitySummary.id,
          facilityRef: {
            id: facilitySummary.id,
            facilityNumber: facilitySummary.facilityNumber,
            name: facilitySummary.name,
          },
          facilitySummary: facilitySummary,
        } as FacilityContainer;
      }));
  }

  private mapDefaultFacility() {
    if (this.facilityOptions) {
      for (let i = 0; i < this.facilityOptions.length; i++) {
        if (this.facilityOptions[i].facilityRef.id === this.defaultFacilityId) {
          this.facilityControl.patchValue(this.facilityOptions[i]);
          break;
        }
      }
    }
  }

  private getFacilityName(facility: Facility | FacilitySummary): string {
    return facility ? `${facility.facilityNumber} - ${facility.name}` : '';
  }

  public onInstallationValueChange(installationContainer: InstallationContainer) {
    this.siteList = [];
    this.clearControl(this.siteControl);
    this.facilityOptions = [];
    this.clearControl(this.facilityControl);
    if (installationContainer) {
      this.installationChange(installationContainer.installation);
    }

    this.installationChangeEvent.emit({installationContainer: installationContainer, locationHierarchyForm: this.locationHierarchyForm});
  }

  public onSiteValueChange(siteContainer: SiteContainer) {
    this.facilityOptions = [];
    this.clearControl(this.facilityControl);
    if (siteContainer) {
      this.siteChange(siteContainer.site);
    }

    this.siteChangeEvent.emit({siteContainer: siteContainer, locationHierarchyForm: this.locationHierarchyForm});
  }

  public onFacilityValueChange(facilityContainer: FacilityContainer) {
    const managedByNodeRef = (facilityContainer && facilityContainer.facilitySummary && facilityContainer.facilitySummary.managedByNodeRef)
      ? facilityContainer.facilitySummary.managedByNodeRef
      : null;

    if (managedByNodeRef) {
      facilityContainer.facilitySummary.managedByNodeRef.orgIdAndName = mapOrgRefIdAndName(managedByNodeRef);
    }
    this.facilityChangeEvent.emit({facilityContainer: facilityContainer, facilityControl: this.facilityControl});
  }

  public clearControl(formControl: FormControl, shouldPatchValue: boolean = true) {
    if (shouldPatchValue) {
      formControl.patchValue([]);
    }
    formControl.updateValueAndValidity();
  }

  public registerOnChange(fn: any): void {
    this.locationHierarchyForm.valueChanges.subscribe(fn);
  }

  public registerOnTouched(fn: any): void {
    this.onTouched = fn;
  }

  public writeValue(locationHierarchyContainer: LocationHierarchyContainer): void {
    this.setFormState(locationHierarchyContainer);
  }

  public setFormState(locationHierarchyContainer: LocationHierarchyContainer): void {
    if (locationHierarchyContainer) {
      this.locationHierarchyContainer = locationHierarchyContainer;
      const installation: InstallationContainer = locationHierarchyContainer.installation;
      const site: SiteContainer = locationHierarchyContainer.site;
      const facility = locationHierarchyContainer.facility;

      if (facility) {
        this.isFacilityAnArray = (facility instanceof Array);
      }

      // If locationHierarchy.installation exists, which means a patchValue or setValue was issued form a Parent component, populate sites
      if (installation && installation.name && !this.disabled) {
        this.installationChange(installation.installation);
      }

      // If locationHierarchy.site exists, which means a patchValue or setValue was issued form a Parent component, populate facilities
      if (site && site.name && !this.disabled) {
        this.siteChange(site.site);
      }

      this.locationHierarchyForm.setValue(locationHierarchyContainer, { emitEvent: false });
      this.locationHierarchyWriteEvent.emit(this.locationHierarchyForm);
    }
  }

  public setDisabledState(isDisabled: boolean): void {
    this.disabled = isDisabled;
    isDisabled ? this.locationHierarchyForm.disable() : this.locationHierarchyForm.enable();
  }

  public validate(ctrl: AbstractControl): ValidationErrors | null {
    const hasErrorsRequired = _get(ctrl, 'errors.required', false);
    if (this.locationHierarchyForm.valid && !hasErrorsRequired) {
      return null;
    } else {
      const errorMessage = this.utilService.getFormGroupValidationError(this.locationHierarchyForm);
      if (errorMessage) {
        return { requiredFieldError: {errorMsg: errorMessage } };
      } else {
        return { requiredFieldError: {errorMsg: 'Location hierarchy fields are required.' } };
      }
    }
  }

  public getFormGroup(): FormGroup {
    return this.locationHierarchyForm;
  }

  public goToInstallationDetails() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATION_MANAGEMENT);
  }

  public goToSiteDetails() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITE_MANAGEMENT);
  }

  public goToFacilityDetails() {
    this.facilityLinkClicked.next(true);
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_VIEW); // Facility Details page
  }

  public ngOnDestroy() {
    // TODO:  Temporary fix, when using setValue or patchValue from Parent, writeValue() gets called multiple times
    // Angular PR: https://github.com/angular/angular/pull/29335.
    // StackOverflow:  https://stackoverflow.com/questions/53033373/controlvalueaccessor-writevalue-called-multiple-times-when-using-formcontrol-s
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl && ngControl.valueAccessor) {
      ngControl.reset();
      ngControl.valueAccessor.writeValue = () => {};
    }
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
