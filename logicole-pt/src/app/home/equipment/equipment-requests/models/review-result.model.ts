export class ReviewResult {
  public code: number;
  public text: string;

  constructor(obj?: any) {
    this.code = obj && obj.code || null;
    this.text = obj && obj.text || '';
  }
}
