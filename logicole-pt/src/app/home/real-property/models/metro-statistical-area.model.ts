export class MetroStatisticalArea {
  public id: string;
  public code: string;
  public description: string;
  public statisticalArea: string;
  public principalCityName: string;
  public fipsStateCode: string;
  public fipsPlaceCode: string;

  constructor(obj?: MetroStatisticalArea) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.description = obj && obj.description || '';
    this.statisticalArea = obj && obj.statisticalArea || '';
    this.principalCityName = obj && obj.principalCityName || '';
    this.fipsStateCode = obj && obj.fipsStateCode || '';
    this.fipsPlaceCode = obj && obj.fipsPlaceCode || '';
  }
}
