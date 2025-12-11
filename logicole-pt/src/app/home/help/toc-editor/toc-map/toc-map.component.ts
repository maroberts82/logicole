import {AfterViewChecked, Component, EventEmitter, Input, OnDestroy, Output, ViewChild} from '@angular/core';
import {LcTextInputComponent} from '@lc-common-components';
import {HelpToc} from '../../models/help-toc.model';
import {HelpCenterService} from '../../help-center/help-center.service';
import {fromEvent, Subject} from 'rxjs';
import {TreeNode} from '@circlon/angular-tree-component';
import {takeUntil} from 'rxjs/operators';
import {TreeEvent} from '../../models/tree-event.model';
import {NotificationService} from '@lc-services/*';
import {HelpFileType} from '../../models/help-file-type.enum';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {DisplayMode} from '../../models/display-mode.enum';
import {HelpLink} from '../../models/help-link.model';


@Component({
  selector: 'lc-toc-map',
  templateUrl: './toc-map.component.html'
})
export class TocMapComponent implements AfterViewChecked, OnDestroy{

  private static TOC_WIDTH_PERCENT = 0.15;
  private static TOC_HEIGHT_PERCENT = 0.30;
  private static HC_WIDTH_PERCENT = 0.44;

  @Input() public currentNode: TreeNode;
  @Input() public selectedHelpLink: HelpLink;
  public _selectedToc: HelpToc;
  public _tocAssetFormat: HelpAssetFormat;
  public contentHt: number = 300;
  public tocW: number;
  public hcW: number;
  public contentW: number;
  public contentToolbarHt: Number = 0;
  public tocDataDetailsCollapsed: boolean = true;
  public tocJsonFileCollapsed: boolean = true;
  public tocCanBeEdited: boolean;
  public helpFileType = HelpFileType;
  public helpContentStatus = HelpContentStatus;
  public canEdit: boolean;
  public ticketValChanged: boolean;
  public displayMode: DisplayMode = DisplayMode.BEST_DEV_OR_PUB;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Output() public selectedNodeChanged: EventEmitter<TreeNode> = new EventEmitter<TreeNode>();
  @Output() public nodeModified: EventEmitter<TreeEvent> = new EventEmitter<TreeEvent>();
  @Output() public fieldModified: EventEmitter<any> = new EventEmitter<any>();

  @ViewChild('ticketInputComponent') public ticketInput: LcTextInputComponent;

  constructor(public helpCenterService: HelpCenterService,
              public notificationService: NotificationService) {

    this.windowResized();

    fromEvent(window, 'resize').pipe(takeUntil(this.destroy$)).subscribe(() => { this.windowResized(); });
  }

  private windowResized() {
    this.tocW = window.innerWidth * TocMapComponent.TOC_WIDTH_PERCENT;
    this.hcW = window.innerWidth * TocMapComponent.HC_WIDTH_PERCENT;
    this.contentHt = window.innerHeight * TocMapComponent.TOC_HEIGHT_PERCENT;
    this.contentW = this.hcW - this.tocW;
  }

  public ngAfterViewChecked() {
    if (this.ticketInput) {
      this.ticketInput.registerOnTouched(() => {
        this.onTicketLostFocus();
      });
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set tocAssetFormat(tocAssetFormat: HelpAssetFormat) {
    this._tocAssetFormat = tocAssetFormat;
    this.ticketValChanged = false;
    this.setCanTocCanBeEdited();
  }

  @Input()
  set tocMap(toc: HelpToc) {
    this._selectedToc = toc;
    this.setCanTocCanBeEdited();
  }

  public onNodeModified(event: TreeEvent) {
    this.nodeModified.emit(event);
  }

  public onSelectedTocNodeChanged(selectedNode: TreeNode) {
    this.selectedNodeChanged.emit(selectedNode);
  }

  public setCanTocCanBeEdited() {
    this.tocCanBeEdited = (this._selectedToc && this._tocAssetFormat && (this._tocAssetFormat.status === this.helpContentStatus.DEVELOPMENT) && this.helpCenterService.canEditContent);
  }

  public onTicketChanged() {
    this.ticketValChanged = true;
  }

  public onTicketLostFocus() {
    if (this.ticketValChanged) {
      this.fieldModified.emit();
    }
  }

}

