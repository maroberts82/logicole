import {AfterViewChecked, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcTextInputComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {Release} from '../../models/release.model';
import {HelpUtil} from '../../models/help-util';
import {takeUntil} from 'rxjs/operators';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterInitService} from '../../help-center/help-center-init.service';

@Component({
  selector: 'lc-release-editor',
  templateUrl: './release-editor.component.html',
  styleUrls: ['./release-editor.component.scss']
})
export class ReleaseEditorComponent implements OnInit, OnDestroy, AfterViewChecked {

  @ViewChild('releaseListWrapper', {static: true})
  public releaseListWrapperComponent: LcDataWrapperComponent;
  public releaseListWrapperSettings: LcDataWrapperSettings = {
    id: '',
    title: 'Release List',
    filterSettings: {
      fields: [
        'index',
        'name',
        'dirName',
        'repoName'],
      placeholder: 'Filter...'
    },
    exportSettings: {
      columns: [
        {
          header: 'Index',
          fieldName: 'index'
        },
        {
          header: 'Release Name',
          fieldName: 'name'
        },
        {
          header: 'Directory Name',
          fieldName: 'dirName'
        },
        {
          header: 'Repository Branch',
          fieldName: 'repoName'
        }
      ],
      generateHeaders: true,
      fileName: 'helpCenterReleases',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  public trackContent: any;
  public releaseList: Release[];
  public selectedRelease: Release;
  public moveUpDisabled: boolean;
  public moveDownDisabled: boolean;
  public deleteDisabled: boolean;
  public dataChanged: boolean;
  public makeCurrentDisabled: boolean;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('nameInput') public nameInput: LcTextInputComponent;
  @ViewChild('dirNameInput') public dirNameInput: LcTextInputComponent;
  @ViewChild('branchNameInput') public branchNameInput: LcTextInputComponent;

  constructor(private helpCenterInitService: HelpCenterInitService,
              private helpCenterService: HelpCenterService) {

    this.helpCenterInitService.serviceReady$.pipe(takeUntil(this.destroy$)).subscribe((data) => {
      this.populateList();
    });

  }

  public ngOnInit(): void {
    this.populateList();
  }

  private populateList() {
    // TODO  Not sure why automated tests say this.releaseListWrapperComponent.populateDataList is not function. ???!!!
    if (this.releaseListWrapperComponent && this.releaseListWrapperComponent.populateDataList) {
      this.releaseList = HelpUtil.releases;
      this.selectedRelease = (this.releaseList && (this.releaseList.length > 0)) ? this.releaseList[0] : null;
      this.releaseListWrapperComponent.populateDataList(this.releaseList);
    }
  }


  public ngAfterViewChecked() {
    if (this.nameInput) {
      this.nameInput.registerOnTouched(() => {
        this.onLostFocus();
      });
    }
    if (this.dirNameInput) {
      this.dirNameInput.registerOnTouched(() => {
        this.onLostFocus();
      });
    }
    if (this.branchNameInput) {
      this.branchNameInput.registerOnTouched(() => {
        this.onLostFocus();
      });
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public select(release: Release) {
    this.selectedRelease = release;
  }

  private setButtonStates() {
    this.moveUpDisabled = (!this.selectedRelease || (this.selectedRelease.index === 0));
    this.moveDownDisabled = (!this.selectedRelease || (this.selectedRelease.index >= (HelpUtil.releases.length - 1)));
    this.deleteDisabled = !this.selectedRelease;
    this.makeCurrentDisabled = !this.selectedRelease;
  }

  public onKeyUp() {
    this.dataChanged = true;
  }

  public onLostFocus() {
    if (this.dataChanged) {
      this.dataChanged = false;
      this.save();
    }
  }

  public onAddClick() {
    const newRel  = new Release();
    newRel.index = HelpUtil.releases.length;
    newRel.name = 'New Release';
    newRel.dirName = 'Directory Name';
    newRel.repoName = 'Branch Name';
    HelpUtil.releases.push(newRel);
    this.selectedRelease = newRel;
    this.save();
  }

  public onDeleteClick() {
    if (this.selectedRelease) {
      const delRelease = this.selectedRelease;
      const newSelectedIdx = (delRelease.index > 0) ? delRelease.index - 1 : 0;
      delRelease.index = -1;
      this.selectedRelease = this.releaseList[newSelectedIdx];

      if (delRelease.isCurrent) {
        this.makeCurrent(this.selectedRelease);
      }

      this.save();
    }
  }

  public onMoveUpClick() {
    if (this.selectedRelease && (this.selectedRelease.index > 0)) {
      this.shift(-1)
    }
  }

  public onMoveDownClick() {
    if (this.selectedRelease && (this.selectedRelease.index < (HelpUtil.releases.length -1))) {
      this.shift(+1);
    }
  }

  private shift(dir: number) {
    const idx = this.selectedRelease.index;
    HelpUtil.releases[idx].index = idx + dir;
    HelpUtil.releases[idx + dir].index = idx;
    this.save();
  }

  public onMakeCurrentClick() {
    if (this.selectedRelease) {
      this.makeCurrent(this.selectedRelease);
    }
  }

  private makeCurrent(release: Release) {
    if (release) {
      for (const rel of HelpUtil.releases) {
        rel.isCurrent = (rel.index === release.index);
      }
      HelpUtil.currentRelease = release;
      this.save();
    }
  }

  public onSaveClick() {
    this.save();
  }

  private save() {
    this.helpCenterService.updateReleaseList(HelpUtil.releases).pipe(takeUntil(this.destroy$)).subscribe(
      (newList) => {
        HelpUtil.setReleaseData(newList);
        this.releaseList = HelpUtil.releases;
        this.releaseListWrapperComponent.populateDataList(this.releaseList);
        if (this.selectedRelease) {
          this.selectedRelease = this.releaseList[this.selectedRelease.index];
        }
        this.setButtonStates();
      }
    );
  }

  public onReleaseListDisplayUpdated(data: any) {
    this.releaseList = data.length ? data : [];
  }

}
