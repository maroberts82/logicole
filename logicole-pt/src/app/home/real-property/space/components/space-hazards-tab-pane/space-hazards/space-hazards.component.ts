import {Component, OnDestroy, OnInit} from '@angular/core';
import {SpaceService} from '../../../../services/space.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {LoggerService} from '@lc-logger-service';
import {RoomHazardRecord} from '../../../models/room-hazard-record.model';
import {RoomHazard} from '../../../models/room-hazard.model';
import {HazardTypeRef} from '../../../models/hazard-type-ref.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {Room} from '../../../models/space.model';

@Component({
  selector: 'lc-space-hazards',
  templateUrl: './space-hazards.component.html',
  styles: []
})
export class SpaceHazardsComponent implements OnInit, OnDestroy {

  public collapsed: boolean = false;
  public editingHazards: boolean = false;

  public hazards: Array<RoomHazardRecord> = [];
  public roomHazards: Array<RoomHazard> = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public spaceService: SpaceService,
              public utilService: UtilService,
              private logger: LoggerService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.refreshHazards();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public buildRoomHazards(): void {
    this.roomHazards = [];
    for (const editHazard of this.spaceService.editHazards) {
      if (editHazard.exists) {
        const newRoomHazard = new RoomHazard();
        newRoomHazard.hazardTypeRef = new HazardTypeRef();
        newRoomHazard.hazardTypeRef.id = editHazard.id;
        newRoomHazard.hazardTypeRef.name = editHazard.name;
        newRoomHazard.comments = editHazard.comments;
        this.roomHazards.push(newRoomHazard);
      }
    }
  }

  public cancelRoomHazardEdit(): void {
    this.setEditing(false);
  }

  public refreshHazards(): void {
    this.spaceService.loadHazardTypes();
    this.spaceService.createCompleteArrayOfRoomHazards();
    this.spaceService.mapHazardTypeRefsToRoomHazardRecords();
    this.spaceService.determineExistingHazards();
  }

  public editHazardExistsChanged(index: number): void {
    if (!this.spaceService.editHazards[index].exists) {
      this.spaceService.editHazards[index].comments = '';
    }
  }

  public editRoomHazards(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;
    this.spaceService.buildEditHazards();
    this.setEditing(true);
  }

  public isValid(): boolean {
    const valid: boolean = true;

    return valid;
  }

  public onPaste($event: ClipboardEvent, index: number) {
    if ($event.clipboardData) {
      // prevent paste operation, then manually get the data and make the change.  If not, then data is applied twice
      $event.preventDefault();

      // we don't know where the user's cursor is when they paste into the text area,
      // so we add a space and add pasted text to the end
      this.spaceService.editHazards[index].comments += ' ' + $event.clipboardData.getData('text');
    }
  }

  public save() {
    if (this.isValid()) {
      this.buildRoomHazards();
      this.spaceService.updateRoomHazards(this.spaceService.selectedRoom.id, this.roomHazards).pipe(takeUntil(this.destroy$)).subscribe(room => {
        this.setRoomHazards(room);
        this.notificationService.successMsg('Room Hazards saved');
        this.setEditing(false);
      });
    }
  }

 private setRoomHazards(room: Room): void {
    this.spaceService.selectedRoom = new Room(room);
    this.spaceService.createCompleteArrayOfRoomHazards();
    this.spaceService.mapHazardTypeRefsToRoomHazardRecords();
    this.spaceService.determineExistingHazards();
    this.spaceService.displayCategoryValues(room);
  }

  private setEditing(value: boolean) {
    this.editingHazards = value;
    this.spaceService.editingAnyRoomComponent = value;
  }
}
