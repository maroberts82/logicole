import {Component, OnDestroy, OnInit} from '@angular/core';
import {SpaceService} from '../../../services/space.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {Floor} from '../../models/floor.model';
import {SpaceApiService} from '../../../services/space-api.service';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-space-drawing',
  templateUrl: './space-drawing.component.html'
})
export class SpaceDrawingComponent implements OnInit, OnDestroy {

  public collapsed: boolean = false;
  public floor: Floor = new Floor();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private spaceApiService: SpaceApiService,
              public spaceService: SpaceService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.setSelectedRoomFloor();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setSelectedRoomFloor() {
    if (!this.utilService.isNullOrUndefined(this.spaceService.selectedRoom.floorRef.id)) {
      this.spaceService.getFloorById(this.spaceService.selectedRoom.floorRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          if (result) {
            this.floor = result;
          }
        });
    }
}

  public refreshDrawing() {
    if (this.spaceService.selectedRoom) {
      this.setSelectedRoomFloor();
    }
  }
}
