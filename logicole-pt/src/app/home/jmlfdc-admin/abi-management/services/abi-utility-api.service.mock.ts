export class AbiUtilityApiServiceMock {

  constructor() {
  }

  public leftPad(n: number, width: number, padChar: string) {
    return null;
  }

  public sortPackagingModel(listObject: Array<any>) {

  }

  public findIndexInPackagingArray(packagingArrayModel: Array<any>, packageUnitText: string, packageUnitQuantity: number): number {
    return 0;
  }

  public setAllPackageUnitDescriptions(packagingArrayModel: Array<any>, netContentQuantity: number, netContentText: string): void {
  }

  public buildPackageUnitDescriptionSuggestedText(packagingArrayModel: Array<any>,
                                                  netContentQuantity: number,
                                                  netContentText: string,
                                                  innerPackMultiple: number,
                                                  packageUnitText: string,
                                                  packageQuantity: number): string {
    return null;
  }

  public setPackageUnitText(packagingEntry: any): void {
  }

  public isNullOrUndefined(object: any): boolean {
    return true;
  }

  public formatDate(dateVal: any): string {
    return null;
  }

  public parseDateString(dateString: string): Date {
    return new Date();
  }

  public lookupFieldInformation(propertyName: string): any {
    return null;
  }
}

