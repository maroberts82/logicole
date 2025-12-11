export class InvPackageBase {
  public packageUnit: string;
  public qty: number;

  public constructor(packageUnit: string, qty: number){
    this.packageUnit = packageUnit;
    this.qty = qty;
  }
}
