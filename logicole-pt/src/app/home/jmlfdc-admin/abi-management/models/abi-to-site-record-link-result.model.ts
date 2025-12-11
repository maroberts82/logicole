export class AbiToSiteRecordLinkResult {
  public updateWasSuccessful: boolean;
  public messages: Array<string>;

  constructor(obj?: any) {
    this.updateWasSuccessful = obj && obj.updateWasSuccessful;
    this.messages = obj && obj.messages;
  }
}
