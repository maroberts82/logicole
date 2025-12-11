import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {OrganizationRef} from '@lc-app-models';

@Component({
  selector: 'lc-organization-ref-list',
  templateUrl: './organization-ref-list.component.html',
})
export class OrganizationRefListComponent implements OnInit {

  @ViewChild('organizationRefDataWrapper', { static: true })
  public dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'organizationRefDataWrapperId',
    title: 'Organizations       ',
    titleIcon: 'fas fa-sitemap',
    paginationSettings: {
      itemsPerPage: 10
    },
    buttonClasses: 'btn-sm float-right btn-primary',
    headerButtons: []
  };

  public get headerTitle() {
    return this.wrapperSettings.title;
  }

  public selectHeaderButton: LcHeaderButton = {
    actionId: 'select',
    text: 'Select',
    icon: 'far fa-check-square',
    tooltipSettings: {
      text: 'Select Organizations',
      placement: 'left',
      ariaLabel: 'Select Organizations'
    }
  };

  @Input() public isEditable: boolean = true;

  @Input()public set inputId(id: string) {
    this.wrapperSettings.id = id;
  }

  @Input()
  public organizationRefs: Array<OrganizationRef> = [];

  @Input()
  public set headerTitle(title: string) {
    this.wrapperSettings.title = title;
  }

  @Output()public selectOrgsEvent: EventEmitter<string> = new EventEmitter<string>();
  @Output()public removeOrgEvent: EventEmitter<{title: string, value: OrganizationRef}> = new EventEmitter<{title: string, value: OrganizationRef}>();

  constructor() { }

  public ngOnInit() {
    this.addHeaderButton(this.selectHeaderButton, this.isEditable);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton, hasPermission: boolean): void {
    if (hasPermission) {
      const headerButtons = this.wrapperSettings.headerButtons;
      if (headerButtons.length < 1) {
        headerButtons.push(lcHeaderButton);
      }
    }
  }

  public selectOrganizations(event) {
    this.selectOrgsEvent.emit(this.headerTitle);
  }

  public deleteOrganizationRef(organizationRef: OrganizationRef) {
    const data = {title: this.headerTitle, value: organizationRef};
    this.removeOrgEvent.emit(data);
  }



}
