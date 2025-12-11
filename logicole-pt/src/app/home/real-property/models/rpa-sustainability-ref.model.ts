export class RpaSustainabilityRef {
  public id: string;
  public code: string;
  public title: string;
  public definition: string;
  public hashValue: number;

  constructor(obj?: RpaSustainabilityRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.title = obj && obj.title || '';
    this.definition = obj && obj.definition || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
