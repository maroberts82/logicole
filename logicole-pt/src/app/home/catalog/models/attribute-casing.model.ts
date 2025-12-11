export class AttributeCasing {
  public id: string;
  public searchWord: string;
  public replacementWord: string;

  constructor(obj?: AttributeCasing) {
    this.id = obj && obj.id;
    this.searchWord = obj && obj.searchWord;
    this.replacementWord = obj && obj.replacementWord;
  }
}
