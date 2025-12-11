import {Injectable} from '@angular/core';
import {BehaviorSubject} from 'rxjs';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {AssetClassificationApiService} from '../../services/asset-classification-api.service';
import {AssetClassificationService} from '../../services/asset-classification.service';

@Injectable()
export class ManufacturerSearchService {
  private serviceName = 'ManufacturerSearchService';
  public currentManufacturerPosition: number = 0;

  public refreshManufacturerSearch$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public assetClassificationService: AssetClassificationService,
              public assetClassificationApiService: AssetClassificationApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public currentManufacturerChanged(selectedPos: number): void {
    this.currentManufacturerPosition = selectedPos;
  }

  public gotoManufacturerDetails(manufacturerId: string): void {
    const manufacturerParams: Array<any> = [];
    const manufacturerParam = {
      id: manufacturerId
    };

    manufacturerParams.push(manufacturerParam);
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_MANUFACTURER_DETAILS, {
      'id': manufacturerParams[0].id
    });
  }
}
