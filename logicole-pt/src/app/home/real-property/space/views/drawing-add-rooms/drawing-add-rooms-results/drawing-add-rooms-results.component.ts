import {Component, OnInit} from '@angular/core';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {DrawingService} from '../../../../services/drawing.service';

@Component({
  selector: 'lc-drawing-add-rooms-results',
  templateUrl: './drawing-add-rooms-results.component.html',
  styles: []
})
export class DrawingAddRoomsResultsComponent implements OnInit {

  constructor(public drawingService: DrawingService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {

  }

  public getRoomName(failedRoomNumber: string): string {
    let failedRoomName: string = '';
    for (let i = 0; i < this.drawingService.selectedRoomsToAdd.length; i++) {
      if (this.drawingService.selectedRoomsToAdd[i].identifier === failedRoomNumber) {
        failedRoomName = this.drawingService.selectedRoomsToAdd[i].localName;
      }
    }
    return failedRoomName;
  }

  public goBack() {
    this.stateNavigationService.back();
  }
}
