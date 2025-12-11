import {InvPackageBase} from './inv-package-base.model';

export class InvPackageUnit {
  public name: string;
  public packageBase: InvPackageBase;

  public constructor(name: string, basePackageQty: number, packageBase: string) {
    this.name = name;
    this.packageBase = new InvPackageBase(packageBase, basePackageQty);
  }

}
