import {Component, Input, OnInit} from '@angular/core';
import {HealthCheckResult} from '../../models/health-check-result.model';
import {HealthStatusService} from '../../services/health-status.service';

@Component({
  selector: 'health-check-detail',
  templateUrl: './health-check-detail.component.html',
  styles: []
})
export class HealthCheckDetailComponent implements OnInit {
  @Input() public healthCheck: HealthCheckResult;
  @Input() public level: number = 0;
  @Input() public showExpanded: boolean = false;

  public failedCount: number = 0;
  public isEvenLevel: boolean = true;
  public isSuccess: boolean = true;
  public isExpanded: boolean = false;

  constructor(private healthStatusService: HealthStatusService) { }

  public ngOnInit() {
    if (this.healthCheck) {
      this.failedCount = this.healthStatusService.getFailedCount(this.healthCheck);
      this.isSuccess = (this.healthCheck.componentResult === 'Good');
      this.isEvenLevel = (this.level % 2 === 0);
      this.isExpanded = this.showExpanded || this.failedCount > 0;
    }
  }

  public toggleExpanded(): void {
    this.isExpanded = !this.isExpanded;
  }

  public trackHealthChecks(index: number, healthCheck: HealthCheckResult) {
    return healthCheck.componentName;
  }

}
