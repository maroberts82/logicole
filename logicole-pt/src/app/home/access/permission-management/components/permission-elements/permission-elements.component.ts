import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {PermissionDetailed} from '../../../../../models/permission-detailed.model';
import {PermissionApiService} from '../../services/permission-api.service';
import {UtilService} from '../../../../../services/util.service';
import {PermElement} from '../../../../../models/perm-element.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-permission-elements',
  templateUrl: './permission-elements.component.html'
})
export class PermissionElementsComponent implements OnInit, OnDestroy {

  @Input() public permission: PermissionDetailed;

  public newPermission: boolean;
  public isShowAllSelected: boolean = false;
  private allWrappedElements: any[] = [];
  public elementFilter: string = '';
  public editElements: boolean = false;
  public noElements: boolean;
  public isElementRefsFound: boolean = false;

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
    this.permissionService.getElements()
      .pipe(takeUntil(this.destroy$))
      .subscribe(elements => {
        if (!this.utilService.isArrayNullOrEmpty(this.permission.elementRefs)) {
          this.isElementRefsFound = true;
        }

        this.allWrappedElements = this.utilService.sortByName(elements, 'name').map(element => {
          return {
            selected: false,
            value: element
          };
        });

        this.showAllElements();
      });
  }

  public showSelectedElements(): void {
    this.isShowAllSelected = false;
  }

  public showAllElements(): void {
    this.isShowAllSelected = true;
  }

  public getElements(): any[] {
    let elements;
    if (this.isShowAllSelected) {
      elements = this.allWrappedElements;
    } else {
      elements = this.allWrappedElements.filter(elementWrapper => elementWrapper.selected);
    }

    if (this.elementFilter) {
      return this.getFilteredElements(elements);
    } else {
      this.noElements = elements.length === 0;
      return elements;
    }
  }

  private getFilteredElements(elements): any[] {
    const filteredElements = elements.filter(elementWrapper => elementWrapper.value.name.toUpperCase().includes(this.elementFilter.toUpperCase()));
    this.noElements = filteredElements.length === 0;
    return filteredElements;
  }

  public trackByElementId(index: number, elementWrapper: any): any {
    return elementWrapper.value.id;
  }

  public getSelectedElements(): PermElement[] {
    return this.allWrappedElements.filter(wrappedElement => wrappedElement.selected)
      .map(wrappedElement => wrappedElement.value);
  }

  public editPermissionElements(): void {
    this.editElements = true;
    if (this.isElementRefsFound) {
      this.permission.elementRefs.forEach(element => {
        this.allWrappedElements.find(wrappedElement => wrappedElement.value.id === element.id).selected = true;
      });
    }
  }

  public submitElements(): void {
    this.editElements = false;
    const permissionUpdate: PermissionDetailed = this.utilService.deepCopy(this.permission);
    permissionUpdate.elementRefs = this.allWrappedElements.filter(element => element.selected).map(editElement => editElement.value);
    this.permissionService.savePermissionElements(permissionUpdate)
      .pipe(takeUntil(this.destroy$))
      .subscribe(permission => {
        this.permission = permission;
        this.editElements = false;
        this.notificationService.successMsg('Elements saved successfully.');
        this.loadData();
      });
  }

  public cancelEditElements(): void {
    this.editElements = false;
  }
}
