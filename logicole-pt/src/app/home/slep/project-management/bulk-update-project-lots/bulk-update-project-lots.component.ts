import {Component, OnDestroy, OnInit} from '@angular/core';
import {ProjectManagementStateService} from '../services/project-management-state.service';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {SlepProject} from '../../models/slep-project';
import {Transition} from '@uirouter/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ProjectManagementApiService} from '../services/project-management-api.service';
import {DatePipe} from '@angular/common';
import {SlepLot} from '../../models/slep-lot';

@Component({
  selector: 'lc-bulk-update-project-lots',
  templateUrl: './bulk-update-project-lots.component.html'
})
export class BulkUpdateProjectLotsComponent implements OnInit, OnDestroy {

  private transitionParams: any;

  public slepProject: SlepProject;

  public selectedLotStatus: string = '';
  public newExpirationDate: string = '';
  public selectedFdaDecision: string = '';
  public fdaDecisionDate: string = '';

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
              private notificationService: NotificationService,
              public projectManagementStateService: ProjectManagementStateService,
              private projectManagementApiService: ProjectManagementApiService,
              private transition: Transition,
              private datePipe: DatePipe) { }

  public ngOnInit(): void {
    this.transitionParams = this.transition.params();
    this.slepProject = this.transitionParams.slepProject;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onSave(): void {

    let first: boolean = true;

    let invalidLots: string = '';

    let origFdaStatus: string = '';
    let origNewExpDate: string = '';
    let origFdaDecision: string = '';
    let origFdaDecisionDate: string = '';

    if (this.isBulkUpdateValid()) {

      for (let i = 0; i < this.projectManagementStateService.allLotsToEdit.length; i++) {

        if (this.projectManagementStateService.allLotsToEdit[i].selected) {

          // save the original lot values
          origFdaStatus = this.projectManagementStateService.allLotsToEdit[i].fdaStatus;
          origNewExpDate = this.projectManagementStateService.allLotsToEdit[i].newExpDate;
          origFdaDecision = this.projectManagementStateService.allLotsToEdit[i].fdaDecision;
          origFdaDecisionDate = this.projectManagementStateService.allLotsToEdit[i].fdaDecisionDate;

          // set the bulk update values on the lot object
          this.projectManagementStateService.allLotsToEdit[i].fdaStatus = this.selectedLotStatus;
          this.projectManagementStateService.allLotsToEdit[i].fdaDecision = this.selectedFdaDecision;
          const newExpDate: string = this.datePipe.transform(this.newExpirationDate, 'MM/dd/yyyy');
          if (newExpDate && newExpDate.length > 0) {
            this.projectManagementStateService.allLotsToEdit[i].newExpDate = newExpDate;
          }
          const fdaDecisionDate: string = this.datePipe.transform(this.fdaDecisionDate, 'MM/dd/yyyy');
          if (fdaDecisionDate && fdaDecisionDate.length > 0) {
            this.projectManagementStateService.allLotsToEdit[i].fdaDecisionDate = fdaDecisionDate;
          }

          // if the lot is not valid
          if (!this.projectManagementStateService.isLotValid(this.projectManagementStateService.allLotsToEdit[i], false, true)) {

            // set back to the original values
            this.projectManagementStateService.allLotsToEdit[i].fdaStatus = origFdaStatus;
            this.projectManagementStateService.allLotsToEdit[i].newExpDate = origNewExpDate;
            this.projectManagementStateService.allLotsToEdit[i].fdaDecision = origFdaDecision;
            this.projectManagementStateService.allLotsToEdit[i].fdaDecisionDate = origFdaDecisionDate;

            if (first) {
              invalidLots = this.projectManagementStateService.allLotsToEdit[i].lotNum;
              first = false;
            } else {
              invalidLots += ', ' + this.projectManagementStateService.allLotsToEdit[i].lotNum ;
            }
          }
        }
      }

      const data = this.projectManagementApiService.unflattenProjectDetailsData(this.slepProject, this.projectManagementStateService.allLotsToEdit);

      this.projectManagementApiService.editProject(data)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          if (invalidLots.length > 0) {
            this.notificationService.successMsg('Bulk update was successful, however, the following lots were not updated due to data validation errors: ' + invalidLots);
          } else {
            this.notificationService.successMsg('Bulk update was successful.');
          }
          this.goToEditProject();
        }, () => {
          this.notificationService.errorMsg('Error performing the bulk update.');
        });
    }
  }

  public isBulkUpdateValid(): boolean {

    const slepLot: SlepLot = new SlepLot();
    slepLot.fdaStatus = this.selectedLotStatus;
    slepLot.fdaDecision = this.selectedFdaDecision;

    const newExpDate: string = this.datePipe.transform(this.newExpirationDate, 'MM/dd/yyyy');
    if (newExpDate && newExpDate.length > 0) {
      slepLot.newExpDate = newExpDate;
    }
    const fdaDecisionDate: string = this.datePipe.transform(this.fdaDecisionDate, 'MM/dd/yyyy');
    if (fdaDecisionDate && fdaDecisionDate.length > 0) {
      slepLot.fdaDecisionDate = fdaDecisionDate;
    }

    return this.projectManagementStateService.isLotValid(slepLot, true, false);
  }

  public goToEditProject(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_EDIT_PROJECT, {'slepProject': this.slepProject}, true);
  }
}
