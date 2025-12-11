export class SlepSearchCriterion {
  public propName: string;
  public propValues: Array<any>;
  public method: string;
  public include?: boolean;
  public includeNull?: boolean;

  constructor(obj?: SlepSearchCriterion) {
    this.propName = obj && obj.propName || null;
    this.propValues = obj && obj.propValues || [];
    this.method = obj && obj.method || null;
    this.include = obj && obj.include || true;
    this.includeNull = obj && obj.includeNull || true;
  }
}
