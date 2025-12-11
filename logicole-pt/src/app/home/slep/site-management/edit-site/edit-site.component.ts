import {Component, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {BsModalRef, BsModalService} from 'ngx-bootstrap/modal';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepApiService} from '../../services/slep-api.service';
import {SiteManagementApiService} from '../services/site-management-api.service';
import {SlepSite} from '../../models/slep-site';
import {LcSlepModalComponent} from '../../components/lc-slep-modal/lc-slep-modal.component';
import {SlepUnsavedChangesService} from '../../services/slep-unsaved-changes.service';
import {UtilService} from '../../../../services/util.service';
import {Transition} from '@uirouter/core';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'app-edit-site',
  templateUrl: './edit-site.component.html'
})
export class EditSiteComponent implements OnInit {
  @ViewChild('editSiteForm') public editSiteForm: NgForm;

  private transitionParams: any;

  public submitting: boolean = false;
  public formHasUnsavedChanges: boolean = false;

  public slepSite: SlepSite = new SlepSite();
  public slepSiteBeforeEdit: SlepSite = new SlepSite();
  private unsavedChangesModal: BsModalRef;

  constructor(private loggerService: LoggerService,
              private modalService: BsModalService,
              private notificationService: NotificationService,
              private siteManagementApiService: SiteManagementApiService,
              public slepApiService: SlepApiService,
              private slepUnsavedChangesService: SlepUnsavedChangesService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService,
              private transition: Transition) {
  }

  public ngOnInit(): void {

    this.transitionParams = this.transition.params();
    const slepSite = this.transitionParams.slepSite;

    if (slepSite) {
      this.siteManagementApiService.getDoDAACList([], [slepSite.dodaacId], []).subscribe(
        result => {
          this.slepSite = result[0];
          this.slepSiteBeforeEdit = Object.assign({}, result[0]);
        });
    }
  }

  public goToSiteManagement(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_SITE_MANAGEMENT, null, true);
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public detectIfFieldChanged(fieldName: string): void {
    if (this.slepSiteBeforeEdit) {
      const control = this.editSiteForm.form.controls[fieldName];

      if (control != null) {
        const origValue = this.slepSiteBeforeEdit[fieldName];
        const newValue = this.slepSite[fieldName];

        if (origValue === newValue) {
          control.markAsPristine();
          this.formHasUnsavedChanges = this.slepUnsavedChangesService.checkForUnsavedEdits(this.editSiteForm.form.controls);
        } else {
          if ((origValue == null || origValue === '') && (newValue == null || newValue === '')) {
            control.markAsPristine();
            this.formHasUnsavedChanges = this.slepUnsavedChangesService.checkForUnsavedEdits(this.editSiteForm.form.controls);
          } else {
            control.markAsDirty();
            this.formHasUnsavedChanges = true;
          }
        }
      }
    }
  }

  public openUnsavedChangesModal(action: string): void {
    if (this.formHasUnsavedChanges) {
      const initialState = {
        title: 'Unsaved Changes Confirmation',
        body: 'You have unsaved changes. Are you sure you want to continue?',
        buttons: [
          {
            action: action,
            text: 'OK',
            class: 'btn btn-primary'
          },
          {
            action: action,
            text: 'Cancel',
            class: 'btn btn-default'
          }
        ],
        parent: this
      };
      this.unsavedChangesModal = this.modalService.show(LcSlepModalComponent, {initialState});
    } else {
      if (action === 'Back') {
        this.goToSiteManagement();
      }
    }
  }

  public lcModalButtonClicked(action: string, title: string): void {
    this.unsavedChangesModal.hide();

    if (action === 'Back') {
      if (title === 'OK') {
        this.goToSiteManagement();
      }
    }
  }

  public submit(): void {
    this.submitting = true;

    if (this.isEditSiteFormValid()) {
      this.editSite();
    } else {
      this.submitting = false;
    }
  }

  private isEditSiteFormValid(): boolean {
    let isValid: boolean = false;
    const errorMessage = this.utilService.getFormValidationError(this.editSiteForm);

    if (errorMessage != null) {
      this.notificationService.errorMsgWithHtml(errorMessage);
    } else {
      isValid = true;
    }

    return isValid;
  }

  private editSite(): void {
    this.siteManagementApiService.editSite(this.slepSite).subscribe(() => {
      this.notificationService.successMsg('Edited Site has been submitted.');
      this.submitting = false;

      // Set form fields back to pristine
      this.slepSiteBeforeEdit = Object.assign({}, this.slepSite);
      Object.keys(this.editSiteForm.controls).forEach(control => {
        this.detectIfFieldChanged(control);
      });
    }, () => {
      this.submitting = false;
    });
  }
}
