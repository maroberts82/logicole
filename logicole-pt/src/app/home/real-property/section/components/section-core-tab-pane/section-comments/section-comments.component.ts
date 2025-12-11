import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SectionService} from '../../../../services/section.service';
import {NgForm} from '@angular/forms';
import {ElementConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {Section} from '../../../models/section.model';
import {SectionComments} from '../../../models/section-comments.model';

@Component({
  selector: 'lc-section-comments',
  templateUrl: './section-comments.component.html',
  styles: []
})
export class SectionCommentsComponent implements OnInit, OnDestroy {
  @ViewChild('editSectionCommentsForm') public editSectionCommentsForm: NgForm;
  @Input() public newSection: boolean = false;
  public collapsed: boolean = false;
  public sectionCommentsEdit: SectionComments;

  public updateElement: string = ElementConstants.REAL_PROPERTY_SECTION_COMMENTS_UPDATE;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public sectionService: SectionService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.sectionService.editingComments = false;
    this.sectionService.editingAnyComponent = false;

    if (this.newSection) { // if this component is being displayed on the New Section view
      this.sectionCommentsEdit = new SectionComments();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getSectionCommentsEdit() {
    return this.sectionCommentsEdit;
  }

  public editSectionCommentsInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.sectionCommentsEdit = new SectionComments(this.sectionService.selectedSection);
    // this.logger.debug(`editSectionCommentsInfo() this.sectionCommentsEdit: ${JSON.stringify(this.sectionCommentsEdit)}`);
    this.sectionService.editingComments = true;
    this.sectionService.editingAnyComponent = true;
  }

  public cancelEditSectionCommentsInfo(): void {
    this.sectionService.editingComments = false;
    this.sectionService.editingAnyComponent = false;
  }

  public save(): void {
    this.saveSectionCommentsInfo();
  }

  public saveSectionCommentsInfo(): void {
    if (this.isValid()) {
      this.sectionService.updateSectionComments(this.sectionCommentsEdit).pipe(takeUntil(this.destroy$)).subscribe(section => {
        this.setSectionComments(section);
        this.notificationService.successMsg('Comments have been updated');
        this.sectionService.editingComments = false;
        this.sectionService.editingAnyComponent = false;
      });
    }
  }

  private setSectionComments(section: Section) {
    this.sectionService.setSelectedSection(section);
  }

  public isValid(): boolean {
    let isValid: boolean = true;

    if (!this.editSectionCommentsForm.invalid) {
      // form is valid
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editSectionCommentsForm));
      isValid = false;
    }

    return isValid;
  }
}
