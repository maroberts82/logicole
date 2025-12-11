export class HealthCheckResult {
  public componentName: string;
  public componentType: string;
  public componentResult: string;
  public overallResult: string;
  public checkDate: Date;
  public nestedHealthChecks: HealthCheckResult[] = [];

  constructor(obj?: HealthCheckResult) {
    this.componentName = obj && obj.componentName || '';
    this.componentType = obj && obj.componentType || '';
    this.componentResult = obj && obj.componentResult || '';
    this.overallResult = obj && obj.overallResult || '';
    this.checkDate = obj && obj.checkDate || null;
    this.nestedHealthChecks = obj && obj.nestedHealthChecks || null;
  }
}

