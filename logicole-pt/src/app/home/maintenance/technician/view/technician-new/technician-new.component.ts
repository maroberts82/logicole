import {Component, OnInit, ViewChild} from '@angular/core';
import {Observable} from 'rxjs';
import {JobClassRef, Technician, TechnicianNode} from '@lc-maintenance-technician-models';
import {NgForm} from '@angular/forms';
import {BaseTechnicianComponent} from '../../component/base-technician/base-technician.component';
import {TechnicianApiService} from '../../services/technician-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {RouteConstants} from '@lc-constants/*';
import {UserProfile} from '@lc-app-models';
import {UserProfileRef} from '../../../../../models/user-profile-ref.model';

class JobClassRefOption extends JobClassRef {
  public displayText: string;

  constructor(jobClassRef: JobClassRef) {
    super(jobClassRef);
    this.displayText = `${jobClassRef.code} - ${jobClassRef.description}`;
  }
}

class UserProfileRefOption extends UserProfileRef {
  public displayText: string;

  constructor(userProfile: UserProfile) {
    super(userProfile);
    this.displayText = `${userProfile.lastName}, ${userProfile.firstName} - ${userProfile.email}`;
  }
}

@Component({
  selector: 'lc-technician-new',
  templateUrl: './technician-new.component.html'
})
export class TechnicianNewComponent extends BaseTechnicianComponent<Technician> implements OnInit {
  public pageTitle: string = 'New Technician';

  public potentialTechnicians$: Observable<UserProfileRefOption[]>;
  public isPotentialTechniciansLoading: boolean = false;

  public jobClassOptions$: Observable<JobClassRefOption[]>;
  public isJobClassOptionsLoading: boolean = false;

  public employeeTypeOptions$: Observable<string[]>;
  public isEmployeeTypeOptionsLoading: boolean = false;

  public maxArrivalDate: Date = new Date();
  public arrivalDate: Date;

  public isSaving: boolean = false;

  @ViewChild('newTechnicianForm')
  public newTechnicianForm: NgForm;

  constructor(private technicianApiService: TechnicianApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
    super();
  }

  public ngOnInit(): void {
    this.loadPotentialTechnicians();
    this.loadJobClassOptions();
    this.loadEmployeeTypeOptions();
    this.initTechnician();
  }

  private initTechnician(): void {
    this.technician = new Technician({
      technicianNodes: [
        new TechnicianNode({
          isPrimary: true
        } as TechnicianNode)
      ],
      userProfileRefs: [
        new UserProfileRef()
      ]
    } as Technician);
  }

  private loadPotentialTechnicians(): void {
    this.isPotentialTechniciansLoading = true;
    this.potentialTechnicians$ = this.technicianApiService.getPotentialTechnicianUserProfiles()
      .pipe(
        map(userProfiles => userProfiles.map(userProfile => new UserProfileRefOption(userProfile))),
        finalize(() => this.isPotentialTechniciansLoading = false)
      );
  }

  public loadJobClassOptions(): void {
    this.isJobClassOptionsLoading = true;
    this.jobClassOptions$ = this.technicianApiService.getJobClassRefs()
      .pipe(
        map(jobClassRefs => jobClassRefs.map(jobClassRef => new JobClassRefOption(jobClassRef))),
        finalize(() => this.isJobClassOptionsLoading = false)
      );
  }

  public loadEmployeeTypeOptions(): void {
    this.isEmployeeTypeOptionsLoading = true;
    this.employeeTypeOptions$ = this.technicianApiService.getEmployeeTypes()
      .pipe(finalize(() => this.isEmployeeTypeOptionsLoading = false)
      );
  }

  public onCancel(): void {
    this.navigationService.back();
  }

  public onSave(): void {
    if (this.newTechnicianForm.valid) {
      this.technicianApiService.createTechnician(this.technician).pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isSaving = false)
      ).subscribe( savedTechnician => {
        const id = savedTechnician.id;
        this.notificationService.successMsg('Technician created successfully');
        this.navigationService.navigateToStateWithDataAndOptions(RouteConstants.MAINTENANCE_TECHNICIAN_DETAILS, {id}, {location: 'replace'});
      });
    } else {
      this.showInvalidFormMessage();
    }
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newTechnicianForm));
  }

}
