
export class JkoContent {
  public title: string;
  public description: string;
  public objectiveText: string;
  public objectives: Array<string>;
  public number: string;
  public name: string;
  public url: string;
  public hostSys: string;

  constructor(obj?: any) {
    this.title = obj && obj.title || null;
    this.description = obj && obj.description || null;
    this.objectiveText = obj && obj.objectiveText || null;
    this.number = obj && obj.number || null;
    this.name = obj && obj.name || null;
    this.url = obj && obj.url || null;
    this.hostSys = obj && obj.hostSys || null;
    this.objectives = obj && obj.objectives || [];
  }

}
