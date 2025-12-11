
export class AcquisitionRequirement {
  public name: string;
  public location: string;
  public comments: string;
  public required: boolean;

  constructor(obj?: any) {
    this.name = obj && obj.name || '';
    this.location = obj && obj.location || '';
    this.comments = obj && obj.comments || '';
    this.required = obj && obj.required || true;
  }
}
