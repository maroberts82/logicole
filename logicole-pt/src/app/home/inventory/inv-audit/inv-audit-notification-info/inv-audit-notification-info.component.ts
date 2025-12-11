import {Component, Input, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAudit} from '../models/inv-audit.model';
import {Contact} from '@lc-app-models';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-inv-audit-notification-info',
  templateUrl: './inv-audit-notification-info.component.html',
  styles: []
})
export class InvAuditNotificationInfoComponent implements OnInit {

  @Input() public auditType: string = 'DEFAULT';

  public auditCopy: InvAudit;

  public collapseNotification: boolean = false;
  public confirmingDelete: boolean = false;
  public isNotificationFormEnabled: boolean = true;
  public notificationSectionEditable: boolean = false;
  public loadingNotifications = false;

  constructor(public invAuditsService: InvAuditsService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.auditType === 'COMPLETED' || this.auditType === 'CANCELLED') {
      this.isNotificationFormEnabled = false;
    } else if (this.auditType === 'CREATE') {
      this.notificationSectionEditable = true;
      this.addPerson();
    }

    this.auditCopy = this.utilService.deepCopy(this.invAuditsService.selectedAudit);
  }

  public goToAuditNotificationEditMode() {
    this.auditCopy = this.utilService.deepCopy(this.invAuditsService.selectedAudit);
    if (this.invAuditsService.selectedAudit.notificationContacts && this.invAuditsService.selectedAudit.notificationContacts.length === 0) {
      this.addPerson();
    }
    this.notificationSectionEditable = true;
  }

  public cancelAuditNotificationEdit() {
    this.invAuditsService.selectedAudit.notificationContacts = this.auditCopy.notificationContacts;
    this.notificationSectionEditable = false;
  }

  public notificationFormIsValid() {
    return true;
  }

  public verifyNotificationInformationForm() {
    return true;
  }

  public clearLocations() {
    this.invAuditsService.selectedAudit.notificationContacts = [];
  }

  public addPerson() {
    if (this.invAuditsService.selectedAudit.notificationContacts === undefined) {
      this.clearLocations();
    }
    if (this.invAuditsService.selectedAudit.notificationContacts.length === 0) {
      const newPerson = new Contact();
      this.invAuditsService.selectedAudit.notificationContacts.push(newPerson);
    } else {
      const newPerson = new Contact();
      this.invAuditsService.selectedAudit.notificationContacts.unshift(newPerson);
    }
    this.verifyNotificationInformationForm();
  }

  public removeContact(itemToRemove: Contact) {
    this.invAuditsService.selectedAudit.notificationContacts.splice(this.invAuditsService.selectedAudit.notificationContacts.indexOf(itemToRemove), 1);
  }

  public save() {
    if (this.notificationFormIsValid()) {
      if (this.auditType === 'SCHEDULED') {
        this.invAuditsService.saveAuditNotificationContacts().then(result => {
          this.notificationSectionEditable = false;
          this.notificationService.successMsg('The Physical Inventory Notification Information has been saved');
        });
      } else {
        this.notificationSectionEditable = false;
      }
    } else {
      this.notificationService.warningMsg('There was an issue saving the Physical Inventory Notification information');
    }
  }
}
