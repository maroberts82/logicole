import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {InvReturn} from '../models/inv-return.model';
import {LoaderService} from '../../../../services/loader.service';

@Injectable(
  {providedIn: 'root'}
)
export class InvReturnApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.RETURNS_API, logger, http, authenticationService, loaderService);
  }

  public cancelReturn(invReturn: InvReturn) {
    return this.post('cancelReturn', invReturn);
  }

  public completeReturn(invReturn: InvReturn) {
    return this.post('completeReturn', invReturn);
  }

  public getDestructionMethods() {
    return this.get('getDestructionMethods');
  }

  public getReturnById(id: String) {
    return this.get('getReturnRecordById?inventoryReturnId=' + id);
  }

  public getReturnsByOrgId(orgId: String) {
    return this.get('getReturnRecordsByOrgId?orgId=' + orgId);
  }

  public getReturnTypes() {
    return this.get('getReturnTypes');
  }

  public saveReturnInfo(ivnReturn: InvReturn) {
    return this.post('saveReturnInfo', ivnReturn);
  }

  public saveReturnPickupInfo(invReturn: InvReturn) {
    return this.post('saveReturnPickupInfo', invReturn);
  }

  public saveReturnDispositionInfo(invReturn: InvReturn, type: string) {
    return this.post('saveReturnDispositionInfo?dispositionType=' + type, invReturn);
  }
}
