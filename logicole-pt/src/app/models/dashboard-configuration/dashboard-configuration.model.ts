import {AssemblageDashboardConfiguration} from './assemblage-dashboard-configuration.model';

export class DashboardConfiguration {

  public assemblageDashboardConfiguration: AssemblageDashboardConfiguration;

  constructor(obj?: any) {
    this.assemblageDashboardConfiguration = obj && obj.assemblageDashboardConfiguration || new AssemblageDashboardConfiguration();
  }
}
