import {Injectable} from '@angular/core';
import {ConflictDetail} from '../../../../../item-management/models/conflict-detail.model';

@Injectable(
  {providedIn: 'root'}
)
export class ExpandCollapseEditService {
  public isCardBeingEdited: boolean = false;
  public conflictDetails: Array<ConflictDetail> = [];

  constructor() {
  }
}
