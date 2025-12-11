import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {SlepPermission} from '../../models/slep-permission';
import {SlepRole} from '../../models/slep-role';
import {SlepUser} from '../../models/slep-user';

@Injectable()
export class AccessControlApiService extends ApiService {

  private serviceName: string = 'AccessControlApiService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SLEP_API, logger, http, authenticationService, loaderService);

    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getSlepRolesConstants(): Observable<SlepRole[]> {
    return this.get(`user/getRoleList`);
  }

  public getUserList(): Observable<SlepUser[]> {
    return this.get(`user/getUserList`);
  }

  public updateUser(selectedUser: any, selectedPermissions: SlepPermission): Observable<Response> {
    const dodaacsArray: Array<any> = this.buildDodaacsArray(selectedPermissions.dodaacIds);

    return this.post(`user/updateUser`, {
      appUserProfileRefId: selectedUser.id,
      customer: selectedPermissions.service,
      dodaacs: dodaacsArray,
      comment: selectedPermissions.comment
    });
  }

  private buildDodaacsArray(selDodaacs: any): Array<any> {
    const dodaacsArray: Array<any> = [];

    for (let selDodaacsIndex: number = 0; selDodaacsIndex < selDodaacs.length; selDodaacsIndex++) {
      dodaacsArray.push({'dodaacId': selDodaacs[selDodaacsIndex]});
    }

    return dodaacsArray;
  }
}
