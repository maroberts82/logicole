
export class SimpleSearchResult {
  public total: number;
  public limit: number;
  public results: Array<any> = [];


  constructor(obj?: SimpleSearchResult) {
    this.total = obj && obj.total;
    this.limit = obj && obj.limit;
    this.results = obj && obj.results || [];


  }
}
