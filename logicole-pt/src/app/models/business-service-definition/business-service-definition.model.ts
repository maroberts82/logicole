import {EngagementModelDefinition} from './engagement-model-definition.model';

export class BusinessServiceDefinition {
  public id: string;
  public name: string;
  public engagementModelDefinitions: Array<EngagementModelDefinition>;



  constructor(obj?: any);
  constructor(obj?: BusinessServiceDefinition) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.engagementModelDefinitions = obj && obj.engagementModelDefinitions || new Array<EngagementModelDefinition>();
  }


}
