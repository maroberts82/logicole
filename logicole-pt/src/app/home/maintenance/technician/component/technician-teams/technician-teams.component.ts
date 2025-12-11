import {Component, OnInit, ViewChild} from '@angular/core';
import {Technician, TechnicianTeamAssignment} from '@lc-maintenance-technician-models';
import {BaseTechnicianComponent} from '../base-technician/base-technician.component';
import {MaintenanceTeam} from '@lc-maintenance-team-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {DmlesTrueFalsePipe} from '../../../../../pipes/dmles-true-false.pipe';
import {catchError, finalize, takeUntil} from 'rxjs/operators';
import {TechnicianApiService} from '../../services/technician-api.service';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {of} from 'rxjs';

@Component({
  selector: 'lc-technician-teams',
  templateUrl: './technician-teams.component.html'
})
export class TechnicianTeamsComponent extends BaseTechnicianComponent<Technician> implements OnInit {

  public displayedTeamAssignments: TechnicianTeamAssignment[] = [];
  public isAllowedToEdit: boolean;
  public availableTeams: MaintenanceTeam[];
  public isLoadingAvailableTeams: boolean;
  public newTeamAssignment: TechnicianTeamAssignment;
  public isLoading: boolean = false;

  @ViewChild(NgForm)
  public teamAssignmentForm: NgForm;
  @ViewChild(LcDataWrapperComponent)
  public teamAssignmentsDataWrapper: LcDataWrapperComponent;
  public teamAssignmentsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'teamsDataWrapper',
    title: 'Teams',
    isInnerObject: true,
    sortSettings: {
      defaultSortField: 'maintenanceTeamRef.name',
      sortDirection: ''
    },
    dataFields: [
      {name: 'maintenanceTeamRef.name', label: 'Name', filterable: true, sortable: true},
      {name: 'isPrimaryTeamDisplay', label: 'Primary Assignment', filterable: true, sortable: true},
      {name: 'isLeadDisplay', label: 'Lead', filterable: true, sortable: true},
      {name: 'dateAssigned', label: 'Date Assigned', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  private newHeaderButton: LcHeaderButton = {
    actionId: 'newTeamAssignment',
    text: 'New', icon: 'fa-plus',
    tooltipSettings: {
      text: 'New Team Assignment',
      placement: 'right',
      ariaLabel: 'New Team Assignment'
    },
    callback: () => this.onNew()
  };

  constructor(private navigationService: StateNavigationService,
              private dmlesTrueFalsePipe: DmlesTrueFalsePipe,
              private technicianApiService: TechnicianApiService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
    super();
  }

  public ngOnInit(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_TECHNICIAN_EDIT);
    if (this.isAllowedToEdit) {
      this.loadAvailableTeams();
    }
    this.populateDataWrapperHeaderButtons();
  }

  private loadAvailableTeams(): void {
    this.isLoadingAvailableTeams = true;
    this.technicianApiService.getAvailableTeamsForAssignment(this.technician.id).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoadingAvailableTeams = false)
    ).subscribe(availableTeams => {
      this.availableTeams = availableTeams;
      this.populateDataWrapperHeaderButtons();
    });
  }

  private populateDataWrapperHeaderButtons(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_TECHNICIAN_EDIT);
    this.teamAssignmentsDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToEdit) {
      this.newHeaderButton.isDisabled = this.isEditDisabled || this.utilService.isArrayNullOrEmpty(this.availableTeams);
      this.teamAssignmentsDataWrapperSettings.headerButtons.push(this.newHeaderButton);
    }
  }

  public loadTeams(technician: Technician): void {
    this.isLoading = true;
    this.technicianApiService.getTechnicianTeamAssignments(technician.id).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoading = false)
    ).subscribe(assignments => {
      this.teamAssignmentsDataWrapper.populateDataList(this.mapExtraFields(assignments));
    });
  }

  private mapExtraFields(teamAssignments: TechnicianTeamAssignment[]): TechnicianTeamAssignment[] {
    return teamAssignments.map(teamAssignment => {
      return {
        ...teamAssignment,
        isPrimaryTeamDisplay: this.dmlesTrueFalsePipe.transform(teamAssignment.isPrimaryAssignment),
        isLeadDisplay: this.dmlesTrueFalsePipe.transform(teamAssignment.isTeamLead)
      };
    });
  }

  public trackBy(index: number, assignment: TechnicianTeamAssignment) {
    return assignment.id;
  }

  public onViewTeam(teamAssignment: TechnicianTeamAssignment): void {
    const id = teamAssignment.maintenanceTeamRef.id;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MAINTENANCE_TEAM_DETAILS, {id});
  }

  public onNew(): void {
    this.teamAssignmentsDataWrapperSettings.headerButtons = [];
    this.newTeamAssignment = new TechnicianTeamAssignment();
    this.newTeamAssignment.isMarkedForEdit = true;
    this.newTeamAssignment.isTeamLead = false;
    this.newTeamAssignment.isPrimaryAssignment = false;
    this.newTeamAssignment.dateAssigned = new Date();
    this.onEdit();
  }

  public onCancelNew(): void {
    this.newTeamAssignment = null;
    this.cancelEdit();
  }

  private cancelEdit(): void {
    this.onCancelEdit();
    this.populateDataWrapperHeaderButtons();
  }

  public onSaveNew(): void {
    if (this.isFormValid()) {
      this.technicianApiService.addTechnicianTeamAssignment(this.technician.id, this.newTeamAssignment)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => this.updateOnSuccess(`New Team Assignment added successfully`));
    }
  }

  private isFormValid(): boolean {
    const isFormValid: boolean = this.teamAssignmentForm.valid;

    if (!isFormValid) {
      this.showInvalidFormMessage();
    }

    return isFormValid;
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.teamAssignmentForm));
  }

  private updateOnSuccess(successMessage: string): void {
    this.notificationService.successMsg(successMessage);
    this.updateChange(true);
  }

  public onSave(teamAssignment: TechnicianTeamAssignment): void {
    if (this.isFormValid()) {
      this.technicianApiService.updateTechnicianTeamAssignment(this.technician.id, teamAssignment)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => this.updateOnSuccess(`Team Assignment was successfully updated`));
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

  public onConfirmRemove(teamAssignment: TechnicianTeamAssignment): void {
    this.technicianApiService.removeTechnicianTeamAssignment(this.technician.id, teamAssignment)
      .pipe(
        takeUntil(this.destroy$),
        catchError(() => {
          teamAssignment.isMarkedForDelete = false;
          return of(null);
        })
      )
      .subscribe(() => this.updateOnSuccess(`Team Assignment was successfully deleted`));
  }
}
