import {Component, OnDestroy, OnInit} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {Transition} from '@uirouter/core';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-procedure-schedule-detail',
  templateUrl: './procedure-schedule-detail.component.html'
})
export class ProcedureScheduleDetailComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public navEnabled: boolean = true;

  constructor(public maintenanceScheduleService: MaintenanceScheduleService,
              private stateNavigationService: StateNavigationService, private transition: Transition) {
  }

  public ngOnInit(): void {

  }

  public onBack() {
    if (this.maintenanceScheduleService.isNewScheduleInProcess) {
      this.maintenanceScheduleService.cancelNewScheduleCreation();
    }

    this.stateNavigationService.back();
  }

  public selectedDetailChanged(index: number): void {
    this.maintenanceScheduleService.openScheduleDetail(index);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onToggleNav(_navEnabled: boolean) {
    this.navEnabled = _navEnabled;
  }
}
