import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {TagRef} from '../../../../../../models/tag-ref.model';
import {RoomTagUpdate} from '../../../models/room-tag-update.model';

@Component({
  selector: 'lc-space-bulk-update-tag',
  templateUrl: './space-bulk-update-tag.component.html'
})
export class SpaceBulkUpdateTagComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public spaceTags: TagRef[] = [];
  public loadingTags: boolean = false;
  public spaceTagUpdates: {updateAction: string, tagRefList: TagRef[], spaceTagOptionList: TagRef[] }[] = [];

  constructor(public utilService: UtilService,
              public spaceService: SpaceService,
              public spaceBulkUpdateService: SpaceBulkUpdateService) {
  }

  public ngOnInit() {
    this.loadSpaceTags();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public initializeTag(checked: boolean): void {
    this.spaceBulkUpdateService.roomTagUpdates = [];
    this.spaceTagUpdates = [];
    if (checked) {
      this.addTagUpdate();
    }
  }

  public loadSpaceTags(): void {
    this.loadingTags = true;
    if (!this.utilService.isNullOrEmpty(this.spaceTags)) {
      this.spaceService.getSpaceTags()
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => this.loadingTags = false)
        )
        .subscribe(tags => {
          this.spaceTags = tags.map(tag => new TagRef(tag));
        });
    }
  }

  public setAction() {
    this.updateSelectedTags();
  }

  public setTags(): void {
    this.updateSelectedTags();
    this.spaceTagUpdates.forEach(roomTagUpdate => {
      roomTagUpdate.spaceTagOptionList = this.getAvailableTags(roomTagUpdate.tagRefList);
    });
  }

  private getAvailableTags(tagRefList: TagRef[]): TagRef[] {
    return this.spaceTags
      .filter(tag1 => this.spaceBulkUpdateService.roomTagUpdates.findIndex(tag2 => tag2.id === tag1.id) < 0 || tagRefList.findIndex(tag2 => tag2.id === tag1.id) >= 0)
      .map(tag => new TagRef(tag));
  }

  private updateSelectedTags() {
    this.spaceBulkUpdateService.roomTagUpdates = [];
    this.spaceTagUpdates.forEach(roomTagUpdate => {
      roomTagUpdate.tagRefList.forEach(tagRef => {
        this.spaceBulkUpdateService.roomTagUpdates.push(
          new RoomTagUpdate({
            updateAction: roomTagUpdate.updateAction,
            ...tagRef
          })
        );
      });
    });
  }

  public addTagUpdate(): void {
    // Pushing straight to this.spaceTagUpdates caused problems in ngFor binding when removing and adding repeatedly.
    // Adding trackBy didn't help, but refilling the array every time solved the issue for some reason. ???
    const tempSpaceTagUpdates = this.utilService.isArrayNullOrEmpty(this.spaceTagUpdates) ? [] : this.utilService.deepCopy(this.spaceTagUpdates);
    tempSpaceTagUpdates.push({updateAction: 'ADD', tagRefList: [], spaceTagOptionList: this.getAvailableTags([])});
    this.spaceTagUpdates = [];
    tempSpaceTagUpdates.forEach(tag => this.spaceTagUpdates.push(tag));
  }

  public removeTag(i: number): void {
    if (!this.utilService.isNullOrEmpty(this.spaceTagUpdates[i])) {
      this.spaceTagUpdates[i].tagRefList = [];
      this.setTags();
      this.spaceTagUpdates.splice(i, 1);
    }
  }
}
