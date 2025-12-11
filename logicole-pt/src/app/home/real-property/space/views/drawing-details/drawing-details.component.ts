import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {DrawingService} from '../../../services/drawing.service';
import {StateNavigationService} from '@lc-services/*';
import {PermissionService} from 'app/services/permission.service';
import {DrawingDetailsPaneComponent} from './components/drawing-details-pane/drawing-details-pane.component';

@Component({
  selector: 'lc-drawing-details',
  templateUrl: './drawing-details.component.html'
})
export class DrawingDetailsComponent implements OnInit {

  @ViewChild('drawingDetailsPaneComponent') public drawingDetailsPaneComponent: DrawingDetailsPaneComponent;

    @Input() public newDrawing: boolean = false;
    public userCanEditHeader: boolean = true;

    constructor(public drawingService: DrawingService,
        public stateNavigationService: StateNavigationService,
        public permissionService: PermissionService) { }

    public ngOnInit() {
        this.userCanEditHeader = this.permissionService.checkElements('real-property-drawing-header-update');
    }

    public goBack(): void {
        this.stateNavigationService.back();
    }

    public scrollToTop(): void {
        window.scrollTo(0, 0);
    }

    public loadDrawing(): void {
      if (!this.drawingDetailsPaneComponent.floorPlanViewerComponent.floorPlanSvg.drawingControl.isInitialized) {
        this.drawingDetailsPaneComponent.floorPlanViewerComponent.loadDrawing();
      }
    }
}
