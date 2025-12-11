export class VersionInformation {
  public name: string;
  public componentType: string;
  public implementationVersion: string;
  public buildDate: string;
  public logicoleVersion: string;
  public nestedVersionInformation: Array<VersionInformation> = [];
}
