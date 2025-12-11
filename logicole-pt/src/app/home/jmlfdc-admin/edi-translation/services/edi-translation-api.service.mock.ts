import {Injectable} from '@angular/core';
import {InputData} from '../models/input-data.model';
import {of} from 'rxjs';

@Injectable()
export class EdiTranslationApiServiceMock {

  public translateInboundDocument(documentType: string, documentBody: string) {
    return of('test');
  }

  public translateOutboundData(documentType: string,
                               documentBody: InputData) {
    return of('test');
  }

}
