import {Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {takeUntil} from 'rxjs/operators';
import {ProjectService} from '../../../../services/project.service';
import {Subject} from 'rxjs';
import {ProjectFundSummaryTypes} from '../../../models/project-fund-summary-types.enum';
import {ProjectFundSummary} from '../../../models/project-fund-summary.model';
import {Project} from '../../../models/project.model';

@Component({
  selector: 'lc-project-funding-summary',
  templateUrl: './project-funding-summary.component.html'
})
export class ProjectFundingSummaryComponent implements OnInit, OnChanges {

  @Input() public project: Project;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public ProjectFundSummaryTypes = ProjectFundSummaryTypes;
  public summaryAmount: { [key: string]: number }[] = [];

  constructor(private projectService: ProjectService) { }

  public ngOnInit(): void {
    this.loadData();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes?.project && !changes.project.firstChange) {
      this.loadData();
    }
  }

  public loadData() {
    this.projectService.getProjectFundSummaries(this.project.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(projectFundSummaries => {
        projectFundSummaries.map(summary => new ProjectFundSummary(summary)).forEach(summary => {
          this.summaryAmount[summary.type] = summary.amount;
        });
      });
  }
}
