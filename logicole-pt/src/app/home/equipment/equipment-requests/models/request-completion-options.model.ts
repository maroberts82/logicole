export class RequestCompletionOptions {
  public completionOptions: string[];
  public message: string;
  public higherApprovalLevel: number;
  public optionsSet: boolean;

  constructor(obj?: any) {
    this.completionOptions = obj && obj.completionOptions || [];
    this.completionOptions = obj && obj.message || '';
  }
}
