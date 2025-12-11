import {Injectable} from '@angular/core';
import {BehaviorSubject, Observable} from 'rxjs';
import {ApiService} from '../../../../../services/api.service';
import {AuthenticationService, LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../../services/loader.service';
import {ApiConstants, RouteConstants} from '@lc-constants/*';
import {NomenclatureSearch} from '../models/nomenclature-search.model';
import {AssetClassificationApiService} from '../../services/asset-classification-api.service';
import {AssetClassificationService} from '../../services/asset-classification.service';
import {Nomenclature} from '../models/nomenclature.model';

@Injectable()

export class NomenclatureSearchService extends ApiService {
  public currentNomenclaturePosition: number = 0;

  public refreshNomenclatureSearch$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private navigationService: StateNavigationService,
              protected loaderService: LoaderService,
              public assetClassificationService: AssetClassificationService,
              public assetClassificationApiService: AssetClassificationApiService
              ) {
    super(ApiConstants.ASSET_CLASSIFICATION_API, logger, http, authenticationService, loaderService);
  }

  public currentNomenclatureChanged(selectedPos: number) {
    this.currentNomenclaturePosition = selectedPos;
  }

  public getNomenclatureSearchResults(searchValue): void {
    this.assetClassificationApiService.aggregateSearchNomenclature(
      this.assetClassificationService.nomenclatureSearchInput).subscribe(records => {
        this.parseSummaryNomenclatureResults(records.results);
      });
  }

  public gotoNomenclatureDetails(nomenclatureId: string) {
    const nomenclatureParams: Array<any> = [];
    const nomenclatureParam = {
      id: nomenclatureId
    };

    nomenclatureParams.push(nomenclatureParam);
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_NOMENCLATURE_DETAILS, {
      'id': nomenclatureParams[0].id
    });
  }

  private parseSummaryNomenclatureResults(results): void {
    if (results) {
      this.processNomenclatureSearchResults(results);
    } else {
      this.logger.warn('Nomenclature Records - Warning: No data returned');
    }
  }

  private processNomenclatureSearchResults(results: any): void {
    this.assetClassificationService.nomenclatureSearchRecords = [];
    this.assetClassificationService.allNomenclatureSearchRecords = [];

    const nomenclatureSearchResults = results;

    for (let i = 0; i < nomenclatureSearchResults.length; i++) {
      let nomenclatureSearch: NomenclatureSearch = new NomenclatureSearch();
      nomenclatureSearch = nomenclatureSearchResults[i];

      if (nomenclatureSearch.isActive) {
        nomenclatureSearch.isActiveFormatted = 'Yes';
      } else {
        nomenclatureSearch.isActiveFormatted = 'No';
      }

      if (nomenclatureSearch.isCentrallyManaged) {
        nomenclatureSearch.isCentrallyManagedFormatted = 'Yes';
      } else {
        nomenclatureSearch.isCentrallyManagedFormatted = 'No';
      }

      if (nomenclatureSearch.isMaintenanceRequired) {
        nomenclatureSearch.isMaintenanceRequiredFormatted = 'Yes';
      } else {
        nomenclatureSearch.isMaintenanceRequiredFormatted = 'No';
      }

      this.assetClassificationService.nomenclatureSearchRecords.push(nomenclatureSearch);
      this.assetClassificationService.allNomenclatureSearchRecords.push(nomenclatureSearch);
    }
  }

  public getNomenclatureById(id: string): Observable<Nomenclature> {
    const action = 'getNomenclatureById?id=' + id;
    this.logger.debug(`action = ${action}`);
    return this.get(action);
  }
}
