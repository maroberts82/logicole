import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RequestService} from '../../../services/request.service';
import {SuggestedSourceItem} from '../../../models/suggested-source-item.model';
import {Attachment} from '../../../../../../models/attachment.model';
import {RequestSection} from '../../../constants/request-section';
import {NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-suggested-source',
  templateUrl: './suggested-source.component.html'
})
export class SuggestedSourceComponent implements OnInit, OnDestroy {

  public yesNoBoolean: any[] = [{text: 'Yes', value: true}, {text: 'No', value: false}];
  public suggestedSourcesSectionName = RequestSection.SUGGESTED_SOURCES;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('suggestedSourceForm', { static: true }) public suggestedSourceForm: NgForm;

  constructor(public requestService: RequestService) {
  }

  public ngOnInit(): void {
    this.requestService.suggestedSourceForm = this.suggestedSourceForm;
    this.subscribeToFormChanges();
  }

  public subscribeToFormChanges(): void {
    this.suggestedSourceForm.valueChanges
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.verifySuggestedSourceForm();
      });
  }

  public verifySuggestedSourceForm(): void {
    setTimeout(() => {
      this.requestService.verifySuggestedSourceForm();
    });
  }

  public setPrimarySource(sourceToUpdate: SuggestedSourceItem): void {
    this.requestService.request.requestInformation.suggestedSources.forEach((source: SuggestedSourceItem) => {
      if (source !== sourceToUpdate) {
        source.primarySource = false;
      } else {
        source.primarySource = sourceToUpdate.primarySource;
      }
    });
    this.requestService.isThereAPrimarySource = sourceToUpdate.primarySource;
    this.requestService.verifySuggestedSourceForm();
  }

  public saveAttachment(source: SuggestedSourceItem, attachment: Attachment): void {
    source.justificationLetter = attachment;
    if (!this.requestService.workflowProcessing) {
      this.requestService.updateAttachmentInList(attachment);
      // Have to save the whole request because have to save the sources too
      this.requestService.saveUnsubmittedEquipmentRequest()
        .pipe(takeUntil(this.destroy$))
        .subscribe();
    } else {
      this.requestService.updateAttachmentInList(attachment);
      this.requestService.saveRequestSourceOfSupply()
        .pipe(takeUntil(this.destroy$))
        .subscribe();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
