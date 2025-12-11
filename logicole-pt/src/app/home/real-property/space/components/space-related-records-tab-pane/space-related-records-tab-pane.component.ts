import {Component, OnInit, ViewChild} from '@angular/core';
import {SpaceAssetsComponent} from './space-assets/space-assets.component';
import {SpaceRequirementsComponent} from './space-requirements/space-requirements.component';
import {SpaceProjectsComponent} from './space-projects/space-projects.component';
import {SpaceWorkOrdersComponent} from './space-work-orders/space-work-orders.component';

@Component({
  selector: 'lc-space-related-records-tab-pane',
  templateUrl: './space-related-records-tab-pane.component.html',
  styles: []
})
export class SpaceRelatedRecordsTabPaneComponent implements OnInit {
  @ViewChild('spaceAssetsComponent') public spaceAssetsComponent: SpaceAssetsComponent;
  @ViewChild('spaceRequirementsComponent') public spaceRequirementsComponent: SpaceRequirementsComponent;
  @ViewChild('spaceProjectsComponent') public spaceProjectsComponent: SpaceProjectsComponent;
  @ViewChild('spaceWorkOrdersComponent') public spaceWorkOrdersComponent: SpaceWorkOrdersComponent;


  constructor() {
  }

  public ngOnInit() {
  }

  public refreshRelatedRecords() {
    if (this.spaceAssetsComponent) {
      this.spaceAssetsComponent.loadAssets();
    }
    if (this.spaceRequirementsComponent) {
      this.spaceRequirementsComponent.loadRoomRequirements();
    }
    if (this.spaceProjectsComponent) {
      this.spaceProjectsComponent.loadRoomProjects();
    }
    if (this.spaceWorkOrdersComponent) {
      this.spaceWorkOrdersComponent.loadRoomWorkOrders();
    }
  }
}
