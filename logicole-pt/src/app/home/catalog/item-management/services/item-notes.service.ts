import { Injectable } from '@angular/core';
import {ItemNotesApiService} from './item-notes-api.service';
import {CatalogNote} from '../../models/catalog-note.model';

@Injectable(
  {providedIn: 'root'}
)
export class ItemNotesService {

  constructor(private itemNotesApiService: ItemNotesApiService) {

  }

  public getNotesByAssociatedRecordId(associatedRecordId: string){
    return this.itemNotesApiService.getNotesByAssociatedRecordId(associatedRecordId);
  }

  public addNote(newNote: CatalogNote){
    return this.itemNotesApiService.addNote(newNote);
  }

  public deleteNote(newNote: CatalogNote){
    return this.itemNotesApiService.deleteNote(newNote);
  }

  public updateNote(newNote: CatalogNote){
    return this.itemNotesApiService.updateNote(newNote);
  }
}
