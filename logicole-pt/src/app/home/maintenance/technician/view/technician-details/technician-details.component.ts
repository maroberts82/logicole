import {ChangeDetectorRef, Component, OnInit, ViewChild} from '@angular/core';
import {BaseTechnicianComponent} from '../../component/base-technician/base-technician.component';
import {JobClassRef, Technician, TechnicianNode} from '@lc-maintenance-technician-models';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {TechnicianApiService} from '../../services/technician-api.service';
import {Observable, of} from 'rxjs';
import {Transition} from '@uirouter/core';
import {catchError, finalize, map, takeUntil, tap} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {UserProfileRef} from '../../../../../models/user-profile-ref.model';

class JobClassRefOption extends JobClassRef {
  public displayText: string;

  constructor(jobClassRef: JobClassRef) {
    super(jobClassRef);
    this.displayText = `${jobClassRef.code} - ${jobClassRef.description}`;
  }
}

@Component({
  selector: 'lc-technician-details',
  templateUrl: './technician-details.component.html'
})
export class TechnicianDetailsComponent extends BaseTechnicianComponent<Technician> implements OnInit {
  public readonly MAINTENANCE_TECHNICIAN_EDIT: string = ElementConstants.MAINTENANCE_TECHNICIAN_EDIT;

  public readonly pageTitle: string = 'Technician Details';
  public technician$: Observable<Technician>;
  public defaultProfile: UserProfileRef;
  public primaryNode: TechnicianNode;

  public jobClassOptions$: Observable<JobClassRefOption[]>;
  public isJobClassOptionsLoading: boolean = false;

  public employeeTypeOptions$: Observable<string[]>;
  public isEmployeeTypeOptionsLoading: boolean = false;

  public maxArrivalDate: Date = new Date();
  public maxDepartureDate: Date = new Date();

  @ViewChild('technicianForm')
  public technicianForm: NgForm;
  public editTechnician: Technician;
  public isSaving: boolean = false;
  public isAllowedToEdit: boolean;

  constructor(private changeDetectorRef: ChangeDetectorRef,
              private technicianApiService: TechnicianApiService,
              private transition: Transition,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
    super();
  }

  public ngOnInit(): void {
    if (this.transition.params() && this.transition.params().id) {
      this.loadTechnician(this.transition.params().id);
    }
  }

  public onEditTechnician(technician: Technician): void {
    this.editTechnician = this.utilService.deepCopy(technician);
    this.editTechnician.jobClassRef = new JobClassRefOption(technician.jobClassRef);
    this.populateDropdownLists();
    this.onEdit();
  }

  public onCancelEditTechnician(): void {
    this.editTechnician = null;
    super.onCancelEdit();
  }

  private populateDropdownLists(): void {
    this.loadJobClassOptions();
    this.loadEmployeeTypeOptions();
  }

  private loadJobClassOptions(): void {
    this.isJobClassOptionsLoading = true;
    this.jobClassOptions$ = this.technicianApiService.getJobClassRefs()
      .pipe(
        map(jobClassRefs => jobClassRefs.map(jobClassRef => new JobClassRefOption(jobClassRef))),
        finalize(() => this.isJobClassOptionsLoading = false)
      );
  }

  private loadEmployeeTypeOptions(): void {
    this.isEmployeeTypeOptionsLoading = true;
    this.employeeTypeOptions$ = this.technicianApiService.getEmployeeTypes()
      .pipe(finalize(() => this.isEmployeeTypeOptionsLoading = false)
      );
  }

  public loadTechnician(id: string): void {
    this.technician$ = this.technicianApiService.findById(id)
      .pipe(
        takeUntil(this.destroy$),
        catchError(error => this.processLoadError(error)),
        tap(technician => this.loadTechnicianUserProfile(technician)));
  }

  private processLoadError(error: any): Observable<any> {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.MAINTENANCE_TECHNICIANS);
    return of(null);
  }

  private loadTechnicianUserProfile(technician: Technician): void {
    this.setPrimaryNode(technician);
    this.setDefaultProfile(technician);
  }

  private setPrimaryNode(technician: Technician): void {
    if (technician && technician.technicianNodes && technician.technicianNodes.length > 0) {
      this.primaryNode = technician.technicianNodes.find(technicianNode => technicianNode.isPrimary);
    }
  }

  private setDefaultProfile(technician: Technician): void {
    if (technician && technician.userProfileRefs && technician.userProfileRefs.length > 0) {
      this.defaultProfile = technician.userProfileRefs[0];
    }
  }

  public onBack(): void {
    this.navigationService.back();
  }

  public updateTechnician(): void {
    this.isSaving = true;
    this.technicianApiService.updateTechnician(this.editTechnician).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isSaving = false)
    ).subscribe(technician => {
      this.technician$ = of(technician);
      this.updateEdit(false);
      this.setPrimaryNode(technician);
      this.notificationService.successMsg('Technician successfully saved');
    });
  }

  public onSaveTechnician(): void {
    if (this.technicianForm.valid) {
      this.updateTechnician();
    } else {
      this.showInvalidFormMessage();
    }
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.technicianForm));
  }

  public onStatusChange(): void {
    // Needed to prevent ExpressionChangedAfterItHasBeenCheckedError
    this.changeDetectorRef.detectChanges();
  }
}
