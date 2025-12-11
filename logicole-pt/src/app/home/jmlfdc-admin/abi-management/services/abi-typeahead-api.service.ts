import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ArraySortPipePipe} from '../../../../pipes/array-sort-pipe.pipe';

@Injectable()
export class AbiTypeaheadApiService extends ApiService {
  public manufacturerTypeaheadList: Array<any> = [];
  public loadingManufacturerList: boolean = false;

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService, private arraySort: ArraySortPipePipe) {
    super(ApiConstants.ABI_STAGING_LOOKUP_API, logger, http, authenticationService, loaderService);
    this.loadingManufacturerList = true;
    this.invokeGetManufacturerTypeaheadList().subscribe(response => {
      this.manufacturerTypeaheadList = response.sort();
      this.loadingManufacturerList = false;
    });
  }

  private invokeGetManufacturerTypeaheadList() {
    return this.get(`getManufacturerTypeaheadList`);
  }
}
