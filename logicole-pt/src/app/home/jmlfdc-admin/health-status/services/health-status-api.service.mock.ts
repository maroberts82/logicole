import {Observable, of} from 'rxjs';
import {HealthCheckResult} from '../models/health-check-result.model';

export class HealthStatusApiServiceMock {

  constructor() {
  }

  public getHealthCheck(): Observable<HealthCheckResult> {
    return of();
  }
}
