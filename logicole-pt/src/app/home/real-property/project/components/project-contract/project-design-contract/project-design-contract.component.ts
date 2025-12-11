import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {ProjectService} from '../../../../services/project.service';
import {NgForm} from '@angular/forms';
import {Project} from '../../../models/project.model';
import {ProjectContract} from '../../../models/project-contract.model';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {forkJoin, Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {RealPropertyProjectFund} from '../../../../models/real-property-project-fund.model';
import {CurrencyPipe} from '@angular/common';

@Component({
  selector: 'lc-project-design-contract',
  templateUrl: './project-design-contract.component.html'
})
export class ProjectDesignContractComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public newProject: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;

  public collapsed: boolean = false;
  public index: number = 0;
  public designContractsToEdit: ProjectContract[] = [];
  public projectDesignContract: ProjectContract;
  public contractType: string = 'Design';
  public hasEditProjectDesignContractPermission: string = ElementConstants.REAL_PROPERTY_PROJECT_CONTRACT_UPDATE;
  public editingDesignContract: boolean = false;
  public totalAmount: number = 0;

  @ViewChild('projectDesignContractForm') public projectDesignContractForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              private notificationService: NotificationService,
              public realPropertyLookupService: RealPropertyLookupService,
              public permissionService: PermissionService,
              public utilService: UtilService,
              private currencyPipe: CurrencyPipe) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.initProjectContract();
    }
  }

  public ngOnInit() {
    this.projectDesignContract = new ProjectContract();
    this.initProjectContract();
  }

  public calculateTotal(funds: RealPropertyProjectFund[]): number {
    if ((funds?.length || 0) > 0) {
      return funds.map(fund => fund.amount).reduce((a, b) => a + b, 0);
    } else {
      return 0;
    }
  }

  private initProjectContract() {
    this.projectDesignContract = null;
    if (!this.utilService.isNullOrEmpty(this.project.projectContractList)) {
      this.index = this.project.projectContractList.findIndex(r => r.contractType === this.contractType);
      if (this.index >= 0) {
        this.projectDesignContract = new ProjectContract(this.project.projectContractList[this.index]);
      }
    }
    this.totalAmount = this.calculateTotal((this.projectDesignContract?.awardFundList || []));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingDesignContract = value;
    this.projectService.editingChanged$.next(value);
  }

  public cancelEditProjectDesignContract() {
    this.setEditing(false);
    this.designContractsToEdit = [];
  }

  public editProjectDesignContract() {
    this.collapsed = false;
    this.setDesignContractToEdit();
    this.setEditing(true);
  }

  private setDesignContractToEdit() {
    if (this.project.projectContractList) {
      this.designContractsToEdit = this.project.projectContractList.map(contract => new ProjectContract(contract));
      this.index = this.designContractsToEdit.findIndex(r => r.contractType === this.contractType);
      if (this.index === -1) {
        this.addProjectDesignContract();
      }
    } else {
      this.addProjectDesignContract();
    }
  }

  private addProjectDesignContract() {
    const newDesignContractsToEdit = new ProjectContract();
    newDesignContractsToEdit.isNewRecord = true;
    newDesignContractsToEdit.contractType = this.contractType;
    this.designContractsToEdit.push(newDesignContractsToEdit);
    this.index = this.designContractsToEdit.findIndex(r => r.contractType === this.contractType);
  }

  public saveProjectDesignContractPanel() {
    if (this.projectDesignContractForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectDesignContractForm));
    } else {
      this.setEditing(false);
      this.deleteAnyMarkedForDelete();
      this.saveProjectContract();
    }
  }

  private saveProjectContract() {
    this.projectService.saveProjectContracts(this.designContractsToEdit, this.contractType, this.project.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
          this.index = -1;
          if (!this.utilService.isNullOrEmpty(result.project.projectContractList)) {
            this.index = result.project.projectContractList.findIndex(r => r.contractType === this.contractType);
          }
          if (this.index >= 0) {
            this.projectDesignContract = new ProjectContract(result.project.projectContractList[this.index]);
          } else {
            this.projectDesignContract = new ProjectContract();
          }

          if ((result.financeMessages?.length || 0) > 0) {
            result.financeMessages.forEach(message => {
              this.notificationService.warningMsg(message);
            });
          }

          this.projectService.currentProjectChanged$.next(result.project);
        }
      );
  }

  private deleteContracts(index: number) {
    if (!this.utilService.isNullOrEmpty(this.designContractsToEdit[index])) {
      this.designContractsToEdit.splice(index, 1);
    }
  }

  private deleteAnyMarkedForDelete() {
    for (let i = this.designContractsToEdit.length - 1; i >= 0; i--) {
      if (this.designContractsToEdit[i].isMarkedForDelete) {
        this.deleteContracts(i);
      }
    }
  }

  public fundsSaved(funds: RealPropertyProjectFund[]) {
    this.setDesignContractToEdit();
    this.designContractsToEdit[this.index].awardFundList = funds;
    this.saveProjectContract();
  }
}
