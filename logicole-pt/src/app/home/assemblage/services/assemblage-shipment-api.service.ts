import {Injectable} from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {Assemblage} from '../models/assemblage.model';
import {Attachment} from '@lc-app-models';

@Injectable({
  providedIn: 'root'
})
export class AssemblageShipmentApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSEMBLAGE_SHIPMENT_API, logger, http, authenticationService, loaderService);
  }


  public getAssemblagesForInShipmentFile(fileId: String): Observable<Assemblage[]> {
    return this.get(`getAssemblagesForInShipmentFile?fileId=${fileId}`);
  }

  public importExternalAssemblages(assemblages: Array<Assemblage>, importFiles: Array<Attachment>): Observable<Assemblage> {
    const assemblageInfo = {
      'assemblages': assemblages,
      'importFiles': importFiles
    };
    return this.post('importExternalAssemblages', assemblageInfo, true);
  }

  public removeInShipmentFiles(fileIds: String[]) {
    return this.post('removeInShipmentFiles', fileIds, true);
  }
}
