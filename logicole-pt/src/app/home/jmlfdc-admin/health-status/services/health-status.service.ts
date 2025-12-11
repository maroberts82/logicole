import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HealthCheckResult} from '../models/health-check-result.model';
import {ArraySortPipePipe} from '../../../../pipes/array-sort-pipe.pipe';

@Injectable()
export class HealthStatusService {
  private serviceName: string = 'Health Status Service';
  private sortField: string = 'componentName';

  constructor(private logger: LoggerService, private arraySortPipe: ArraySortPipePipe) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getFailedCount(healthCheck: HealthCheckResult): number {
    let failedCount: number = 0;
    if (healthCheck.nestedHealthChecks) {
      for (const healthCheckDetail of healthCheck.nestedHealthChecks) {
        if (healthCheckDetail) {
          if (healthCheckDetail.componentResult !== 'Good') {
            failedCount++;
          }
          failedCount = failedCount + this.getFailedCount(healthCheckDetail);
        }
      }
    }
    return failedCount;
  }

  public getNestedCount(healthCheck: HealthCheckResult): number {
    let nestedCount: number = 0;
    if (healthCheck.nestedHealthChecks) {
      for (const healthCheckDetail of healthCheck.nestedHealthChecks) {
        if (healthCheckDetail) {
          nestedCount++;
          nestedCount = nestedCount + this.getFailedCount(healthCheckDetail);
        }
      }
    }
    return nestedCount;
  }

  public sortHealthCheckList(healthCheck: HealthCheckResult): HealthCheckResult {
    if (healthCheck.nestedHealthChecks) {
      const sortHealthChecks = [];
      for (const healthCheckDetail of healthCheck.nestedHealthChecks) {
        if (healthCheckDetail) {
          sortHealthChecks.push(this.sortHealthCheckList(healthCheckDetail));
        }
      }
      healthCheck.nestedHealthChecks = this.arraySortPipe.transform(sortHealthChecks, this.sortField);
    }
    return healthCheck;
  }

}
