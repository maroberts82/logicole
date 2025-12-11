import {Component, OnInit, Input, QueryList, ViewChildren, OnDestroy} from '@angular/core';
import {UserRequestManagementService} from '../../services/user-request-management.service';
import {UserRequirement} from '../../../models/user-requirement.model';
import {UserRequestRequirementsService} from '../../services/user-request-requirements.service';
import {LoginService} from '../../../../../services/core';
import {RequirementReviewAndAcknowledgeComponent} from './requirement-review-and-acknowledge/requirement-review-and-acknowledge.component';
import {RequirementFileUploadComponent} from './requirement-file-upload/requirement-file-upload.component';
import {RequirementDocumentCompletionComponent} from './requirement-document-completion/requirement-document-completion.component';
import {takeUntil} from 'rxjs/operators';
import {UserRequestApiService} from '../../services/user-request-api.service';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-user-request-requirements',
  templateUrl: './user-request-requirements.component.html'
})
export class UserRequestRequirementsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public candidateMode: boolean;
  @Input() public currentUserIsThePrimaryAccessManager: boolean;

  @ViewChildren(RequirementReviewAndAcknowledgeComponent)
  public requirementReviewAndAcknowledgeComponent: QueryList<RequirementReviewAndAcknowledgeComponent>;
  @ViewChildren(RequirementFileUploadComponent)
  public requirementFileUploadComponent: QueryList<RequirementFileUploadComponent>;
  @ViewChildren(RequirementDocumentCompletionComponent)
  public requirementDocumentCompletionComponent: QueryList<RequirementDocumentCompletionComponent>;

  constructor(private loginService: LoginService,
              private userRequestApiService: UserRequestApiService,
              public userRequestManagementService: UserRequestManagementService,
              public userRequestRequirementsService: UserRequestRequirementsService,
              private utilService: UtilService) { }

  public ngOnInit() {
    if (this.userRequestManagementService.maxFileSize == null
      || this.userRequestManagementService.maxFileSize === 0) {
      this.userRequestApiService.getMaxUploadSize()
        .pipe(takeUntil(this.destroy$))
        .subscribe((size: number) => {
          this.userRequestManagementService.maxFileSize = size;
        });
    }
    if (this.utilService.isArrayNullOrEmpty(this.userRequestManagementService.documentTypes)) {
      this.userRequestApiService.getDocumentTypes()
        .pipe(takeUntil(this.destroy$))
        .subscribe((docTypes: string[]) => {
          this.userRequestManagementService.documentTypes = docTypes;
        });
    }
    this.userRequestRequirementsService.editingAnyRequirement = false;
  }

  public canAddNewRequirement(): boolean {
    return this.userRequestManagementService.userRequest == null ? false : this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.CANCELLED_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.USER_DECLINED_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.APPROVED_BY_ACCESS_MANAGER_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.ACTIVATED_LABEL
      && this.userRequestRequirementsService.isCurrentUserAParticipant();
  }

  public addReviewAcknowledgeRequirement() {
    const newRequirement: UserRequirement = new UserRequirement();
    newRequirement.requirementType = this.userRequestRequirementsService.REQUIREMENT_TYPE_TEXT_ACKNOWLEDGEMENT;
    newRequirement.instructions = 'Please review the text, contents of the url, or attached file and then acknowledge that you have reviewed it.';
    newRequirement.acknowledgementContentType = this.userRequestRequirementsService.REQUIREMENT_CONTENT_TEXT;
    newRequirement.status = this.userRequestRequirementsService.REQUIREMENT_PENDING_COMPLETION;
    newRequirement.requiringParty.userProfileRef.fullName = this.loginService.getCurrentUser().profile.lastName + ', ' + this.loginService.getCurrentUser().profile.firstName;

    if (this.userRequestManagementService.userRequest.requirements == null) {
      this.userRequestManagementService.userRequest.requirements = [];
    }
    this.userRequestManagementService.userRequest.requirements.unshift(newRequirement);
  }

  public addDocumentCompletionRequirement() {
    const newRequirement: UserRequirement = new UserRequirement();
    newRequirement.requirementType = this.userRequestRequirementsService.REQUIREMENT_TYPE_DOCUMENT_COMPLETION;
    newRequirement.instructions = 'Please download the attached file, complete it, and then upload your completed file.';
    newRequirement.acknowledgementContentType = this.userRequestRequirementsService.REQUIREMENT_CONTENT_TEXT;
    newRequirement.status = this.userRequestRequirementsService.REQUIREMENT_PENDING_COMPLETION;
    newRequirement.requiringParty.userProfileRef.fullName = this.loginService.getCurrentUser().profile.lastName + ', ' + this.loginService.getCurrentUser().profile.firstName;

    if (this.userRequestManagementService.userRequest.requirements == null) {
      this.userRequestManagementService.userRequest.requirements = [];
    }
    this.userRequestManagementService.userRequest.requirements.unshift(newRequirement);
  }

  public addUploadRequirement() {
    const newRequirement: UserRequirement = new UserRequirement();
    newRequirement.requirementType = this.userRequestRequirementsService.REQUIREMENT_TYPE_FILE_UPLOAD;
    newRequirement.instructions = 'Please upload the requested file.';
    newRequirement.acknowledgementContentType = this.userRequestRequirementsService.REQUIREMENT_CONTENT_TEXT;
    newRequirement.status = this.userRequestRequirementsService.REQUIREMENT_PENDING_COMPLETION;
    newRequirement.requiringParty.userProfileRef.fullName = this.loginService.getCurrentUser().profile.lastName + ', ' + this.loginService.getCurrentUser().profile.firstName;

    if (this.userRequestManagementService.userRequest.requirements == null) {
      this.userRequestManagementService.userRequest.requirements = [];
    }
    this.userRequestManagementService.userRequest.requirements.unshift(newRequirement);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
