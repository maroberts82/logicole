import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {Project} from '../../../../models/project.model';
import {ProjectImpact} from '../../../../models/project-impact.model';
import {ImpactArea} from '../../../../../../work-orders/models/impact-area.model';
import {ProjectImpactArea} from '../../../../models/project-impact-area.model';
import {ProjectService} from '../../../../../services/project.service';
import {takeUntil} from 'rxjs/operators';
import {ZoneRef} from '../../../../../space/models/zone-ref.model';
import {UtilService} from '../../../../../../../services/util.service';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-project-impact-zones',
  templateUrl: './project-impact-zones.component.html'
})
export class ProjectImpactZonesComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public isEditing: boolean;
  @Input() public project: Project;
  @Input() public impact: ProjectImpact;

  @ViewChild('impactEditZonesForm', {static: true}) public impactEditZonesForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public zoneRefs: ZoneRef[] = [];

  constructor(public projectService: ProjectService,
              public utilService: UtilService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.loadZoneRefs();
    }
  }

  public ngOnInit() {
    this.loadZoneRefs();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadZoneRefs() {
    if (!this.utilService.isNullOrEmpty(this.project)) {
      const facilityIds: string[] = this.projectService.getProjectFacilityIds(this.project);
      this.projectService.getZoneRefsByFacilityIds(facilityIds)
        .pipe(takeUntil(this.destroy$))
        .subscribe(zoneRefs => {
          this.zoneRefs = zoneRefs;
        });
      this.utilService.sortByName(this.zoneRefs, 'name');
    }
  }

  public zoneValueChange(impactArea: ImpactArea, selectedZoneRef: ZoneRef): void {
    impactArea.zoneRef = this.zoneRefs.find(zoneRef => zoneRef.id === selectedZoneRef.id);
  }

  public onNew(): void {
    if (this.utilService.isNullOrEmpty(this.impact.impactAreaList)) {
      this.impact.impactAreaList = [];
    }

    let newImpactAreaList: ProjectImpactArea[];
    newImpactAreaList = this.utilService.deepCopy(this.impact.impactAreaList);
    const newImpactArea = new ProjectImpactArea();
    newImpactAreaList.splice(0, 0, newImpactArea);
    this.impact.impactAreaList = this.utilService.deepCopy(newImpactAreaList);
  }

  public onRemove(index: number): void {
    this.impact.impactAreaList.splice(index, 1);
  }
}
