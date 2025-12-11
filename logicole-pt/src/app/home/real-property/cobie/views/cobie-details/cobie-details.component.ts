import {Component, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '@lc-services/*';
import {Transition} from '@uirouter/core';
import {COBieFileImport} from '../../models/cobie-file-import.model';
import {COBieContactComponent} from '../../components/cobie-contact/cobie-contact.component';
import {COBieFloorComponent} from '../../components/cobie-floor/cobie-floor.component';
import {COBieSpaceComponent} from '../../components/cobie-space/cobie-space.component';
import {COBieZoneComponent} from '../../components/cobie-zone/cobie-zone.component';
import {COBieEquipmentComponent} from '../../components/cobie-equipment/cobie-equipment.component';
import {COBieAttributeComponent} from '../../components/cobie-attribute/cobie-attribute.component';

@Component({
  selector: 'lc-cobie-details',
  templateUrl: './cobie-details.component.html'
})
export class COBieDetailsComponent implements OnInit {

  @ViewChild('cobieContactComponent') public cobieContactComponent: COBieContactComponent;
  @ViewChild('cobieFloorComponent') public cobieFloorComponent: COBieFloorComponent;
  @ViewChild('cobieSpaceComponent') public cobieSpaceComponent: COBieSpaceComponent;
  @ViewChild('cobieZoneComponent') public cobieZoneComponent: COBieZoneComponent;
  @ViewChild('cobieEquipmentComponent') public cobieEquipmentComponent: COBieEquipmentComponent;
  @ViewChild('cobieAttributeComponent') public cobieAttributeComponent: COBieAttributeComponent;


  public cobieFileImport: COBieFileImport;

  constructor(private stateNavigationService: StateNavigationService,
              private transition: Transition) {
  }

  public ngOnInit() {
    if (this.transition.params() && this.transition.params().cobieFileImport) {
      this.cobieFileImport = this.transition.params().cobieFileImport;
    }
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public setEditing(isEditing: boolean): void {
    this.cobieContactComponent.setEditing(isEditing);
    this.cobieFloorComponent.setEditing(isEditing);
    this.cobieSpaceComponent.setEditing(isEditing);
    this.cobieZoneComponent.setEditing(isEditing);
    this.cobieEquipmentComponent.setEditing(isEditing);
    this.cobieAttributeComponent.setEditing(isEditing);
  }
}
