export class InvPipeline {
  public pipelineDate: Date;
  public pipelineTime: number;

  constructor(obj?: any);
  constructor(obj: InvPipeline) {
    this.pipelineDate = obj && obj.pipelineDate || new Date();
    this.pipelineTime = obj && obj.pipelineTime || 0;
  }
}
