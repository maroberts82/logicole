import {Component, EventEmitter, OnInit, Output} from '@angular/core';
import {MaintenanceTeam} from '@lc-maintenance-team-models';
import {takeUntil} from 'rxjs/operators';
import {TechnicianApiService} from '../../services/technician-api.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-team-pre-search',
  templateUrl: './team-pre-search.component.html',
  styleUrls: ['./team-pre-search.component.scss']
})
export class TeamPreSearchComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  private readonly UNASSIGNED: string = 'unassigned';

  @Output()
  public statusChange: EventEmitter<void> = new EventEmitter<void>();

  public teams: MaintenanceTeam[] = [new MaintenanceTeam({id: this.UNASSIGNED, name: 'Unassigned'} as MaintenanceTeam)];

  public selectedTeam: MaintenanceTeam;

  constructor(private technicianApiService: TechnicianApiService) {
  }

  public ngOnInit(): void {
    this.technicianApiService.getMaintenanceTeams().pipe(
      takeUntil(this.destroy$)
    ).subscribe(teams => this.teams.push(...teams));
  }

  public onTeamClicked(team: MaintenanceTeam): void {
    if (this.selectedTeam && this.selectedTeam.id === team.id) {
      this.selectedTeam = null;
    } else {
      this.selectedTeam = team;
    }
    this.statusChange.emit();
  }

  public buildFilter(): any {
    const propertyValues: string[] = [];
    if (this.selectedTeam && this.selectedTeam.id === this.UNASSIGNED) {
      propertyValues.push('');
    } else if (this.selectedTeam) {
      propertyValues.push(this.selectedTeam.name);
    }

    return {
      propName: 'maintenanceTeams',
      propValues: propertyValues,
      method: 'in'
    };
  }

  public isFilterRequired(): boolean {
    return !!this.selectedTeam;
  }

  public reset(): void {
    this.selectedTeam = null;
  }
}
