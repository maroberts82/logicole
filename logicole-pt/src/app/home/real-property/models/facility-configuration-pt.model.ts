import {CategoryCode} from './category-code.model';
import {FacilityConfiguration} from './facility-configuration.model';

export class FacilityConfigurationPt {
  public facilityConfiguration: FacilityConfiguration;
  public categoryCode: CategoryCode;
  public facilityCategoryName: string;

  public isMarkedForDelete: boolean = false;

  constructor(obj?: FacilityConfigurationPt) {
    if (obj && obj.facilityConfiguration) {
      this.facilityConfiguration = new FacilityConfiguration(obj.facilityConfiguration);
    } else {
      this.facilityConfiguration = new FacilityConfiguration();
    }
    if (obj && obj.categoryCode) {
      this.categoryCode = new CategoryCode(obj.categoryCode);
    } else {
      this.categoryCode = new CategoryCode();
    }

    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.facilityCategoryName = obj && obj.facilityCategoryName || '';
  }
}
