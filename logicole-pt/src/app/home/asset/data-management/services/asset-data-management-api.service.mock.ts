import {AuthoritativeSourceRef} from '../models/authoritative-source-ref';
import {Observable, of} from 'rxjs';

export class AssetDataManagementApiServiceMock {

  constructor() {

  }

  public getAllAuthoritativeSourceRefs(): Observable<AuthoritativeSourceRef[]> {

    const array: AuthoritativeSourceRef[] = [];
    const asr1: AuthoritativeSourceRef = new AuthoritativeSourceRef();
    asr1.id = '5e2b2ea87bb4aeae1be5a571';
    asr1.code = 'ECRI';
    asr1.name = 'Emergency Care Research Institute';
    array.push(asr1);

    const asr2: AuthoritativeSourceRef = new AuthoritativeSourceRef();
    asr2.id = '5e2b2eab7bb4aeae1be5a572';
    asr2.code = 'RPIM';
    asr2.name = 'Real Property Inventory Model';
    array.push(asr2);
    return of(array);
  }

  public getMaxUploadSize() {
    return of();
  }

}
