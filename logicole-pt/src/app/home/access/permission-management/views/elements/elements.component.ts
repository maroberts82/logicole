import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {PermissionApiService} from '../../services/permission-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, PermElement} from '@lc-app-models';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-elements',
  templateUrl: './elements.component.html'
})
export class ElementsComponent implements OnInit, OnDestroy {

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionApiService,
              private logger: LoggerService,
              private utilService: UtilService) {
  }

  public elementEdit: PermElement = new PermElement();
  public newElement: boolean;
  public title: string;
  public elementJson: String = '';
  public showElementCard: boolean = false;
  public showJson: Boolean = false;
  private selectedElement: PermElement = null;
  public elements: PermElement[] = [];
  public functionalAreaOptions: string[] = [];
  private elementExist: Boolean = false;
  public elementPermissions: string;
  private elementToDelete: PermElement = null;

  @ViewChild('newElementForm') public newElementForm: NgForm;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('elementWrapper', {static: true})
  public elementWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'elementWrapper',
    title: 'Elements',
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
      itemsPerPage: 25
    }
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public ngOnInit(): void {
    this.loadElements();
    this.loadFunctionalAreaOptions();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public submit(): void {
    const elementCreate: any = Object.assign({}, this.elementEdit);
    if (this.newElementForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newElementForm));
    } else {
      if (!this.checkNameFormat(elementCreate.name)) {
        this.notificationService.errorMsg('Invalid name format. Must be camelCase separated by dashes.');
      } else {
        if (this.newElement) {
          elementCreate.id = null;
          this.createElement(elementCreate);
        } else {
          this.selectedElement = elementCreate;
          this.saveElement(elementCreate);
        }
      }
    }
  }

  private createElement(elementCreate: PermElement): void {
    this.permissionService.checkDuplicateElement(elementCreate.name)
      .pipe(takeUntil(this.destroy$))
      .subscribe(elementExist => {
        if (!elementExist) {
          this.permissionService.createElement(elementCreate)
            .pipe(takeUntil(this.destroy$))
            .subscribe(element => {
              this.showElementCard = false;
              this.clearElement();
              this.loadElements();
              this.notificationService.successMsg('Element was successfully created.');
            }, error => {
              this.logger.error(`Error creating element:${JSON.stringify(error)}`);
              this.notificationService.errorMsg('Error creating element.');
            });
        } else {
          this.notificationService.errorMsg('Duplicate element name.', 'Error creating element. ');
        }
      });
  }

  private saveElement(elementSave: PermElement): void {
    this.permissionService.checkDuplicateElement(elementSave.name)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.elementExist = result.data;
        if (this.elementExist === false || elementSave.name === this.selectedElement.name) {
          this.permissionService.saveElement(elementSave)
            .pipe(takeUntil(this.destroy$))
            .subscribe(element => {
              this.showElementCard = false;
              this.selectedElement = element;
              this.loadElements();
              this.notificationService.successMsg('Element was successfully saved.');
            }, error => {
              this.logger.error(`Error saving changes to element:${JSON.stringify(error)}`);
              this.notificationService.errorMsg('Error saving changes to element.');
            });
        } else {
          this.logger.error('Duplicate element name');
          this.notificationService.errorMsg('Error saving element. Duplicate element name.');
        }
      });
  }

  private checkNameFormat(elementName: string): boolean {
    const elementNameChars = new RegExp('[^A-Za-z0-9\-]');
    const elementPattern = new RegExp('^[a-z][A-Za-z0-9]*');
    let testReturn = elementNameChars.test(elementName);

    if (testReturn) {
      return false;
    } else {
      const strArr = elementName.split('-');
      for (const str of strArr) {
        if (str.length === 0) {
          return false;
        } else {
          testReturn = elementPattern.test(str);
          if (!testReturn) {
            return false;
          }
        }
      }
    }

    return true;
  }

  public setupNewElement(): void {
    this.newElement = true;
    this.title = 'New Element';
    this.elementEdit = new PermElement();
    this.elementJson = null;
    this.showElementCard = true;
  }

  public toggleJson(): void {
    this.showJson = !this.showJson;
  }

  public cancel(): void {
    this.showElementCard = false;
  }

  public goToElementDetails(element: PermElement) {
    this.elementEdit = new PermElement(element);
    this.newElement = false;
    this.title = 'Element';
    this.elementJson = JSON.stringify(this.elementEdit, null, 4);
    this.showElementCard = true;
    this.permissionService.getPermNamesByElement(this.elementEdit.name)
      .pipe(takeUntil(this.destroy$))
      .subscribe(permissions => {
        this.elementPermissions = permissions.toString().split(',').join(', ');
      });
  }

  private loadElements(): void {
    this.permissionService.getElements()
      .pipe(takeUntil(this.destroy$))
      .subscribe(elements => {
        this.elements = elements;
        this.elementWrapperComponent.populateDataList(this.elements);
      });
  }

  private loadFunctionalAreaOptions(): void {
    this.permissionService.loadFunctionalAreaOptions()
      .pipe(takeUntil(this.destroy$))
      .subscribe(area => this.functionalAreaOptions = area);
  }

  private clearElement(): void {
    this.elementEdit = new PermElement();
    this.selectedElement = null;
    this.elementJson = '';
    this.showJson = false;
  }

  public prepareForDelete() {
    this.elementToDelete = this.elementEdit;
    this.messageBox.showDialog();
  }

  public deleteElement(value): void {
    if (value === 'Yes') {
      this.permissionService.deleteElement(this.elementToDelete.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(element => {
          this.showElementCard = false;
          this.loadElements();
          this.notificationService.successMsg('Element was successfully deleted.');
        });
    }
  }

  public elementDataDisplayUpdated(data: any): void {
    this.elements = data.length ? data : [];
  }

  public trackElements(index: number, element: PermElement) {
    return element.id;
  }
}
