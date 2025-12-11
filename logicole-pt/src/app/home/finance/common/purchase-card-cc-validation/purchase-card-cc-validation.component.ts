import {AfterViewInit, Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {PurchaseCard} from '../../models/purchase-card.model';
import {ControlContainer, NgForm, NgModel} from '@angular/forms';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {Observable, Subject} from 'rxjs';
import {WorkflowAction} from '../../../../common-components/lc-workflow/models/workflow-action.model';
import {PurchaseCardWorkflowActions} from '../../enums/purchase-card-workflow-actions.enum';
import {WorkflowService} from '../../../../services/workflow.service';
import {PurchaseCardApiService} from '../../services/purchase-card-api.service';
import {PermissionService} from '../../../../services/permission.service';
import {WorkflowItem} from '../../../../common-components/lc-workflow/models/workflow-item';

@Component({
  selector: 'lc-purchase-card-cc-validation',
  templateUrl: './purchase-card-cc-validation.component.html',
  viewProviders: [ { provide: ControlContainer, useExisting: NgForm } ]
})
export class PurchaseCardCcValidationComponent implements OnInit, AfterViewInit {

  constructor(public form: NgForm,
              public workflowService: WorkflowService,
              public purchaseCardApiService: PurchaseCardApiService,
              private permissionService: PermissionService) {
  }

  private destroy$: Subject<boolean> = new Subject<boolean>();
  @Input() public purchaseCard: PurchaseCard;
  @Input() public formValidationHandler: () => {};
  @Output() public purchaseCardValidated = new EventEmitter<PurchaseCard>();
  @Output() public purchaseCardVerified = new EventEmitter<PurchaseCard>();
  @ViewChild('cardNumber') public cardNumber: NgModel;
  @ViewChild('confirmCardNumber') public confirmCardNumber: NgModel;
  public workflowActions: Array<WorkflowAction> = new Array<WorkflowAction>();
  public isProcessing: boolean;
  public isCardEditable: boolean = false;

  private static formatCardNumbers(purchaseCard: PurchaseCard) {
    if (purchaseCard.cardNumber) {
      purchaseCard.cardNumber = purchaseCard.cardNumber.replace(/-/g, '');
    }
    if (purchaseCard.confirmCardNumber) {
      purchaseCard.confirmCardNumber = purchaseCard.confirmCardNumber.replace(/-/g, '');
    }
  }

  public ngOnInit() {
    this.loadWorkflowActions();
  }

  public ngAfterViewInit(): void {
    if (this.cardNumber && this.cardNumber.control) {
      this.cardNumber.control.patchValue(this.purchaseCard.cardNumber);
      this.form.addControl(this.cardNumber);
    }
    if (this.confirmCardNumber && this.confirmCardNumber.control) {
      this.confirmCardNumber.control.patchValue(this.purchaseCard.confirmCardNumber);
      this.form.addControl(this.confirmCardNumber);
    }
  }

  public onButtonAction(action: WorkflowAction) {
    switch (action.name) {
      case PurchaseCardWorkflowActions.VALIDATE:
        if (!this.formValidationHandler()) {
          break;
        }
        this.takeAction(action)
          .subscribe(_ => {
            this.purchaseCardValidated.next(this.purchaseCard);
          });
        break;
      case PurchaseCardWorkflowActions.VERIFY:
        if (!this.formValidationHandler()) {
          break;
        }
        this.takeAction(action)
          .subscribe(_ => {
            this.purchaseCardVerified.next(this.purchaseCard);
          });
        break;
    }
  }

  private takeAction(action: WorkflowAction): Observable<WorkflowItem> {
    PurchaseCardCcValidationComponent.formatCardNumbers(this.purchaseCard);
    this.isProcessing = true;
    return this.purchaseCardApiService
      .takeAction(this.purchaseCard, action)
      .pipe(
        tap(workflowItem => {
          this.purchaseCard = new PurchaseCard(workflowItem as PurchaseCard);
        }),
        finalize(() => {
          this.isProcessing = false;
        }),
        takeUntil(this.destroy$),
      );
  }

  private loadWorkflowActions() {
    this.workflowService.$refreshWorkflowActions
      .pipe(takeUntil(this.destroy$))
      .subscribe(actions => {
        this.workflowActions = [];
        this.isCardEditable = false;
        if (actions && actions.length > 0) {
          for (const action of actions) {
            // TODO: Maybe switch or method
            if (action.name === PurchaseCardWorkflowActions.VERIFY && !this.canEdit(action)) {
              continue;
            }
            if (action.name === PurchaseCardWorkflowActions.VALIDATE && !this.canEdit(action)) {
              continue;
            }
            this.workflowActions.push(action);
          }
        }
      });
  }

  private canEdit(action: WorkflowAction): boolean {
    return this.isCardEditable = this.permissionService.checkElements(action.element);
  }
}
