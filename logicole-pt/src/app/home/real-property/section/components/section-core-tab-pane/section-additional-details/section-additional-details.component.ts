import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {SectionService} from '../../../../services/section.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {TagRef} from '../../../../../../models/tag-ref.model';
import {SectionApiService} from '../../../../services/section-api.service';
import {SectionAddition} from '../../../models/section-addition.model';
import {Section} from '../../../models/section.model';

@Component({
  selector: 'lc-section-additional-details',
  templateUrl: './section-additional-details.component.html',
  styles: []
})

export class SectionAdditionalDetailsComponent implements OnInit, OnDestroy {
  @Input() public newSection: boolean = false;
  public collapsed: boolean = false;
  public tagRefList: Array<TagRef> = [];
  public sectionAdditionEdit: SectionAddition;
  public loadingTagRefList: boolean = false;
  public hasEditAdditionalPermission: boolean = false;
  public sectionCopy: SectionAddition;

  @ViewChild('sectionAdditionalForm') public sectionAdditionalForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public sectionService: SectionService,
              public sectionApiService: SectionApiService,
              public permissionService: PermissionService,
              public utilService: UtilService,
              public notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.sectionService.editingAdditional = false;
    this.loadData();
    this.hasEditAdditionalPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_ADDITIONAL_UPDATE);
    this.sectionCopy = this.sectionAdditionEdit;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData() {
    if (this.newSection) {
      this.sectionAdditionEdit = new SectionAddition();
      if (this.sectionService.addingNewSectionLikeSelectedSection) {
        this.sectionAdditionEdit = new SectionAddition(this.sectionService.selectedSection);
      }
    } else {
      this.sectionAdditionEdit = this.utilService.deepCopy(this.sectionService.selectedSection);
    }
    this.getSectionTags();
  }

  public editSectionAdditional() {
    this.sectionAdditionEdit = new SectionAddition(this.sectionService.selectedSection);
    this.sectionService.editingAdditional = true;
    this.sectionService.editingAnyComponent = true;
  }

  public saveSectionAdditional() {
    if (this.isValid()) {
      this.sectionService.updateSectionAdditional(this.sectionAdditionEdit)
        .pipe(takeUntil(this.destroy$)).subscribe(section => {
         this.setSectionAddition(section);
         this.notificationService.successMsg('Additional Information has been updated');
         this.sectionService.editingAdditional = false;
         this.sectionService.editingAnyComponent = false;
      });
    }
  }

  public cancelEditSectionAdditional(): void {
   this.sectionCopy = this.sectionAdditionEdit;
   this.sectionService.editingAdditional = false;
   this.sectionService.editingAnyComponent = false;
  }

  public getSectionTags(): void {
    this.loadingTagRefList = true;
    this.sectionApiService.getSectionTags()
      .pipe(takeUntil(this.destroy$))
      .subscribe(tags => {
        this.tagRefList = tags;
        this.loadingTagRefList = false;
      });
  }

  public getSectionAdditionEdit() {
    return this.sectionAdditionEdit;
  }

  public isValid(): boolean {
    const isValid: boolean = true;

    if (this.sectionAdditionEdit.tagRefList === null || !this.sectionAdditionalForm.invalid) {
      // the list is null OR form is valid
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.sectionAdditionalForm));
    }
    return isValid;
  }

  private setSectionAddition(section: Section){
    this.sectionService.setSelectedSection(section);
  }

}

