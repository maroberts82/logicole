import { Injectable } from '@angular/core';
import {CatalogNotesApiService} from './catalog-notes-api.service';
import {CatalogNote} from '../../models/catalog-note.model';
@Injectable(
  {providedIn: 'root'}
)
export class CatalogNotesService {

  constructor(private catalogNotesApiService: CatalogNotesApiService) {

  }

  public getNotesByAssociatedRecordId(associatedRecordId: string){
    return this.catalogNotesApiService.getNotesByAssociatedRecordId(associatedRecordId);
  }

  public addNote(newNote: CatalogNote){
    return this.catalogNotesApiService.addNote(newNote);
  }

  public deleteNote(newNote: CatalogNote){
    return this.catalogNotesApiService.deleteNote(newNote);
  }

  public updateNote(newNote: CatalogNote){
    return this.catalogNotesApiService.updateNote(newNote);
  }

}
