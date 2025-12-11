import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceComponent} from '../../../components/base-maintenance/base-maintenance.component';
import {MaintenanceTeam} from '@lc-maintenance-team-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {MaintenanceTeamApiService} from '../../services/maintenance-team-api.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {TechnicianRef, TechnicianTeamAssignment} from '@lc-maintenance-technician-models';
import {UtilService} from '../../../../../services/util.service';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {DmlesTrueFalsePipe} from '../../../../../pipes/dmles-true-false.pipe';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-maintenance-technician-assignments',
  templateUrl: './maintenance-technician-assignments.component.html'
})
export class MaintenanceTechnicianAssignmentsComponent extends BaseMaintenanceComponent<MaintenanceTeam> implements OnInit {
  @Input()
  public id: string;
  public displayedTechnicianAssignments: Array<TechnicianTeamAssignment> = [];
  public newTechnicianAssignment: TechnicianTeamAssignment;
  public isAllowedToEdit: boolean;
  public availableTechnicians: TechnicianRef[];
  public isLoadingAvailableTechnicians: boolean;
  public isLoading: boolean = false;

  public readonly TECHNICIAN_ASSIGNMENT = 'Technician Assignment';

  @ViewChild('technicianAssignmentForm')
  public technicianAssignmentForm: NgForm;
  @ViewChild(LcDataWrapperComponent)
  public technicianAssignmentsDataWrapper: LcDataWrapperComponent;

  public technicianAssignmentsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'technicianAssignmentsDataWrapper',
    title: 'Technicians',
    isInnerObject: true,
    dataFields: [
      {name: 'technicianRef.fullName', label: 'Name', sortable: true, filterable: true},
      {name: 'isLeadDisplay', label: 'Lead', sortable: true, filterable: true},
      {name: 'isPrimaryDisplay', label: 'Primary Assignment', sortable: true, filterable: true},
      {name: 'dateAssigned', label: 'Date Assigned', sortable: true, filterable: true}
    ],
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  private newHeaderButton: LcHeaderButton = {
    actionId: 'newTechnicianAssignment',
    text: 'New', icon: 'fa-plus',
    tooltipSettings: {
      text: 'New Technician Assignment',
      placement: 'right',
      ariaLabel: 'New Technician Assignment'
    },
    callback: () => this.onNew()
  };

  constructor(private maintenanceTeamApiService: MaintenanceTeamApiService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private dmlesTrueFalsePipe: DmlesTrueFalsePipe) {
    super();
  }

  public ngOnInit(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_TEAM_EDIT);
    if (this.isAllowedToEdit) {
      this.loadAvailableTechnicians();
    }
    this.populateDataWrapperHeaderButtons();
  }

  public loadTechnicianAssignments(): void {
    this.isLoading = true;
    this.maintenanceTeamApiService.getTechnicianTeamAssignments(this.id).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoading = false)
    ).subscribe(assignments => {
      this.technicianAssignmentsDataWrapper.populateDataList(this.mapExtraFields(assignments));
    });
  }

  private mapExtraFields(technicianAssignments: TechnicianTeamAssignment[]): TechnicianTeamAssignment[] {
    return technicianAssignments.map(technicianAssignment => {
      return {
        ...technicianAssignment,
        isLeadDisplay: this.dmlesTrueFalsePipe.transform(technicianAssignment.isTeamLead),
        isPrimaryDisplay: this.dmlesTrueFalsePipe.transform(technicianAssignment.isPrimaryAssignment)
      };
    });
  }

  private loadAvailableTechnicians(): void {
    this.isLoadingAvailableTechnicians = true;
    this.maintenanceTeamApiService.getAvailableTechniciansForAssignment(this.id).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoadingAvailableTechnicians = false)
    ).subscribe(availableTechnicians => {
      this.availableTechnicians = availableTechnicians;
      this.populateDataWrapperHeaderButtons();
    });
  }

  private populateDataWrapperHeaderButtons(): void {
    this.technicianAssignmentsDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToEdit) {
      this.newHeaderButton.isDisabled = this.isEditDisabled || this.utilService.isArrayNullOrEmpty(this.availableTechnicians);
      this.technicianAssignmentsDataWrapperSettings.headerButtons.push(this.newHeaderButton);
    }
  }

  public onDataDisplayUpdated(teamAssignments: TechnicianTeamAssignment[]): void {
    this.displayedTechnicianAssignments = teamAssignments || [];
  }

  public trackBy(index: number, assignment: TechnicianTeamAssignment): string {
    return assignment.id;
  }

  public onNew(): void {
    this.technicianAssignmentsDataWrapperSettings.headerButtons = [];
    this.newTechnicianAssignment = new TechnicianTeamAssignment();
    this.newTechnicianAssignment.isMarkedForEdit = true;
    this.newTechnicianAssignment.dateAssigned = new Date();
    this.onEdit();
  }

  public onCancelNew(): void {
    this.newTechnicianAssignment = null;
    this.cancelEdit();
  }

  private cancelEdit(): void {
    this.onCancelEdit();
    this.populateDataWrapperHeaderButtons();
  }

  public onSaveNew(): void {
    if (this.isFormValid()) {
      this.maintenanceTeamApiService.addTechnicianTeamAssignment(this.id, this.newTechnicianAssignment)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => this.updateOnSuccess(`New ${this.TECHNICIAN_ASSIGNMENT} added successfully`));
    }
  }

  private isFormValid(): boolean {
    const isFormValid: boolean = this.technicianAssignmentForm.valid;

    if (!isFormValid) {
      this.showInvalidFormMessage();
    }

    return isFormValid;
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.technicianAssignmentForm));
  }

  private updateOnSuccess(successMessage: string): void {
    this.notificationService.successMsg(successMessage);
    this.updateChange(true);
  }

  public onSaveEdit(technicianAssignment: TechnicianTeamAssignment): void {
    if (this.isFormValid()) {
      this.maintenanceTeamApiService.updateTechnicianTeamAssignment(this.id, technicianAssignment)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => this.updateOnSuccess(`${this.TECHNICIAN_ASSIGNMENT} was successfully updated`));
    }
  }

  public onCancelEditRow(): void {
    this.cancelEdit();
  }

  public onRemove(): void {
    this.onEdit();
  }

  public onCancelRemove(): void {
    this.cancelEdit();
  }

  public onConfirmRemove(technicianAssignment: TechnicianTeamAssignment): void {
    this.maintenanceTeamApiService.removeTechnicianTeamAssignment(this.id, technicianAssignment)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => this.updateOnSuccess(`${this.TECHNICIAN_ASSIGNMENT} was successfully deleted`));
  }

  public onViewTechnician(technicianAssignment: TechnicianTeamAssignment): void {
    const id = technicianAssignment.technicianRef.id;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MAINTENANCE_TECHNICIAN_DETAILS, {id});
  }
}
