import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {Observable} from 'rxjs';
import {CatalogNote} from '../../models/catalog-note.model';

@Injectable(
  {providedIn: 'root'}
)
export class CatalogNotesApiService extends ApiService{

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.CATALOG_NOTES_API, logger, http, authenticationService, loaderService);
  }

  public getNotesByAssociatedRecordId(associatedRecordId: string): Observable<Array<CatalogNote>> {
    return this.get( 'getNotesByAssociatedRecordId?associatedRecordId=' + associatedRecordId);
  }

  public addNote(newNote: CatalogNote): Observable<CatalogNote> {
    return this.post( 'addNote', newNote);
  }

  public deleteNote(newNote: CatalogNote): Observable<any> {
    return this.post( 'deleteNote', newNote);
  }

  public updateNote(newNote: CatalogNote): Observable<CatalogNote> {
    return this.post( 'updateNote', newNote);
  }

}
