import {Component, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {HealthStatusApiService} from './services/health-status-api.service';
import {HealthCheckResult} from './models/health-check-result.model';
import {HealthStatusService} from './services/health-status.service';

@Component({
  selector: 'health-status',
  templateUrl: './health-status.component.html',
  styles: []
})
export class HealthStatusComponent implements OnInit {
  public healthCheckData: HealthCheckResult = new HealthCheckResult();
  public nestedCount: number = 0;
  public failedCount: number = 0;
  public failedPercent: number = 0;
  public isSuccess: boolean = true;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private healthStatusApiService: HealthStatusApiService,
              private healthStatusService: HealthStatusService) { }

  public ngOnInit() {
    this.loadHealthCheck();
  }

  private loadHealthCheck(): void {
    this.healthStatusApiService.getHealthCheck().subscribe(healthCheck => {
      this.healthCheckData = this.healthStatusService.sortHealthCheckList(healthCheck);
      this.nestedCount = this.healthStatusService.getNestedCount(this.healthCheckData);
      this.failedCount = this.healthStatusService.getFailedCount(this.healthCheckData);
      this.failedPercent = Math.round(this.failedCount > 0 ? this.failedCount / this.nestedCount * 100 : 0);
      this.isSuccess = (this.healthCheckData.overallResult === 'Good');
    });
  }

  public refreshHealthCheck() {
    this.loadHealthCheck();
  }

  public trackHealthChecks(index: number, healthCheck: HealthCheckResult) {
    return healthCheck.componentName;
  }

}
