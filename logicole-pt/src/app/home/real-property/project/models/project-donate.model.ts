export class ProjectDonate {
  public isContractByRequester: boolean = false;
  public isDonatedLabor: boolean = false;
  public isDonatedFunds: boolean = false;
  public isDonatedMateriel: boolean = false;

  constructor(obj?: ProjectDonate) {
    this.isContractByRequester = obj && obj.isContractByRequester || false;
    this.isDonatedLabor = obj && obj.isDonatedLabor || false;
    this.isDonatedFunds = obj && obj.isDonatedFunds || false;
    this.isDonatedMateriel = obj && obj.isDonatedMateriel || false;
  }
}
