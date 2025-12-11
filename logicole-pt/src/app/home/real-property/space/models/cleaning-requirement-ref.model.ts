export class CleaningRequirementRef {
  public id: string;
  public code: string;
  public description: string;
  public hashValue: number;

  // PT only
  public codeDashDescription: string;

  constructor(obj?: CleaningRequirementRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.description = obj && obj.description || null;
    this.hashValue = obj && obj.hashValue || 0;

    this.codeDashDescription = obj && obj.codeDashDescription || null;
  }
}
