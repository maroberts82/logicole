import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {ProjectService} from '../../../../services/project.service';
import {NgForm} from '@angular/forms';
import {Project} from '../../../models/project.model';
import {Subject} from 'rxjs';
import {ProjectContract} from '../../../models/project-contract.model';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {ProjectEstimate} from '../../../models/project-estimate.model';
import {CurrencyPipe} from '@angular/common';
import {takeUntil} from 'rxjs/operators';
import {RealPropertyProjectFund} from '../../../../models/real-property-project-fund.model';

@Component({
  selector: 'lc-project-construction-contract',
  templateUrl: './project-construction-contract.component.html'
})
export class ProjectConstructionContractComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public newProject: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;

  public collapsed: boolean = false;
  public index: number = 2;
  public constructionContractsToEdit: ProjectContract[] = [];
  public projectConstructionContract: ProjectContract;
  public projectEstimate: ProjectEstimate;
  public contractType: string = 'Construction';
  public deleteConstruction: boolean = false;
  public hasEditProjectConstructionContractPermission: string = ElementConstants.REAL_PROPERTY_PROJECT_CONTRACT_UPDATE;
  public editingConstructionContract: boolean = false;
  public totalAmount: number = 0;

  @ViewChild('projectConstructionContractForm') public projectConstructionContractForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              public realPropertyLookupService: RealPropertyLookupService,
              private notificationService: NotificationService,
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
    this.projectConstructionContract = new ProjectContract();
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
    this.projectConstructionContract = null;
    if (!this.utilService.isNullOrEmpty(this.project.projectContractList)) {
      this.index = this.project.projectContractList.findIndex(r => r.contractType === this.contractType);
      if (this.index >= 0) {
        this.projectConstructionContract = new ProjectContract(this.project.projectContractList[this.index]);
      }
    }
    this.totalAmount = this.calculateTotal((this.projectConstructionContract?.awardFundList || []));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingConstructionContract = value;
    this.projectService.editingChanged$.next(value);
  }

  public cancelEditProjectConstructionContract() {
    this.setEditing(false);
    this.constructionContractsToEdit = [];
  }

  public editProjectConstructionContract() {
    this.collapsed = false;
    this.setConstructionContractToEdit();
    this.setEditing(true);
  }

  private setConstructionContractToEdit() {
    if (this.project.projectContractList) {
      this.constructionContractsToEdit = this.utilService.deepCopy(this.project.projectContractList);
      this.index = this.constructionContractsToEdit.findIndex(r => r.contractType === this.contractType);
      if (this.index === -1) {
        this.addProjectConstructionContract();
      }
    } else {
      this.addProjectConstructionContract();
    }
  }

  private addProjectConstructionContract() {
    const newConstructionContractsToEdit = new ProjectContract();
    newConstructionContractsToEdit.isNewRecord = true;
    newConstructionContractsToEdit.contractType = this.contractType;
    this.constructionContractsToEdit.push(newConstructionContractsToEdit);
    this.index = this.constructionContractsToEdit.findIndex(r => r.contractType === this.contractType);
  }

  public saveProjectConstructionContractPanel() {
    if (this.projectConstructionContractForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectConstructionContractForm));
    } else {
      this.setEditing(false);
      this.deleteAnyMarkedForDelete();
      if (this.deleteConstruction) {
        this.deleteConstruction = false;
        this.projectService.constructionContractsToEdit = this.utilService.deepCopy(this.constructionContractsToEdit);
        this.openConfirmDeleteConstructionContractBox();
      } else {
        this.saveProjectContract();
      }
    }
  }

  private saveProjectContract() {
    this.projectService.saveProjectContracts(this.constructionContractsToEdit, this.contractType, this.project.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
          this.index = -1;
          if (!this.utilService.isNullOrEmpty(result.project.projectContractList)) {
            this.index = result.project.projectContractList.findIndex(r => r.contractType === this.contractType);
          }
          if (this.index >= 0) {
            this.projectConstructionContract = new ProjectContract(result.project.projectContractList[this.index]);
          } else {
            this.projectConstructionContract = new ProjectContract();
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
    if (!this.utilService.isNullOrEmpty(this.constructionContractsToEdit[index])) {
      this.constructionContractsToEdit.splice(index, 1);
      if (this.project.changeOrdersList && this.project.changeOrdersList.length > 0){
        this.deleteConstruction = true;
      }
    }
  }

  private deleteAnyMarkedForDelete() {
    for (let i = this.constructionContractsToEdit.length - 1; i >= 0; i--) {
      if (this.constructionContractsToEdit[i].isMarkedForDelete) {
        this.deleteContracts(i);
      }
    }
  }

  public checkContractAwardToWorkingEstimate(funds: RealPropertyProjectFund[]) {
    const totalAmount = this.calculateTotal(funds);
    if (this.project.projectEstimateList) {
      this.projectEstimate = this.project.projectEstimateList.find(estimate => estimate.estimateSourceType === 'Current Working Estimate');
      if (!this.utilService.isNullOrEmpty(this.projectEstimate)) {
        if (totalAmount >= (this.projectEstimate.estimateWorkAmt + (this.projectEstimate.estimateWorkAmt * .10))) {
          this.notificationService.warningMsg('Award amount (' + this.currencyPipe.transform(totalAmount, 'USD') +
            ') exceeds the Current Working Estimate total (' +
            this.currencyPipe.transform((this.projectEstimate.estimateWorkAmt ? this.projectEstimate.estimateWorkAmt : 0.00), 'USD')
            + ') by 10% or more.');
        }
      } else {
        this.notificationService.warningMsg('Award amount (' + this.currencyPipe.transform(totalAmount, 'USD') +
          ') exceeds the Current Working Estimate total ($0.00) by 10% or more.');
      }
    } else {
      this.notificationService.warningMsg('Award amount (' + this.currencyPipe.transform(totalAmount, 'USD') +
        ') exceeds the Current Working Estimate total ($0.00) by 10% or more.');
    }
  }

  public openConfirmDeleteConstructionContractBox() {
    this.projectService.setConstructionContractBox(true, this.project.id);
  }

  public fundsSaved(funds: RealPropertyProjectFund[]) {
    this.setConstructionContractToEdit();
    this.checkContractAwardToWorkingEstimate(funds);
    this.constructionContractsToEdit[this.index].awardFundList = funds;
    this.saveProjectContract();
  }
}
