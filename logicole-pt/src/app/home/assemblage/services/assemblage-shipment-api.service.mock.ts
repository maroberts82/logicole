import {Observable, of} from 'rxjs';
import {Assemblage} from '../models/assemblage.model';
import {Attachment} from '@lc-app-models';

export class AssemblageShipmentApiServiceMock {

  constructor() { }

  public getAssemblagesForInShipmentFile(fileId: String): Observable<Assemblage[]> {
    return of([new Assemblage()]);
  }

  public importExternalAssemblages(assemblages: Array<Assemblage>, importFiles: Array<Attachment>): Observable<Assemblage> {
    return of(new Assemblage());
  }

  public removeInShipmentFiles(fileIds: String[]) {
    return of();
  }
}
