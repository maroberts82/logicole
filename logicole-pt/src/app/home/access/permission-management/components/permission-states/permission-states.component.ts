import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {PermissionDetailed} from '../../../../../models/permission-detailed.model';
import {PermissionApiService} from '../../services/permission-api.service';
import {UtilService} from '../../../../../services/util.service';
import {PermState} from '../../../../../models/perm-state.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-permission-states',
  templateUrl: './permission-states.component.html'
})
export class PermissionStatesComponent implements OnInit, OnDestroy {

  @Input() public permission: PermissionDetailed;

  public newPermission: boolean;
  public isShowAllSelectedStates: boolean = false;
  private allWrappedStates: any[] = [];
  public stateFilter: string = '';
  public editStates: boolean = false;
  public noStates: boolean;
  public isStateRefsFound: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService, private notificationService: NotificationService,
              private permissionService: PermissionApiService, private utilService: UtilService) {
  }

  public ngOnInit() {
    this.newPermission = this.permission.id === null || this.permission.id === '';
    this.loadData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData() {
    this.permissionService.getStates()
      .pipe(takeUntil(this.destroy$))
      .subscribe(states => {
        if (!this.utilService.isArrayNullOrEmpty(this.permission.stateRefs)) {
          this.isStateRefsFound = true;
        }

        this.allWrappedStates = this.utilService.sortByName(states, 'name').map(state => {
          return {
            selected: false,
            value: state
          };
        });
        this.showAllStates();
      });
  }

  public showSelectedStates(): void {
    this.isShowAllSelectedStates = false;
  }

  public showAllStates(): void {
    this.isShowAllSelectedStates = true;
  }

  public getStates(): any[] {
    let states;
    if (this.isShowAllSelectedStates) {
      states = this.allWrappedStates;
    } else {
      states = this.allWrappedStates.filter(stateWrapper => stateWrapper.selected);
    }

    if (this.stateFilter) {
      return this.getFilteredStates(states);
    } else {
      this.noStates = states.length === 0;
      return states;
    }
  }

  private getFilteredStates(states): any[] {
    const filteredStates = states.filter(stateWrapper => stateWrapper.value.name.toUpperCase().includes(this.stateFilter.toUpperCase()));
    this.noStates = filteredStates.length === 0;
    return filteredStates;
  }

  public trackByStateId(index: number, stateWrapper: any): any {
    return stateWrapper.value.id;
  }

  public getSelectedStates(): PermState[] {
    return this.allWrappedStates.filter(wrappedState => wrappedState.selected)
      .map(wrappedState => wrappedState.value);
  }


  public editPermissionStates(): void {
    this.editStates = true;
    if (this.isStateRefsFound) {
      this.permission.stateRefs.forEach(state => {
        this.allWrappedStates.find(wrappedState => wrappedState.value.id === state.id).selected = true;
      });
    }
  }

  public submitStates(): void {
    this.editStates = false;
    const permissionUpdate: PermissionDetailed = this.utilService.deepCopy(this.permission);
    permissionUpdate.stateRefs = this.allWrappedStates.filter(state => state.selected).map(editState => editState.value);
    this.permissionService.savePermissionStates(permissionUpdate)
      .pipe(takeUntil(this.destroy$))
      .subscribe(permission => {
        this.permission = permission;
        this.editStates = false;
        this.notificationService.successMsg('States saved successfully.');
        this.loadData();
      });
  }

  public cancelEditStates(): void {
    this.editStates = false;
  }

}
