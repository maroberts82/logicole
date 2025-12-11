import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {MessageBoxConfiguration, PermState} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {PermissionApiService} from '../../services/permission-api.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-states',
  templateUrl: './states.component.html'
})
export class StatesComponent implements OnInit, OnDestroy {

  public functionalAreaOptions: Array<string> = [];

  public stateEdit: PermState = new PermState();
  private selectedState: PermState = null;
  private stateToDelete: PermState = null;

  public stateJson: string = '';
  public showJson: boolean = false;

  public showStateCard: boolean = false;
  public newState: boolean;
  public title: string;
  public statePermissions: string;

  public states: PermState[] = [];

  @ViewChild('newStateForm') public newStateForm: NgForm;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('stateWrapper', {static: true})
  public stateWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'stateWrapper',
    title: 'States',
    filterSettings: {
      fields: [
        'name',
        'functionalArea'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'functionalArea', label: 'Functional Area'},
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(
    private logger: LoggerService,
    private notificationService: NotificationService,
    private permissionService: PermissionApiService,
    private utilService: UtilService) {
  }

  public ngOnInit() {
    this.loadStates();
    this.loadFunctionalAreaOptions();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadStates() {
    this.permissionService.getStates()
      .pipe(takeUntil(this.destroy$))
      .subscribe(states => {
        this.states = states;
        this.stateWrapperComponent.populateDataList(this.states);
      });
  }

  public goToStateDetails(state: PermState) {
    this.stateEdit = new PermState(state);
    this.newState = false;
    this.title = 'State';
    this.stateJson = JSON.stringify(this.stateEdit, null, 4);
    this.showStateCard = true;
    this.permissionService.getPermNamesByState(this.stateEdit.name)
      .pipe(takeUntil(this.destroy$))
      .subscribe(permissions => {
        this.statePermissions = permissions.toString().split(',').join(', ');
      });
  }

  public submit(): void {
    const stateCreate: any = Object.assign({}, this.stateEdit);
    if (this.newStateForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newStateForm));
    } else {
      if (!this.checkNameFormat(stateCreate.name)) {
        this.notificationService.errorMsg('Invalid name format. Must only contain alphanumeric characters and periods.');
      } else {
        if (this.newState) {
          stateCreate.id = null;
          this.createState(stateCreate);
        } else {
          this.selectedState = stateCreate;
          this.saveState(stateCreate);
        }
      }
    }
  }

  public createState(stateCreate: PermState): void {
    this.permissionService.checkDuplicateState(stateCreate.name)
      .pipe(takeUntil(this.destroy$))
      .subscribe(stateExist => {
        if (!stateExist) {
          this.permissionService.createState(stateCreate)
            .pipe(takeUntil(this.destroy$))
            .subscribe(state => {
              this.showStateCard = false;
              this.loadStates();
              this.notificationService.successMsg('State was successfully created.');
            }, error => {
              this.logger.error(`Error creating state:${JSON.stringify(error)}`);
              this.notificationService.errorMsg('Error creating state.');
            });
        } else {
          this.notificationService.errorMsg('Duplicate state name.', 'Error creating state');
        }
      });
  }

  private saveState(stateSave: PermState): void {
    this.permissionService.checkDuplicateState(stateSave.name)
      .pipe(takeUntil(this.destroy$))
      .subscribe(stateExist => {
        if (!stateExist || stateSave.name === this.selectedState.name) {
          this.permissionService.saveState(stateSave)
            .pipe(takeUntil(this.destroy$))
            .subscribe(state => {
              this.showStateCard = false;
              this.selectedState = state;
              this.loadStates();
              this.notificationService.successMsg('State was successfully saved.');
            }, error => {
              this.logger.error(`Error saving changes to state:${JSON.stringify(error)}`);
              this.notificationService.errorMsg('Error saving changes to state.');
            });
        } else {
          this.notificationService.errorMsg('Duplicate state name.', 'Error saving state');
        }
      });
  }

  public deleteState(value): void {
    if (value === 'Yes') {
      this.permissionService.deleteState(this.stateToDelete.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(state => {
          this.showStateCard = false;
          this.loadStates();
          this.notificationService.successMsg('State was successfully deleted.');
        });
    }
  }

  private checkNameFormat(stateName: string) {
    const stateNameChars = new RegExp('[^A-Za-z0-9\.]');
    const statePattern = new RegExp('^[a-zA-Z0-9.]*');
    let testReturn = stateNameChars.test(stateName);

    if (testReturn) {
      return false;
    } else {
      const strArr = stateName.split('.');
      for (const str of strArr) {
        if (str.length === 0) {
          return false;
        } else {
          testReturn = statePattern.test(str);
          if (!testReturn) {
            return false;
          }
        }
      }
    }

    return true;
  }

  public toggleJson(): void {
    this.showJson = !this.showJson;
  }

  public setupNewState(): void {
    this.newState = true;
    this.title = 'New State';
    this.stateEdit = new PermState();
    this.stateJson = null;
    this.showStateCard = true;
  }

  public cancel(): void {
    this.showStateCard = false;
  }

  public prepareForDelete() {
    this.stateToDelete = this.stateEdit;
    this.messageBox.showDialog();
  }

  private loadFunctionalAreaOptions() {
    this.permissionService.loadFunctionalAreaOptions()
      .pipe(takeUntil(this.destroy$))
      .subscribe(area => this.functionalAreaOptions = area);
  }

  public stateDataDisplayUpdated(data: any): void {
    this.states = data.length ? data : [];
  }

  public trackStates(index: number, state: PermState) {
    return state.id;
  }
}
