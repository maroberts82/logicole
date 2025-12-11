import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {Project} from '../../../../models/project.model';
import {ProjectImpact} from '../../../../models/project-impact.model';
import {takeUntil, tap} from 'rxjs/operators';
import {ProjectService} from '../../../../../services/project.service';
import {UtilService} from '../../../../../../../services/util.service';
import {ProjectImpactOccupant} from '../../../../models/project-impact-occupant.model';
import {NgForm} from '@angular/forms';
import {Occupant} from '../../../../../space/models/occupant.model';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {SelectOption} from '../../../../../../../models/select-option.model';
import {OccupantRef} from '../../../../../space/models/occupant-ref.model';

@Component({
  selector: 'lc-project-impact-occupants',
  templateUrl: './project-impact-occupants.component.html'
})
export class ProjectImpactOccupantsComponent implements OnInit, OnChanges, OnDestroy {
  private _isEditing: boolean;

  @Input() public project: Project;
  @Input() public impact: ProjectImpact;

  @Input() get isEditing(): boolean {
    return this._isEditing;
  }

  set isEditing(value: boolean) {
    this._isEditing = value;
  }

  @ViewChild('impactEditOccupantsForm', {static: true}) public impactEditOccupantsForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loadingDepartments: boolean = false;
  public occupantList: Occupant[] = [];
  public departmentList: SelectOption[] = [];

  constructor(private projectService: ProjectService,
              private spaceApiService: SpaceApiService,
              public utilService: UtilService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.loadOccupants();
    }
    if (changes && changes.isEditing) {
      this.loadDepartmentOptions();
    }
  }

  public ngOnInit(): void {
    this.loadOccupants();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onNew(): void {
    if (this.utilService.isNullOrEmpty(this.impact.impactOccupantList)) {
      this.impact.impactOccupantList = [];
    }

    let newImpactOccupantList: ProjectImpactOccupant[];
    newImpactOccupantList = this.utilService.deepCopy(this.impact.impactOccupantList);
    const newImpactOccupant = new ProjectImpactOccupant();
    newImpactOccupantList.splice(0, 0, newImpactOccupant);
    this.impact.impactOccupantList = this.utilService.deepCopy(newImpactOccupantList);
  }

  public onRemove(i: number): void {
    if (!this.utilService.isNullOrEmpty(this.impact.impactOccupantList[i])) {
      this.impact.impactOccupantList.splice(i, 1);
    }
  }

  public occupantDepartmentChanged(event, index: number): void {
    this.impact.impactOccupantList[index].occupantRef = null;
    this.impact.impactOccupantList[index].selectedService = null;

    this.loadCustomerOptions(this.impact.impactOccupantList[index]);
  }

  public occupantServiceChanged(selectedService: SelectOption, index: number): void {
    if (selectedService) {
      const service: Occupant = this.occupantList.find(occupant => occupant.customerId === selectedService.value);
      if (service) {
        this.impact.impactOccupantList[index].occupantRef = new OccupantRef({
            customerId: service.customerId,
            customerName: service.customerName,
            departmentId: service.departmentId,
            departmentName: service.departmentName,
            hashValue: 0,
            id: service.id,
            meprsCode: service.meprsCode,
            siteDodaac: service.siteDodaac
          }
        );
      }
    } else {
      this.impact.impactOccupantList[index].occupantRef = null;
    }
  }

  private loadOccupants(): void {
    if (this.impact) {
      this.impact.impactOccupantList.forEach(impactOccupant => {
        impactOccupant.selectedDepartment = {
          text: impactOccupant.occupantRef.departmentId + ' - ' + impactOccupant.occupantRef.departmentName,
          value: impactOccupant.occupantRef.departmentId
        };
        impactOccupant.selectedService = {
          text: impactOccupant.occupantRef.customerId + ' - ' + impactOccupant.occupantRef.customerName,
          value: impactOccupant.occupantRef.customerId
        };
      });
    }
  }

  private loadDepartmentOptions(): void {
    this.loadingDepartments = true;
    this.departmentList = [];

    this.spaceApiService.getActiveOccupantsBySite(this.project.siteRef.id)
      .pipe(
        tap(() => this.loadingDepartments = false),
        takeUntil(this.destroy$))
      .subscribe(occupants => {
        this.occupantList = occupants;

        this.departmentList = this.utilService.sortByName(
          occupants
            .filter((
              occupant, i, occupants) => occupants.map(occupant => occupant.departmentId).indexOf(occupant.departmentId) === i
            )
            .map(occupant => ({
              text: occupant.departmentId + ' - ' + occupant.departmentName,
              value: occupant.departmentId
            }) as SelectOption), 'text'
        );

        for (let i: number = 0; i < this.impact.impactOccupantList.length; i++) {
          this.loadCustomerOptions(this.impact.impactOccupantList[i]);
        }
      });
  }

  private loadCustomerOptions(impactOccupant: ProjectImpactOccupant): void {

    impactOccupant.serviceList = this.utilService.sortByName(
      this.occupantList
        .filter(occupant => occupant.departmentId === impactOccupant.selectedDepartment.value)
        .filter((
          occupant, i, occupants) => occupants.map(occupant => occupant.customerId).indexOf(occupant.customerId) === i
        )
        .map(occupant => ({
          text: occupant.customerId + ' - ' + occupant.customerName,
          value: occupant.customerId
        }) as SelectOption), 'text'
    );
  }
}
