import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {LoginService, NotificationService} from '@lc-services/*';
import {UserRequirement} from '../../../../models/user-requirement.model';
import {NotificationMessages} from '../../../../../equipment/equipment-requests/constants/notification-messages';
import {ContentConstants, ElementConstants} from '../../../../../../constants';
import {UserRequestApiService} from '../../../services/user-request-api.service';
import {UtilService} from '../../../../../../services/util.service';
import {UserRequestManagementService} from '../../../services/user-request-management.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {UserRequestComment} from '../../../models/user-request-comment.model';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-requirement-comments',
  templateUrl: './requirement-comments.component.html'
})
export class RequirementCommentsComponent implements OnInit, OnDestroy {

  @Input()
  public requirement: UserRequirement;
  @Input()
  public candidateMode: boolean;
  @Input()
  public requirementIndex: number;
  @Input()
  public currentUserIsThePrimaryAccessManager: boolean;
  @Input()
  public currentUserIsTheRequiringParty: boolean;
  @Input()
  public currentUserIsTheSupplyingParty: boolean;

  public collapsed: boolean = true;
  public userCanComment: boolean = false;
  public commentToBeAdded: string = null;
  public elementIndex: number;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public loginService: LoginService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private userRequestApiService: UserRequestApiService,
              public userRequestManagementService: UserRequestManagementService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.elementIndex = this.requirementIndex;
    this.determineIfUserCanComment();
  }

  public determineWhichCommentAdd(comment: string): void {
    if (this.candidateMode) {
      this.addCommentForCandidate(comment);
    } else {
      this.addComment(comment);
    }
  }

  public addComment(commentStr: string): void {
    if (commentStr) {
      this.userRequestApiService.addUserRequestRequirementComment(this.requirement.id, commentStr)
        .pipe(takeUntil(this.destroy$))
        .subscribe((requirement: UserRequirement) => {
          this.requirement.comments = requirement.comments;
          this.commentToBeAdded = null;
          this.notificationService.successMsg(NotificationMessages.REQUEST_REVIEW_COMMENT_ADDED);
        });
    }
  }

  public addCommentForCandidate(commentStr: string): void {
    if (commentStr) {
      this.userRequestApiService.addUserRequestRequirementCommentForCandidate(this.requirement.id, commentStr)
        .pipe(takeUntil(this.destroy$))
        .subscribe((requirement: UserRequirement) => {
          this.requirement.comments = requirement.comments;
          this.commentToBeAdded = null;
          this.notificationService.successMsg(NotificationMessages.REQUEST_REVIEW_COMMENT_ADDED);
        });
    }
  }

  public determineWhichCommentRemove(comment: UserRequestComment): void {
    if (this.candidateMode) {
      this.removeCommentForCandidate(comment);
    } else {
      this.removeComment(comment);
    }
  }

  public removeComment(comment: UserRequestComment): void {
    this.userRequestApiService.removeUserRequestRequirementComment(this.requirement.id, comment.commentId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirement: UserRequirement) => {
        this.requirement.comments = requirement.comments;
        this.commentToBeAdded = null;
        this.notificationService.successMsg(ContentConstants.COMMENT_SUCCESSFULL_DELETE);
      });
  }

  public removeCommentForCandidate(comment: UserRequestComment): void {
    this.userRequestApiService.removeUserRequestRequirementCommentForCandidate(this.requirement.id, comment.commentId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirement: UserRequirement) => {
        this.requirement.comments = requirement.comments;
        this.commentToBeAdded = null;
        this.notificationService.successMsg(ContentConstants.COMMENT_SUCCESSFULL_DELETE);
      });
  }

  public determineIfUserCanComment(): void {
    this.userCanComment = this.permissionService.checkElements(ElementConstants.USER_REQUEST_MANAGE)
      || this.candidateMode;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
